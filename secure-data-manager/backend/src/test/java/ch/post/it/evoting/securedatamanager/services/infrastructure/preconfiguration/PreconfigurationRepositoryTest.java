/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SignatureException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.json.JsonObject;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.util.Chars;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.support.AnnotationConfigContextLoader;

import com.orientechnologies.orient.core.db.document.ODatabaseDocument;
import com.orientechnologies.orient.core.metadata.schema.OClass;
import com.orientechnologies.orient.core.metadata.schema.OSchema;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.configuration.PrimesMappingPayload;
import ch.post.it.evoting.securedatamanager.WithKeyStoreTest;
import ch.post.it.evoting.securedatamanager.config.commons.utils.JsonUtils;
import ch.post.it.evoting.securedatamanager.services.domain.config.Config;
import ch.post.it.evoting.securedatamanager.services.infrastructure.DatabaseManager;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;

/**
 *
 */
@ExtendWith({ SpringExtension.class, MockitoExtension.class })
@ContextConfiguration(classes = Config.class, loader = AnnotationConfigContextLoader.class)
@ActiveProfiles("test")
class PreconfigurationRepositoryTest extends WithKeyStoreTest {
	private static final Set<String> SYSTEM_CLASSES = new HashSet<>(
			asList("OFunction", "OIdentity", "ORestricted", "ORIDs", "ORole", "OSchedule", "OTriggered", "OUser", "OSecurityPolicy"));

	@Autowired
	private DatabaseManager manager;

	@Value("${elections.config.filename}")
	private String filename;

	@Autowired
	private PreconfigurationRepository repository;

	@Autowired
	@Qualifier("keystoreServiceSdmConfig")
	private SignatureKeystoreService<Alias> sdmSignatureKeystoreServiceSdmConfig;

	@Autowired
	@Qualifier("keystoreServiceSdmTally")
	private SignatureKeystoreService<Alias> sdmSignatureKeystoreServiceSdmTally;

	@AfterEach
	void tearDown() throws IOException {
		try (final ODatabaseDocument database = manager.openDatabase()) {
			final OSchema schema = database.getMetadata().getSchema();
			for (final OClass oClass : schema.getClasses()) {
				if (!SYSTEM_CLASSES.contains(oClass.getName())) {
					oClass.truncate();
				}
			}
		}
	}

	@Test
	void readFromFileAndSave() throws IOException, URISyntaxException {
		final Path path = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource(filename)).toURI());
		final String result = repository.readFromFileAndSave(path.toAbsolutePath().toString());

		assertNotNull(result);
		final JsonObject jsonObject = JsonUtils.getJsonObject(result);
		assertNotNull(jsonObject);
		assertFalse(jsonObject.isEmpty());
		assertFalse(jsonObject.getJsonArray(JsonConstants.ADMINISTRATION_AUTHORITIES).isEmpty());
		assertFalse(jsonObject.getJsonArray(JsonConstants.ELECTION_EVENTS).isEmpty());
		assertFalse(jsonObject.getJsonArray(JsonConstants.VOTING_CARD_SETS).isEmpty());
		assertFalse(jsonObject.getJsonArray(JsonConstants.BALLOT_BOXES).isEmpty());
	}

	@Test
	void readFromFileAndSaveExceptionDuplicated() throws IOException, URISyntaxException {
		final Path path = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource(filename)).toURI());
		repository.readFromFileAndSave(path.toAbsolutePath().toString());
		final String result = repository.readFromFileAndSave(path.toAbsolutePath().toString());

		assertNotNull(result);
		final JsonObject jsonObject = JsonUtils.getJsonObject(result);
		assertNotNull(jsonObject);
		assertFalse(jsonObject.isEmpty());
		assertTrue(jsonObject.getJsonArray(JsonConstants.ADMINISTRATION_AUTHORITIES).isEmpty());
		assertTrue(jsonObject.getJsonArray(JsonConstants.ELECTION_EVENTS).isEmpty());
		assertTrue(jsonObject.getJsonArray(JsonConstants.VOTING_CARD_SETS).isEmpty());
		assertTrue(jsonObject.getJsonArray(JsonConstants.BALLOT_BOXES).isEmpty());
	}

	@Test
	void readFromPrimeFiles() throws IOException, SignatureException {
		final String electionEventId = "e3e3c2fd8a16489291c5c24e7b74b26e";
		final byte[] representationsFileBytes = IOUtils.toByteArray(
				Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream("primes.csv")));

		final String representationsB64 = new String(representationsFileBytes, StandardCharsets.UTF_8);

		final String crlf = String.valueOf(new char[] { Chars.CR, Chars.LF });
		final List<Integer> primes = Arrays.stream(representationsB64.split(crlf))
				.map(Integer::valueOf)
				.collect(Collectors.toList());

		assertThat("null primes", primes, is(notNullValue()));
		assertThat("empty primes", primes.size(), is(greaterThan(0)));

		final Map<String, Integer> primesMapping = new HashMap<>();

		primes.forEach(v -> primesMapping.put(UUID.randomUUID().toString(), v));

		final PrimesMappingPayload payload = new PrimesMappingPayload(primesMapping);
		final Hashable additionalContextData = ChannelSecurityContextData.mappingTable(electionEventId);

		final byte[] signature = sdmSignatureKeystoreServiceSdmConfig.generateSignature(payload, additionalContextData);

		payload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

		assertThat(payload.getPrimeMapping(), is(notNullValue()));
		assertThat(payload.getSignature(), is(notNullValue()));
		assertThat(payload.getSignature().getSignatureContents(), is(notNullValue()));
	}
}
