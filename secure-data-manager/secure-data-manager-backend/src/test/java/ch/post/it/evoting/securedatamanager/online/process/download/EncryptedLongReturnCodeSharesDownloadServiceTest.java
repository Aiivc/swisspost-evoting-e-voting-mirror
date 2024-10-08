/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.download;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static java.nio.file.Files.exists;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.io.StringReader;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.IntStream;

import jakarta.json.Json;
import jakarta.json.JsonReader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.VerificationCardSetServiceTestSpringConfig;
import ch.post.it.evoting.securedatamanager.shared.process.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

import reactor.core.publisher.Flux;

@ExtendWith(MockitoExtension.class)
@SpringJUnitConfig(VerificationCardSetServiceTestSpringConfig.class)
class EncryptedLongReturnCodeSharesDownloadServiceTest {

	private static final String ELECTION_EVENT_ID = "A3D790FD1AC543F9B0A05CA79A20C9E2";
	private static final String VERIFICATION_CARD_SET_ID = "74A4E530B24F4086B099D153321CF1B3";
	private static final String PRECOMPUTED_VALUES_PATH = "computeTest";
	private static final String VERIFICATION_CARD_SETS_PATH = "verificationCardSets";

	@Autowired
	private VerificationCardSetDownloadService verificationCardSetDownloadService;
	@Autowired
	private VerificationCardSetRepository verificationCardSetRepositoryMock;
	@Autowired
	private PathResolver pathResolver;
	@Autowired
	private ConfigurationEntityStatusService configurationEntityStatusServiceMock;
	@Autowired
	private EncryptedLongReturnCodeSharesDownloadService encryptedLongReturnCodeSharesDownloadServiceMock;
	@Autowired
	private SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;

	@Test
	void download() throws ResourceNotFoundException, URISyntaxException {
		try (final JsonReader jsonReader = Json.createReader(new StringReader(getVerificationCardSet()))) {
			when(verificationCardSetRepositoryMock.getVerificationCardSetJson(any(), any())).thenReturn(jsonReader.readObject());
		}

		final Path basePath = Paths.get(
				Objects.requireNonNull(EncryptedLongReturnCodeSharesDownloadServiceTest.class.getClassLoader().getResource(PRECOMPUTED_VALUES_PATH))
						.toURI());
		final Path verificationCardSetPath = basePath.resolve(ELECTION_EVENT_ID).resolve(VERIFICATION_CARD_SETS_PATH)
				.resolve(VERIFICATION_CARD_SET_ID);

		final ControlComponentCodeSharesPayloadGenerator controlComponentCodeSharesPayloadGenerator = new ControlComponentCodeSharesPayloadGenerator();
		final ImmutableList<ImmutableList<ControlComponentCodeSharesPayload>> payloads = IntStream.range(0, 3).mapToObj(
				i -> controlComponentCodeSharesPayloadGenerator.generate(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, i, 5)
		).collect(toImmutableList());

		when(pathResolver.resolveVerificationCardSetPath(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)).thenReturn(verificationCardSetPath);
		when(configurationEntityStatusServiceMock.update(anyString(), anyString(), any())).thenReturn("");
		when(setupComponentVerificationDataPayloadFileRepository.getCount(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)).thenReturn(3);
		when(encryptedLongReturnCodeSharesDownloadServiceMock.downloadGenEncLongCodeShares(anyString(), anyString(), anyInt()))
				.thenReturn(Flux.fromIterable(payloads).parallel());

		assertAll(() -> assertDoesNotThrow(
						() -> verificationCardSetDownloadService.download(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)),
				() -> assertTrue(
						exists(verificationCardSetPath.resolve(Constants.CONFIG_FILE_CONTROL_COMPONENT_CODE_SHARES_PAYLOAD + ".0" + Constants.JSON))),
				() -> assertTrue(
						exists(verificationCardSetPath.resolve(Constants.CONFIG_FILE_CONTROL_COMPONENT_CODE_SHARES_PAYLOAD + ".1" + Constants.JSON))),
				() -> assertTrue(exists(verificationCardSetPath.resolve(
						Constants.CONFIG_FILE_CONTROL_COMPONENT_CODE_SHARES_PAYLOAD + ".2" + Constants.JSON))));

	}

	private String getVerificationCardSet() {
		final Random random = RandomFactory.createRandom();
		final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		return """
				{
				  "id": "%s",
				  "defaultTitle": "Default Verification Card Set Title",
				  "defaultDescription": "Default Verification Card Set Description",
				  "alias": "Default VCS Alias",
				  "numberOfVotingCardsToGenerate": 10,
				  "electionEvent": {
				    "id": "%s"
				  },
				  "ballotBox": {
				    "id": "%s"
				  },
				  "status": "%s"
				}
				""".formatted(VERIFICATION_CARD_SET_ID, ELECTION_EVENT_ID, ballotBoxId, Status.COMPUTED.name());
	}

}
