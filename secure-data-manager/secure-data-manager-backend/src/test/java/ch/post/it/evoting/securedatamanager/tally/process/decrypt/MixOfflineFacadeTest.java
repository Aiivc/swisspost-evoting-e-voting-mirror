/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.decrypt;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.securedatamanager.shared.Constants.BALLOT_BOX_CANNOT_BE_MIXED_MESSAGE;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.common.SafePasswordHolder;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline.GetMixnetInitialCiphertextsAlgorithm;
import ch.post.it.evoting.evotinglibraries.toolbox.BigIntegerExponentiationOptimizer;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ControlComponentBallotBoxPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ControlComponentShufflePayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentPublicKeysPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentTallyDataPayloadService;
import ch.post.it.evoting.securedatamanager.tally.process.ElectionEventContextPayloadSignatureService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.MixDecOfflineService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.ProcessPlaintextsService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.VerifyMixDecOfflineService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline.VerifyVotingClientProofsService;
import ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixonline.GetMixnetInitialCiphertextsService;

@ExtendWith(MockitoExtension.class)
class MixOfflineFacadeTest {

	private static final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();

	private static final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
	private static ElectionEventContextPayload electionEventContextPayload;
	@Mock
	private IdentifierValidationService identifierValidationService;

	@Mock
	private BallotBoxService ballotBoxService;

	@Mock
	private ControlComponentBallotBoxPayloadFileRepository controlComponentBallotBoxPayloadFileRepository;

	@Mock
	private ControlComponentShufflePayloadFileRepository controlComponentShufflePayloadFileRepository;

	@Mock(answer = Answers.RETURNS_DEEP_STUBS)
	private ElectionEventContextPayloadService electionEventContextPayloadService;

	@Mock
	private SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadService;

	@Mock
	private SetupComponentPublicKeysPayloadService setupComponentPublicKeysPayloadService;

	@Mock
	private TallyComponentVotesService tallyComponentVotesService;

	@Mock
	private TallyComponentShufflePayloadFileRepository tallyComponentShufflePayloadFileRepository;

	@Mock
	private ElectionEventContextPayloadSignatureService electionEventContextPayloadSignatureService;

	@Mock
	private SignatureKeystore<Alias> signatureKeystoreSdmTallyService;

	@Mock
	private VerifyMixDecOfflineService verifyMixDecOfflineService;

	@Mock
	private VerifyVotingClientProofsService verifyVotingClientProofsService;

	@InjectMocks
	private MixOfflineFacade mixFacade;

	@BeforeAll
	static void setUpAll() {
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();
	}

	@Nested
	class ValidateInputTest {

		private static final ImmutableList<SafePasswordHolder> PASSWORDS = ImmutableList.of(
				new SafePasswordHolder("Password_ElectoralBoard1".toCharArray()),
				new SafePasswordHolder("Password_ElectoralBoard2".toCharArray()));
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			final GetMixnetInitialCiphertextsAlgorithm getMixnetInitialCiphertextsAlgorithm = new GetMixnetInitialCiphertextsAlgorithm(
					HashFactory.createHash(),
					BaseEncodingFactory.createBase64(),
					ElGamalFactory.createElGamal());
			final GetMixnetInitialCiphertextsService getMixnetInitialCiphertextsService = new GetMixnetInitialCiphertextsService(
					identifierValidationService, primesMappingTableAlgorithms,
					getMixnetInitialCiphertextsAlgorithm);
			final ProcessPlaintextsService processPlaintextsService = mock(ProcessPlaintextsService.class);
			final MixDecOfflineService mixDecOfflineService = mock(MixDecOfflineService.class);
			final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer = new BigIntegerExponentiationOptimizer(
					BigIntegersOptimizations.BlockWidth.MICRO);
			final VerifyMixOfflineService verifyMixOfflineService = new VerifyMixOfflineService(signatureKeystoreSdmTallyService,
					verifyMixDecOfflineService, identifierValidationService, verifyVotingClientProofsService, getMixnetInitialCiphertextsService,
					setupComponentTallyDataPayloadService, setupComponentPublicKeysPayloadService, BigIntegersOptimizations.BlockWidth.MICRO,
					bigIntegerExponentiationOptimizer, primesMappingTableAlgorithms, controlComponentShufflePayloadFileRepository,
					controlComponentBallotBoxPayloadFileRepository);

			mixFacade = new MixOfflineFacade(ballotBoxService, mixDecOfflineService, verifyMixOfflineService, processPlaintextsService,
					tallyComponentVotesService, signatureKeystoreSdmTallyService, electionEventContextPayloadService,
					tallyComponentShufflePayloadFileRepository, electionEventContextPayloadSignatureService);

			electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
			ballotBoxId = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().get(0).getBallotBoxId();
		}

		@Test
		void mixFacadeThrowsForInvalidUUID() {
			assertThrowsExactly(FailedValidationException.class, () -> mixFacade.mixOffline("", ballotBoxId, PASSWORDS));
			assertThrowsExactly(FailedValidationException.class, () -> mixFacade.mixOffline(electionEventId, "", PASSWORDS));
		}

		@Test
		void mixFacadeThrowsWhenBallotBoxIsNotDownloaded() {
			when(ballotBoxService.isDownloaded(ballotBoxId)).thenReturn(false);
			when(electionEventContextPayloadService.load(electionEventId)).thenReturn(electionEventContextPayload);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> mixFacade.mixOffline(electionEventId, ballotBoxId, PASSWORDS));

			final String errorMessage = "Ballot box has not been downloaded, hence it cannot be mixed. [electionEventId: %s, ballotBoxId: %s]"
					.formatted(electionEventId, ballotBoxId);
			assertEquals(errorMessage, exception.getMessage());
		}
	}

	@Nested
	class ValidateMixIsAllowedTest {
		private static final int GRACE_PERIOD = 3600;

		private ElectionEventContext electionEventContextSpy;
		private VerificationCardSetContext verificationCardSetContextSpy;
		private LocalDateTime electionEndTime;
		private LocalDateTime currentTime;

		@BeforeEach
		void setUp() {
			currentTime = LocalDateTimeUtils.now();
			electionEndTime = currentTime.plusSeconds(3600);

			electionEventContextSpy = spy(electionEventContextPayload.getElectionEventContext());
			verificationCardSetContextSpy = spy(electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().getFirst());

			when(verificationCardSetContextSpy.getGracePeriod()).thenReturn(GRACE_PERIOD);
			when(electionEventContextSpy.finishTime()).thenReturn(electionEndTime);

		}

		@Test
		@DisplayName("Test ballot box can be mixed at any time.")
		void testBallotBox() {
			when(verificationCardSetContextSpy.isTestBallotBox()).thenReturn(true);

			assertDoesNotThrow(() -> mixFacade.validateMixIsAllowed(electionEventContextSpy, verificationCardSetContextSpy, () -> currentTime));
		}

		@Test
		@DisplayName("Possible to mix after the grace period has expired.")
		void prodBallotBoxWithElectionFinished() {
			when(verificationCardSetContextSpy.isTestBallotBox()).thenReturn(false);

			assertDoesNotThrow(() -> mixFacade.validateMixIsAllowed(electionEventContextSpy, verificationCardSetContextSpy,
					() -> electionEndTime.plusSeconds(GRACE_PERIOD).plusSeconds(1)));
		}

		@Test
		@DisplayName("Not possible to mix before the election finish, including grace period has expired")
		void prodBallotBoxWithElectionNotFinished() {
			when(verificationCardSetContextSpy.isTestBallotBox()).thenReturn(false);

			final IllegalStateException illegalStateException = assertThrowsExactly(IllegalStateException.class,
					() -> mixFacade.validateMixIsAllowed(electionEventContextSpy, verificationCardSetContextSpy,
							() -> electionEndTime.plusSeconds(GRACE_PERIOD)));

			final String errorMessage = (BALLOT_BOX_CANNOT_BE_MIXED_MESSAGE + "[isTestBallotBox: %s, finishTime: %s, electionEventId: %s, ballotBoxId: %s]")
					.formatted(false, electionEndTime, electionEventContextSpy.electionEventId(), verificationCardSetContextSpy.getBallotBoxId());
			assertEquals(errorMessage, illegalStateException.getMessage());
		}
	}

	@Nested
	class ValidateBallotBoxConsistencyTest {

		private static final String ID_0 = "00000000000000000000000000000000";
		private static final String ID_1 = "11111111111111111111111111111111";
		private static final String ID_2 = "22222222222222222222222222222222";
		private static final String ID_3 = "33333333333333333333333333333333";

		private VerificationCardSetContext.Builder verificationCardSetContextBuilder;
		private ElectionEventContext electionEventContextSpy;
		private String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventContextSpy = spy(electionEventContextPayloadGenerator.generate().getElectionEventContext());
			electionEventId = electionEventContextSpy.electionEventId();
			final VerificationCardSetContext verificationCardSetContext = electionEventContextSpy
					.verificationCardSetContexts()
					.get(0);
			verificationCardSetContextBuilder = new VerificationCardSetContext.Builder()
					.setVerificationCardSetId(verificationCardSetContext.getVerificationCardSetId())
					.setVerificationCardSetAlias(verificationCardSetContext.getVerificationCardSetAlias())
					.setVerificationCardSetDescription(verificationCardSetContext.getVerificationCardSetDescription())
					.setBallotBoxId(verificationCardSetContext.getBallotBoxId())
					.setBallotBoxStartTime(verificationCardSetContext.getBallotBoxStartTime())
					.setBallotBoxFinishTime(verificationCardSetContext.getBallotBoxFinishTime())
					.setTestBallotBox(verificationCardSetContext.isTestBallotBox())
					.setNumberOfEligibleVoters(verificationCardSetContext.getNumberOfEligibleVoters())
					.setGracePeriod(verificationCardSetContext.getGracePeriod())
					.setPrimesMappingTable(verificationCardSetContext.getPrimesMappingTable())
					.setElectoralModelContext(verificationCardSetContext.getElectoralModelContext());
		}

		@Test
		@DisplayName("Same unordered content in DB and in context pass validation.")
		void eventAndDbContainSameIds() {
			when(ballotBoxService.getBallotBoxIds(any())).thenReturn(ImmutableList.of(ID_1, ID_2, ID_3));
			when(electionEventContextSpy.verificationCardSetContexts())
					.thenReturn(ImmutableList.of(
							verificationCardSetContextBuilder.setBallotBoxId(ID_3).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_1).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_2).build()
					));

			assertDoesNotThrow(() -> mixFacade.validateBallotBoxConsistency(electionEventContextSpy));
		}

		@Test
		@DisplayName("Break if there is a count mismatch between the DB and context.")
		void eventAndDbContainDifferentIdsCount() {
			when(ballotBoxService.getBallotBoxIds(any())).thenReturn(ImmutableList.of(ID_1, ID_2, ID_3, ID_3));
			when(electionEventContextSpy.verificationCardSetContexts()).thenReturn(
					ImmutableList.of(
							verificationCardSetContextBuilder.setBallotBoxId(ID_3).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_1).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_2).build()
					));

			final IllegalStateException illegalStateException = assertThrowsExactly(IllegalStateException.class,
					() -> mixFacade.validateBallotBoxConsistency(electionEventContextSpy));

			final String errorMessage =
					"The number of ballot boxes in the DB and in the context mismatch. [electionEventId: %s, dbCount: %s, contextCount: %s]"
							.formatted(electionEventId, 4, 3);
			assertEquals(errorMessage, illegalStateException.getMessage());
		}

		@Test
		@DisplayName("Break if there is a different ID between the DB and context.")
		void eventAndDbContainDifferentIds() {
			when(ballotBoxService.getBallotBoxIds(any())).thenReturn(ImmutableList.of(ID_1, ID_0, ID_3));
			when(electionEventContextSpy.verificationCardSetContexts()).thenReturn(
					ImmutableList.of(
							verificationCardSetContextBuilder.setBallotBoxId(ID_3).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_1).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_2).build()
					));

			final IllegalStateException illegalStateException = assertThrowsExactly(IllegalStateException.class,
					() -> mixFacade.validateBallotBoxConsistency(electionEventContextSpy));

			final String errorMessage =
					"The ballot boxes are not the same in the DB and in the context. [electionEventId: %s, dbContent: %s, contextContent: %s]"
							.formatted(electionEventId, ImmutableSet.of(ID_1, ID_3, ID_0), ImmutableSet.of(ID_1, ID_3, ID_2));
			assertEquals(errorMessage, illegalStateException.getMessage());
		}

		@Test
		@DisplayName("Break if there is a duplicate value in the DB.")
		void dDbContainDuplicate() {
			when(ballotBoxService.getBallotBoxIds(any())).thenReturn(ImmutableList.of(ID_1, ID_3, ID_3, ID_2));
			when(electionEventContextSpy.verificationCardSetContexts()).thenReturn(
					ImmutableList.of(
							verificationCardSetContextBuilder.setBallotBoxId(ID_3).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_1).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_0).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_2).build()
					));

			final IllegalStateException illegalStateException = assertThrowsExactly(IllegalStateException.class,
					() -> mixFacade.validateBallotBoxConsistency(electionEventContextSpy));

			final String errorMessage = "There are duplicate values. [electionEventId: %s, dbContent: %s]"
					.formatted(electionEventId, ImmutableList.of(ID_1, ID_3, ID_3, ID_2));
			assertEquals(errorMessage, illegalStateException.getMessage());
		}

		@Test
		@DisplayName("Break if there is a duplicate value in the context.")
		void eventContainDuplicate() {
			when(ballotBoxService.getBallotBoxIds(any())).thenReturn(ImmutableList.of(ID_1, ID_3, ID_0, ID_2));
			when(electionEventContextSpy.verificationCardSetContexts()).thenReturn(
					ImmutableList.of(
							verificationCardSetContextBuilder.setBallotBoxId(ID_3).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_1).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_3).build(),
							verificationCardSetContextBuilder.setBallotBoxId(ID_2).build()
					));

			final IllegalStateException illegalStateException = assertThrowsExactly(IllegalStateException.class,
					() -> mixFacade.validateBallotBoxConsistency(electionEventContextSpy));

			final String errorMessage = "There are duplicate values. [electionEventId: %s, contextContent: %s]"
					.formatted(electionEventId, ImmutableList.of(ID_3, ID_1, ID_3, ID_2));
			assertEquals(errorMessage, illegalStateException.getMessage());
		}
	}

}
