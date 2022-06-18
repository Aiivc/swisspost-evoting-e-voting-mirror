/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URL;
import java.security.SignatureException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.domain.tally.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.securedatamanager.configuration.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.services.application.exception.CheckedIllegalStateException;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.tally.ControlComponentBallotBoxPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.tally.ControlComponentShufflePayloadFileRepository;

class MixOfflineFacadeTest {

	private static final int UUID_LENGTH = 32;
	private static final Random random = RandomFactory.createRandom();
	private static final List<char[]> PASSWORDS = List.of("Password_EB1".toCharArray(), "Password_EB2".toCharArray());
	private static String electionEventId;
	private static String ballotBoxId;
	private static String ballotId;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static List<ControlComponentBallotBoxPayload> controlComponentBallotBoxPayloads;
	private static List<ControlComponentShufflePayload> responseControlComponentShufflePayloads;

	private BallotBoxService ballotBoxService;
	private ControlComponentBallotBoxPayloadFileRepository controlComponentBallotBoxPayloadFileRepository;
	private ControlComponentShufflePayloadFileRepository controlComponentShufflePayloadFileRepository;
	private ElectionEventContextPayloadService electionEventContextPayloadService;
	private VerifyMixDecOfflineAlgorithm verifyMixDecOfflineAlgorithm;
	private SignatureKeystore<Alias> signatureKeystoreSdmTallyService;
	private MixOfflineFacade mixFacade;

	@BeforeAll
	static void setUpSuite() {
		electionEventId = genValidUUID();
		ballotBoxId = genValidUUID();
		ballotId = genValidUUID();
	}

	@BeforeEach
	void setUp() throws IOException {
		ballotBoxService = mock(BallotBoxService.class);
		electionEventContextPayloadService = mock(ElectionEventContextPayloadService.class);
		controlComponentBallotBoxPayloadFileRepository = mock(ControlComponentBallotBoxPayloadFileRepository.class);
		controlComponentShufflePayloadFileRepository = mock(ControlComponentShufflePayloadFileRepository.class);
		signatureKeystoreSdmTallyService = mock(SignatureKeystore.class);
		verifyMixDecOfflineAlgorithm = mock(VerifyMixDecOfflineAlgorithm.class);
		final MixnetInitialCiphertextsAlgorithm mixnetInitialCiphertextsAlgorithm = new MixnetInitialCiphertextsAlgorithm(
				ElGamalFactory.createElGamal());

		final ProcessPlaintextsService processPlaintextsService = mock(ProcessPlaintextsService.class);
		final TallyComponentVotesService tallyComponentVotesService = mock(TallyComponentVotesService.class);
		final MixDecOfflineService mixDecOfflineService = mock(MixDecOfflineService.class);
		final VerifyMixDecOfflineService verifyMixDecOfflineService = new VerifyMixDecOfflineService(signatureKeystoreSdmTallyService,
				verifyMixDecOfflineAlgorithm, mixnetInitialCiphertextsAlgorithm, controlComponentShufflePayloadFileRepository,
				controlComponentBallotBoxPayloadFileRepository);

		mixFacade = new MixOfflineFacade(ballotBoxService, processPlaintextsService, electionEventContextPayloadService, tallyComponentVotesService,
				mixDecOfflineService, signatureKeystoreSdmTallyService, verifyMixDecOfflineService);

		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final URL electionContextPayloadUrl = MixOfflineFacadeTest.class.getResource(
				"/" + MixOfflineFacadeTest.class.getSimpleName() + "/electionEventContextPayload.json");
		electionEventContextPayload = mapper.readValue(electionContextPayloadUrl, ElectionEventContextPayload.class);

		final Resource confirmedPayloadsResource = new ClassPathResource(
				"/" + MixOfflineFacadeTest.class.getSimpleName() + "/controlComponentBallotBoxPayloads.json");
		controlComponentBallotBoxPayloads = mapper.readValue(confirmedPayloadsResource.getFile(), new TypeReference<>() {
		});

		final Resource shufflePayloadsResource = new ClassPathResource(
				"/" + MixOfflineFacadeTest.class.getSimpleName() + "/controlComponentShufflePayloads.json");
		responseControlComponentShufflePayloads = mapper.readValue(shufflePayloadsResource.getFile(), new TypeReference<>() {
		});
	}

	@Test
	void mixFacadeThrowsForInvalidUUID() {
		assertThrows(FailedValidationException.class, () -> mixFacade.mixOffline("", ballotBoxId, PASSWORDS));
		assertThrows(FailedValidationException.class, () -> mixFacade.mixOffline(electionEventId, "", PASSWORDS));
	}

	@Test
	void mixFacadeThrowsWhenBallotBoxIsNotDownloaded() throws ResourceNotFoundException {
		when(ballotBoxService.isDownloaded(ballotBoxId)).thenReturn(false);
		assertThrows(CheckedIllegalStateException.class, () -> mixFacade.mixOffline(electionEventId, ballotBoxId, PASSWORDS));
	}

	@Test
	void mixFacadeThrowsWhenMixingDecryptionNotValid() throws ResourceNotFoundException, SignatureException {
		when(ballotBoxService.getBallotId(ballotBoxId)).thenReturn(ballotId);
		when(ballotBoxService.isDownloaded(ballotBoxId)).thenReturn(true);
		when(electionEventContextPayloadService.load(electionEventId)).thenReturn(electionEventContextPayload);
		when(signatureKeystoreSdmTallyService.verifySignature(any(), any(), any(), any())).thenReturn(true);
		when(controlComponentBallotBoxPayloadFileRepository.getPayload(anyString(), anyString(), anyString(), anyInt())).thenReturn(
				controlComponentBallotBoxPayloads.get(0));
		when(controlComponentShufflePayloadFileRepository.getPayload(anyString(), anyString(), anyString(), anyInt())).thenReturn(
				responseControlComponentShufflePayloads.get(0));
		when(verifyMixDecOfflineAlgorithm.verifyMixDecOffline(any(), any())).thenReturn(false);

		assertThrows(IllegalStateException.class, () -> mixFacade.mixOffline(electionEventId, ballotBoxId, PASSWORDS));
	}

	private static String genValidUUID() {
		return random.genRandomBase16String(UUID_LENGTH).toLowerCase(Locale.ROOT);
	}
}
