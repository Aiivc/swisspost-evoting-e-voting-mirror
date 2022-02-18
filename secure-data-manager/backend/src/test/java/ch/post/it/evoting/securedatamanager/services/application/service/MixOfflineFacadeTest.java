/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.util.Random;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalKeyPair;
import ch.post.it.evoting.cryptolib.elgamal.service.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.MixnetShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.generators.MixnetShufflePayloadGenerator;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.securedatamanager.commons.CryptolibPayloadSignatureService;
import ch.post.it.evoting.securedatamanager.services.application.exception.CheckedIllegalStateException;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.writers.VotePrimeFactorsFileRepository;
import ch.post.it.evoting.securedatamanager.services.domain.model.mixing.MixingKeys;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.mixnetpayload.MixnetFinalPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.mixnetpayload.MixnetShufflePayloadFileRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;

class MixOfflineFacadeTest {

	private static final String RESOURCES_FOLDER_NAME = "MixOfflineFacadeTest";

	private static final int NUM_VOTES = 10;
	private static final int UUID_LENGTH = 32;
	private static final RandomService randomService = new RandomService();
	private static String electionEventId;
	private static String ballotBoxId = "ballotBoxId";
	private static String administrationBoardPrivateKey;
	private static Ballot ballot;
	private static String ballotId;
	private final Random random = new SecureRandom();
	private MixnetShufflePayload lastMixnetShufflePayload;
	private BallotBoxService ballotBoxService;
	private MixnetShufflePayloadFileRepository shufflepayloadFileRepository;
	private FactorizeService factorizeService;
	private VotePrimeFactorsFileRepository votePrimeFactorsFileRepository;
	private BallotService ballotService;
	private MixOfflineFacade mixFacade;
	private MixDecryptService mixDecryptService;
	private MixDecryptService.Result result;
	private MixingKeys mixingKeys;
	private CryptolibPayloadSignatureService signatureService;
	private MixnetShufflePayloadService mixnetShufflePayloadService;

	@BeforeAll
	static void setUpSuite() throws IOException, URISyntaxException {
		electionEventId = genValidUUID();
		ballotId = genValidUUID();
		ballotBoxId = genValidUUID();
		ballot = getBallotFromResourceFolder();
		administrationBoardPrivateKey = readAdminBoardPrivateKey();
	}

	private static Ballot getBallotFromResourceFolder() throws IOException {
		return new ObjectMapper().readValue(
				GenerateVerificationDataTest.class.getClassLoader().getResource(RESOURCES_FOLDER_NAME + File.separator + "ballotForMixing.json"),
				Ballot.class);
	}

	private static String readAdminBoardPrivateKey() throws IOException, URISyntaxException {
		return new String(Files.readAllBytes(Paths.get(
				GenerateVerificationDataTest.class.getClassLoader().getResource(RESOURCES_FOLDER_NAME + File.separator + "adminBoardPrivateKey.pem")
						.toURI())), StandardCharsets.UTF_8);
	}

	@BeforeEach
	void setUp() throws GeneralCryptoLibException, IOException {
		ballotBoxService = mock(BallotBoxService.class);
		final BallotBoxRepository ballotBoxRepository = mock(BallotBoxRepository.class);
		shufflepayloadFileRepository = mock(MixnetShufflePayloadFileRepository.class);
		final MixnetFinalPayloadFileRepository finalPayloadFileRepository = mock(MixnetFinalPayloadFileRepository.class);
		final ConfigurationEntityStatusService configurationEntityStatusService = mock(ConfigurationEntityStatusService.class);
		factorizeService = mock(FactorizeService.class);
		votePrimeFactorsFileRepository = mock(VotePrimeFactorsFileRepository.class);
		ballotService = mock(BallotService.class);
		mixDecryptService = mock(MixDecryptService.class);
		mixnetShufflePayloadService = mock(MixnetShufflePayloadService.class);

		//Have to use real group because of cryptolib properties
		final GqGroup group = GroupTestData.getLargeGqGroup();
		final int numVotes = random.nextInt(10) + 2;
		final int voteSize = random.nextInt(10) + 1;
		final int nodeId = random.nextInt(3) + 1;
		lastMixnetShufflePayload = new MixnetShufflePayloadGenerator(group).genPayload(numVotes, voteSize, nodeId);
		result = new MixDecryptResultGenerator(group).genMixDecryptResult(numVotes, voteSize);

		final ElGamalEncryptionParameters encryptionParameters = new ElGamalEncryptionParameters(group.getP(), group.getQ(),
				group.getGenerator().getValue());
		final String encodedelectoralBoardPrivateKey = generateEncodedElGamalPrivateKey(encryptionParameters);

		mixingKeys = new MixingKeys(administrationBoardPrivateKey, encodedelectoralBoardPrivateKey, "");

		final HashService hashService = HashService.getInstance();
		signatureService = mock(CryptolibPayloadSignatureService.class);
		final AdminBoardService adminBoardService = mock(AdminBoardService.class);

		mixFacade = new MixOfflineFacade(ballotBoxService, ballotBoxRepository, shufflepayloadFileRepository, finalPayloadFileRepository,
				configurationEntityStatusService, factorizeService, votePrimeFactorsFileRepository, ballotService, mixDecryptService, hashService,
				signatureService, adminBoardService, mixnetShufflePayloadService);
	}

	private String generateEncodedElGamalPrivateKey(final ElGamalEncryptionParameters encryptionParameters) throws GeneralCryptoLibException {
		final ElGamalService elGamalService = new ElGamalService();
		final ElGamalKeyPair electoralBoardKeyPair = elGamalService.generateKeyPair(encryptionParameters, NUM_VOTES);
		final String electoralBoardPrivateKeyJson = electoralBoardKeyPair.getPrivateKeys().toJson();
		final byte[] electoralBoardPrivateKeyJsonBytes = electoralBoardPrivateKeyJson.getBytes(StandardCharsets.UTF_8);
		final byte[] electoralBoardPrivateKeyJsonBytesBase64Encoded = Base64.getEncoder().encode(electoralBoardPrivateKeyJsonBytes);
		return new String(electoralBoardPrivateKeyJsonBytesBase64Encoded, StandardCharsets.ISO_8859_1);
	}

	@Test
	void mixDecryptMixesFactorizesAndPersists() throws ResourceNotFoundException, PayloadSignatureException {
		when(ballotBoxService.getBallotId(ballotBoxId)).thenReturn(ballotId);
		when(ballotBoxService.isDownloaded(ballotBoxId)).thenReturn(true);
		when(ballotBoxService.hasDownloadedBallotBoxConfirmedVotes(electionEventId, ballotId, ballotBoxId)).thenReturn(true);
		when(shufflepayloadFileRepository.getPayload(eq(electionEventId), eq(ballotId), eq(ballotBoxId), anyInt()))
				.thenReturn(lastMixnetShufflePayload);
		when(mixDecryptService.mixDecryptOffline(any(), any(), any(), any(), any())).thenReturn(result);
		when(ballotService.getBallot(electionEventId, ballotId)).thenReturn(ballot);
		when(mixnetShufflePayloadService.areOnlinePayloadSignaturesValid(any(), any(), any())).thenReturn(true);
		final CryptoPrimitivesPayloadSignature signature = mock(CryptoPrimitivesPayloadSignature.class);
		when(signatureService.sign(any(), any(), any())).thenReturn(signature);

		assertDoesNotThrow(() -> mixFacade.mixOffline(electionEventId, ballotBoxId, mixingKeys));

		verify(mixDecryptService).mixDecryptOffline(any(), any(), any(), any(), any());
		verify(factorizeService).factorize((GroupVector<GqElement, GqGroup>) any(), anyList(), anyInt());
		verify(votePrimeFactorsFileRepository).saveDecompressedVotes(any(), anyString(), anyString(), anyString(), any());
	}

	@Test
	void mixFacadeThrowsForInvalidUUID() {
		assertThrows(FailedValidationException.class, () -> mixFacade.mixOffline("", ballotBoxId, mixingKeys));
		assertThrows(FailedValidationException.class, () -> mixFacade.mixOffline(electionEventId, "", mixingKeys));
	}

	@Test
	void mixFacadeThrowsWhenBallotBoxIsNotDownloaded() throws ResourceNotFoundException {
		when(ballotBoxService.isDownloaded(ballotBoxId)).thenReturn(false);
		assertThrows(CheckedIllegalStateException.class, () -> mixFacade.mixOffline(electionEventId, ballotBoxId, mixingKeys));
	}

	private static String genValidUUID() {
		return randomService.genRandomBase16String(UUID_LENGTH).toLowerCase(Locale.ROOT);
	}
}
