/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Locale;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.securedatamanager.services.application.exception.CheckedIllegalStateException;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;
import ch.post.it.evoting.securedatamanager.tally.MixnetShufflePayloadFileRepository;

class MixOfflineFacadeTest {

	private static final int UUID_LENGTH = 32;
	private static final RandomService randomService = new RandomService();
	private static String electionEventId;
	private static String ballotBoxId = "ballotBoxId";

	private BallotBoxService ballotBoxService;
	private MixnetShufflePayloadFileRepository shufflepayloadFileRepository;
	private FactorizeService factorizeService;
	private VotePrimeFactorsFileRepository votePrimeFactorsFileRepository;
	private BallotService ballotService;
	private MixOfflineFacade mixFacade;
	private MixDecOfflineService mixDecryptService;
	private FactorizedVotesService factorizedVotesService;
	private SignatureKeystoreService<Alias> signatureKeystoreSdmTallyService;

	@BeforeAll
	static void setUpSuite() {
		electionEventId = genValidUUID();
		ballotBoxId = genValidUUID();
	}

	@BeforeEach
	void setUp() {
		ballotBoxService = mock(BallotBoxService.class);
		shufflepayloadFileRepository = mock(MixnetShufflePayloadFileRepository.class);
		final MixnetFinalPayloadFileRepository finalPayloadFileRepository = mock(MixnetFinalPayloadFileRepository.class);
		factorizeService = mock(FactorizeService.class);
		votePrimeFactorsFileRepository = mock(VotePrimeFactorsFileRepository.class);
		ballotService = mock(BallotService.class);
		mixDecryptService = mock(MixDecOfflineService.class);
		factorizedVotesService = mock(FactorizedVotesService.class);
		signatureKeystoreSdmTallyService = mock(SignatureKeystoreService.class);

		mixFacade = new MixOfflineFacade(ballotBoxService, shufflepayloadFileRepository, finalPayloadFileRepository,
				factorizeService, votePrimeFactorsFileRepository, ballotService, mixDecryptService,
				factorizedVotesService, signatureKeystoreSdmTallyService);
	}

	@Test
	void mixFacadeThrowsForInvalidUUID() {
		assertThrows(FailedValidationException.class, () -> mixFacade.mixOffline("", ballotBoxId));
		assertThrows(FailedValidationException.class, () -> mixFacade.mixOffline(electionEventId, ""));
	}

	@Test
	void mixFacadeThrowsWhenBallotBoxIsNotDownloaded() throws ResourceNotFoundException {
		when(ballotBoxService.isDownloaded(ballotBoxId)).thenReturn(false);
		assertThrows(CheckedIllegalStateException.class, () -> mixFacade.mixOffline(electionEventId, ballotBoxId));
	}

	private static String genValidUUID() {
		return randomService.genRandomBase16String(UUID_LENGTH).toLowerCase(Locale.ROOT);
	}
}
