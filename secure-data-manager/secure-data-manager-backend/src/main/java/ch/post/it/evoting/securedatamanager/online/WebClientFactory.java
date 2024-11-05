/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online;

import static ch.post.it.evoting.securedatamanager.shared.Constants.UNSUCCESSFUL_RESPONSE_MESSAGE;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;

import javax.net.ssl.KeyManagerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.codec.cbor.Jackson2CborDecoder;
import org.springframework.http.codec.cbor.Jackson2CborEncoder;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.messaging.rsocket.RSocketRequester;
import org.springframework.messaging.rsocket.RSocketStrategies;
import org.springframework.messaging.rsocket.service.RSocketServiceProxyFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.pattern.PathPatternRouteMatcher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.dataformat.cbor.databind.CBORMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.ConversionUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.ImmutableByteArrayDeserializer;
import ch.post.it.evoting.evotinglibraries.domain.mapper.ImmutableByteArrayMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mapper.ImmutableByteArraySerializer;
import ch.post.it.evoting.evotinglibraries.domain.mapper.ImmutableListMixIn;
import ch.post.it.evoting.securedatamanager.shared.Constants;

import io.netty.channel.ChannelOption;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import io.rsocket.frame.decoder.PayloadDecoder;
import io.rsocket.transport.netty.client.WebsocketClientTransport;
import reactor.netty.http.client.HttpClient;

@Component
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class WebClientFactory {

	private static final String COMMUNICATION_ERROR_MESSAGE = "Unable to communicate with voting server.";
	private final ObjectMapper objectMapper;
	private final String votingServerUrl;
	private final long responseTimeout;
	private final int maximumMessageSize;
	private final String keystoreLocation;
	private final String keystorePasswordLocation;
	private final String rsocketPath;
	private final int connectionTimeout;
	private final boolean keepAlive;
	private final boolean sslEnabled;
	private RSocketServiceProxyFactory rSocketServiceProxyFactory;

	public WebClientFactory(
			final ObjectMapper objectMapper,
			@Value("${voting-server.url}")
			final String votingServerUrl,
			@Value("${voting-server.rsocket.path}")
			final String rsocketPath,
			@Value("${voting-server.connection.timeout}")
			final int connectionTimeout,
			@Value("${voting-server.response.timeout}")
			final long responseTimeout,
			@Value("${voting-server.connection.max-message-size:1024}")
			final int maximumMessageSize,
			@Value("${voting-server.connection.keep-alive}")
			final boolean keepAlive,
			@Value("${voting-server.connection.client-keystore-location:}")
			final String keystoreLocation,
			@Value("${voting-server.connection.client-keystore-password-location:}")
			final String keystorePasswordLocation) throws IOException {
		this.objectMapper = objectMapper;
		this.rsocketPath = rsocketPath;
		this.connectionTimeout = connectionTimeout;
		this.votingServerUrl = votingServerUrl;
		this.responseTimeout = responseTimeout;
		this.maximumMessageSize = maximumMessageSize;
		this.keepAlive = keepAlive;
		this.keystoreLocation = keystoreLocation;
		this.keystorePasswordLocation = keystorePasswordLocation;
		this.sslEnabled = !this.keystoreLocation.isBlank();

		if (sslEnabled) {
			validateKeystoreLocations();
		}
	}

	@PostConstruct
	void postConstruct() {
		final SimpleModule module = new SimpleModule();
		module.addSerializer(ImmutableByteArray.class, new ImmutableByteArraySerializer());
		module.addDeserializer(ImmutableByteArray.class, new ImmutableByteArrayDeserializer());

		final CBORMapper cborMapper = CBORMapper.builder()
				.addMixIn(ImmutableList.class, ImmutableListMixIn.class)
				.addMixIn(ImmutableByteArray.class, ImmutableByteArrayMixIn.class)
				.addModule(module)
				.build();

		final MediaType supportedMediaType = MediaType.APPLICATION_CBOR;

		final RSocketRequester.Builder builder = RSocketRequester.builder()
				.rsocketConnector(connector -> connector
						.fragment(10485760)
						.payloadDecoder(PayloadDecoder.ZERO_COPY))
				.rsocketStrategies(RSocketStrategies.builder()
						.encoder(new Jackson2CborEncoder(cborMapper, supportedMediaType))
						.decoder(new Jackson2CborDecoder(cborMapper, supportedMediaType))
						.routeMatcher(new PathPatternRouteMatcher())
						.build());

		final URI uri = URI.create(votingServerUrl + rsocketPath);

		final int port = uri.getPort() != -1 ? uri.getPort() : 443;

		final RSocketRequester rSocketRequester = sslEnabled ?
				builder.transport(WebsocketClientTransport.create(HttpClient.create()
						.secure(sslContextSpec -> sslContextSpec.sslContext(getSslContext()))
						.host(uri.getHost())
						.port(port), uri.getPath())) :
				builder.websocket(uri);

		this.rSocketServiceProxyFactory = RSocketServiceProxyFactory.builder(rSocketRequester)
				.blockTimeout(Duration.ofMillis(5000))
				.build();
	}

	public WebClient getWebClient() {
		return getWebClient(UNSUCCESSFUL_RESPONSE_MESSAGE);
	}

	public WebClient getWebClient(final String unsuccessfulResponseErrorMessage) {
		final ExchangeStrategies strategies = ExchangeStrategies
				.builder()
				.codecs(clientDefaultCodecsConfigurer -> {
					clientDefaultCodecsConfigurer.defaultCodecs()
							.jackson2JsonEncoder(new Jackson2JsonEncoder(objectMapper, MediaType.APPLICATION_JSON, MediaType.APPLICATION_NDJSON));
					clientDefaultCodecsConfigurer.defaultCodecs()
							.jackson2JsonDecoder(new Jackson2JsonDecoder(objectMapper, MediaType.APPLICATION_JSON, MediaType.APPLICATION_NDJSON));
					clientDefaultCodecsConfigurer.defaultCodecs().maxInMemorySize(maximumMessageSize * 1024 * 1024);
				}).build();

		HttpClient httpClient = HttpClient.create()
				.keepAlive(keepAlive)
				.option(ChannelOption.SO_KEEPALIVE, keepAlive)
				.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectionTimeout)
				.doOnError((request, error) -> {
					if (error instanceof final IOException ioException) {
						throw new UncheckedIOException(COMMUNICATION_ERROR_MESSAGE, ioException);
					}
					throw new IllegalStateException(unsuccessfulResponseErrorMessage, error);
				}, (response, error) -> {
					if (error instanceof final IOException ioException) {
						throw new UncheckedIOException(COMMUNICATION_ERROR_MESSAGE, ioException);
					}
					throw new IllegalStateException(unsuccessfulResponseErrorMessage, error);
				})
				.doOnConnected(conn -> conn
						.addHandlerFirst(new ReadTimeoutHandler(responseTimeout, TimeUnit.SECONDS))
						.addHandlerFirst(new WriteTimeoutHandler(responseTimeout, TimeUnit.SECONDS))
				)
				.responseTimeout(Duration.ofSeconds(responseTimeout));

		if (sslEnabled) {
			httpClient = httpClient.secure(sslContextSpec -> sslContextSpec.sslContext(getSslContext()));
		}

		return WebClient.builder()
				.clientConnector(new ReactorClientHttpConnector(httpClient))
				.exchangeStrategies(strategies)
				.baseUrl(votingServerUrl).build();
	}

	public <T> T createRSocketClient(final Class<T> stubClazz) {
		return this.rSocketServiceProxyFactory.createClient(stubClazz);
	}

	private SslContext getSslContext() {
		try {
			final ImmutableByteArray fileContent = new ImmutableByteArray(Files.readAllBytes(Paths.get(keystorePasswordLocation)));
			final char[] keystorePassword = ConversionUtils.byteArrayToCharArray(fileContent);

			final KeyStore keyStore = KeyStore.getInstance(Paths.get(keystoreLocation).toFile(), keystorePassword);

			final KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
			keyManagerFactory.init(keyStore, keystorePassword);

			return SslContextBuilder.forClient()
					.keyManager(keyManagerFactory)
					.build();

		} catch (final KeyStoreException | IOException | NoSuchAlgorithmException | CertificateException | UnrecoverableKeyException e) {
			throw new IllegalArgumentException(e);
		}
	}

	private void validateKeystoreLocations() throws IOException {
		checkNotNull(keystoreLocation, "The Two-Way SSL keystore location is null.");
		checkNotNull(keystorePasswordLocation, "The Two-Way SSL keystore password location is null.");

		checkArgument(!keystoreLocation.isBlank(), "The Two-Way SSL keystore location is empty.");
		checkArgument(!keystorePasswordLocation.isBlank(), "The Two-Way SSL keystore password location is empty.");

		final Path keystoreLocationPath = Paths.get(keystoreLocation).toRealPath(LinkOption.NOFOLLOW_LINKS);
		checkArgument(Files.isRegularFile(keystoreLocationPath), "The given Two-Way SSL keystore location is not a file. [path: %s]",
				keystoreLocationPath);
		checkArgument(keystoreLocation.endsWith(Constants.P12),
				"The given Two-Way SSL keystore location does not have the correct extension. [path: %s]", keystoreLocationPath);
		final Path keystorePasswordLocationPath = Paths.get(keystorePasswordLocation).toRealPath(LinkOption.NOFOLLOW_LINKS);
		checkArgument(Files.isRegularFile(keystorePasswordLocationPath), "The given Two-Way SSL keystore password location is not a file. [path: %s]",
				keystorePasswordLocationPath);
		checkArgument(keystorePasswordLocation.endsWith(Constants.TXT),
				"The given Two-Way SSL keystore password location does not have the correct extension. [path: %s]", keystorePasswordLocationPath);
	}
}
