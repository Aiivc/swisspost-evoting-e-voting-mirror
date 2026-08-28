/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.precompute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.toolbox.BigIntegerExponentiationOptimizer;
import ch.post.it.evoting.securedatamanager.setup.process.SetupKeyPairService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetEntity;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;
import ch.post.it.evoting.securedatamanager.shared.workflow.PreWorkflowTask;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@DisplayName("PreComputeService")
class PreComputeServiceTest {

	private static final Random random = RandomFactory.createRandom();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static WorkflowStepRunner workflowStepRunner;
	private static SetupKeyPairService setupKeyPairService;
	private static VerificationCardSetService verificationCardSetService;
	private static ElectionEventContextPayloadService electionEventContextPayloadService;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static ElGamalMultiRecipientKeyPair setupKeyPair;
	private static PreComputeService preComputeService;

	@BeforeAll
	static void setUpAll() {
		electionEventContextPayload = new ElectionEventContextPayloadGenerator().generate();
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		setupKeyPair = ElGamalMultiRecipientKeyPair.genKeyPair(encryptionGroup, 1, random);

		workflowStepRunner = mock(WorkflowStepRunner.class);
		setupKeyPairService = mock(SetupKeyPairService.class);
		verificationCardSetService = mock(VerificationCardSetService.class);
		electionEventContextPayloadService = mock(ElectionEventContextPayloadService.class);
		final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer = mock(BigIntegerExponentiationOptimizer.class);
		final VerificationCardSetPreComputeService verificationCardSetPreComputeService = mock(VerificationCardSetPreComputeService.class);

		preComputeService = new PreComputeService(workflowStepRunner, setupKeyPairService, BigIntegersOptimizations.BlockWidth.BIG,
				verificationCardSetService, bigIntegerExponentiationOptimizer, electionEventContextPayloadService,
				verificationCardSetPreComputeService);
	}

	@Nested
	@DisplayName("preCompute")
	class PreComputeTest {

		private String electionEventId;

		@BeforeEach
		void setUp() {
			reset(workflowStepRunner, setupKeyPairService, verificationCardSetService, electionEventContextPayloadService);
			electionEventId = uuidGenerator.generate();
			when(electionEventContextPayloadService.load(any())).thenReturn(electionEventContextPayload);
			when(setupKeyPairService.load(any())).thenReturn(setupKeyPair);
		}

		@Test
		@DisplayName("with no verification card set to pre-compute does not run the workflow")
		void noReadyVerificationCardSet() {
			when(verificationCardSetService.getVerificationCardSetsForPreComputation()).thenReturn(ImmutableList.of());

			assertFalse(preComputeService.preCompute(electionEventId));

			verifyNoInteractions(workflowStepRunner);
		}

		@Test
		@DisplayName("with claimed verification card sets runs the workflow with one task per set")
		void claimedVerificationCardSets() {
			when(verificationCardSetService.getVerificationCardSetsForPreComputation())
					.thenReturn(ImmutableList.of(newVerificationCardSet(), newVerificationCardSet()));

			final AtomicReference<ImmutableList<WorkflowTask>> capturedTasks = captureWorkflowTasks();

			assertTrue(preComputeService.preCompute(electionEventId));

			assertEquals(2, capturedTasks.get().size());
		}

		@Test
		@DisplayName("failure action releases the claim by resetting the set to READY")
		void failureActionResetsToReady() {
			final VerificationCardSetEntity verificationCardSet = newVerificationCardSet();
			when(verificationCardSetService.getVerificationCardSetsForPreComputation()).thenReturn(ImmutableList.of(verificationCardSet));

			final AtomicReference<ImmutableList<WorkflowTask>> capturedTasks = captureWorkflowTasks();

			preComputeService.preCompute(electionEventId);

			capturedTasks.get().get(0).failureAction().accept(new IllegalStateException("pre-compute failed"));

			verify(verificationCardSetService).updateStatus(verificationCardSet.getVerificationCardSetId(), Status.READY);
		}

		@Test
		@DisplayName("pre-workflow task failure action resets all claimed sets to READY")
		void preWorkflowTaskFailureActionResetsAllToReady() {
			final VerificationCardSetEntity first = newVerificationCardSet();
			final VerificationCardSetEntity second = newVerificationCardSet();
			when(verificationCardSetService.getVerificationCardSetsForPreComputation()).thenReturn(ImmutableList.of(first, second));

			final AtomicReference<PreWorkflowTask<?>> capturedPreWorkflowTask = capturePreWorkflowTask();

			preComputeService.preCompute(electionEventId);

			capturedPreWorkflowTask.get().failureAction().accept(new IllegalStateException("pre-compute failed"));

			verify(verificationCardSetService).updateStatus(first.getVerificationCardSetId(), Status.READY);
			verify(verificationCardSetService).updateStatus(second.getVerificationCardSetId(), Status.READY);
		}

		private AtomicReference<ImmutableList<WorkflowTask>> captureWorkflowTasks() {
			final AtomicReference<ImmutableList<WorkflowTask>> capturedTasks = new AtomicReference<>();
			doAnswer(invocation -> {
				capturedTasks.set(invocation.getArgument(2));
				return null;
			}).when(workflowStepRunner).run(any(WorkflowStep.class), any(PreWorkflowTask.class), any(ImmutableList.class));
			return capturedTasks;
		}

		private AtomicReference<PreWorkflowTask<?>> capturePreWorkflowTask() {
			final AtomicReference<PreWorkflowTask<?>> capturedPreWorkflowTask = new AtomicReference<>();
			doAnswer(invocation -> {
				capturedPreWorkflowTask.set(invocation.getArgument(1));
				return null;
			}).when(workflowStepRunner).run(any(WorkflowStep.class), any(PreWorkflowTask.class), any(ImmutableList.class));
			return capturedPreWorkflowTask;
		}

		private VerificationCardSetEntity newVerificationCardSet() {
			return new VerificationCardSetEntity(uuidGenerator.generate(), null, null, "", "", "", 10, null);
		}
	}
}
