/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.util.function.Function;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.RetryBackoffSpec;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.online.WebClientFactory;

@DisplayName("UploadReturnCodesMappingTableRepository uploading with")
class UploadReturnCodesMappingTableRepositoryTest {

	private static final String INVALID_ID = "invalidId";
	private static final UUIDGenerator UUID_GENERATOR = UUIDGenerator.getInstance();

	private static WebClientFactory webClientFactory;
	private static RetryBackoffSpec retryBackoffSpec;
	private static UploadReturnCodesMappingTableRepository uploadReturnCodesMappingTableRepository;

	private String electionEventId;
	private String verificationCardSetId;
	private ImmutableList<SetupComponentCMTablePayload> payloads;
	private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
	private WebClient.RequestBodyUriSpec requestBodyUriSpec;
	private Mono<ResponseEntity<Void>> mono;

	@BeforeAll
	static void setUpAll() {
		webClientFactory = mock(WebClientFactory.class);
		retryBackoffSpec = mock(RetryBackoffSpec.class);
		uploadReturnCodesMappingTableRepository = new UploadReturnCodesMappingTableRepository(webClientFactory, retryBackoffSpec);
	}

	private static SetupComponentCMTablePayload generatePayload(final String electionEventId, final String verificationCardSetId,
			final int chunkId) {

		final Random random = RandomFactory.createRandom();
		final Alphabet base64Alphabet = Base64Alphabet.getInstance();
		final ImmutableMap<String, String> returnCodesMappingTable = ImmutableMap.of(
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet),
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet)
		);

		return new SetupComponentCMTablePayload.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setChunkId(chunkId)
				.setReturnCodesMappingTable(returnCodesMappingTable)
				.build();
	}

	@BeforeEach
	@SuppressWarnings({ "unchecked", "rawtypes" })
	void setUp() {
		electionEventId = UUID_GENERATOR.generate();
		verificationCardSetId = UUID_GENERATOR.generate();
		payloads = ImmutableList.of(
				generatePayload(electionEventId, verificationCardSetId, 0),
				generatePayload(electionEventId, verificationCardSetId, 1)
		);

		final WebClient webClient = mock(WebClient.class);
		requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
		requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
		final WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
		mono = mock(Mono.class);

		when(webClientFactory.getWebClient(anyString())).thenReturn(webClient);
		when(webClient.post()).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.contentType(any())).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.accept(any())).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.body(any(), any(Class.class))).thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
		when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
		when(responseSpec.toBodilessEntity()).thenReturn(mono);
		when(mono.retryWhen(any())).thenReturn(mono);
	}

	@Test
	@DisplayName("a successful response does not throw")
	void successfulResponse() {
		when(mono.block()).thenReturn(new ResponseEntity<>(HttpStatus.OK));

		assertDoesNotThrow(() -> uploadReturnCodesMappingTableRepository.upload(electionEventId, verificationCardSetId, payloads));

		verify(requestBodyUriSpec).contentType(MediaType.APPLICATION_NDJSON);
		verify(requestBodyUriSpec).body(any(), any(Class.class));
	}

	@Test
	@DisplayName("an unsuccessful response throws IllegalStateException")
	void unsuccessfulResponse() {
		when(mono.block()).thenReturn(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR));

		assertThrows(IllegalStateException.class,
				() -> uploadReturnCodesMappingTableRepository.upload(electionEventId, verificationCardSetId, payloads));
	}

	@Test
	@DisplayName("no response throws NullPointerException")
	void noResponse() {
		when(mono.block()).thenReturn(null);

		assertThrows(NullPointerException.class,
				() -> uploadReturnCodesMappingTableRepository.upload(electionEventId, verificationCardSetId, payloads));
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void nullParams() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> uploadReturnCodesMappingTableRepository.upload(null, verificationCardSetId, payloads)),
				() -> assertThrows(NullPointerException.class,
						() -> uploadReturnCodesMappingTableRepository.upload(electionEventId, null, payloads)),
				() -> assertThrows(NullPointerException.class,
						() -> uploadReturnCodesMappingTableRepository.upload(electionEventId, verificationCardSetId, null))
		);
	}

	@Test
	@DisplayName("invalid ids throws FailedValidationException")
	void invalidIds() {
		assertAll(
				() -> assertThrows(FailedValidationException.class,
						() -> uploadReturnCodesMappingTableRepository.upload(INVALID_ID, verificationCardSetId, payloads)),
				() -> assertThrows(FailedValidationException.class,
						() -> uploadReturnCodesMappingTableRepository.upload(electionEventId, INVALID_ID, payloads))
		);
	}

}
