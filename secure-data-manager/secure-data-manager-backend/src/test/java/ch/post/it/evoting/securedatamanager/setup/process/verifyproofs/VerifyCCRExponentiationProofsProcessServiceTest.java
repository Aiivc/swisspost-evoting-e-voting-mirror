/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.VERIFY_CCR_EXPONENTIATION_PROOFS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedNodeLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.VerifyCCRExponentiationProofsService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetEntity;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;
import ch.post.it.evoting.securedatamanager.shared.workflow.TaskProgressService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@DisplayName("VerifyCCRExponentiationProofsProcessService")
@ExtendWith(MockitoExtension.class)
class VerifyCCRExponentiationProofsProcessServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Mock
	private TaskProgressService taskProgressService;
	@Mock
	private WorkflowStepRunner workflowStepRunner;
	@Mock
	private VerificationCardSetService verificationCardSetService;
	@Mock
	private ElectionEventContextPayloadService electionEventContextPayloadService;
	@Mock
	private ControlComponentCodeSharesPayloadService controlComponentCodeSharesPayloadService;
	@Mock
	private EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService;
	@Mock
	private VerifyCCRExponentiationProofsService verifyCCRExponentiationProofsService;
	@Mock
	private CCRExponentiationProofsVerificationResultService verificationResultService;

	@Captor
	private ArgumentCaptor<ImmutableList<WorkflowTask>> workflowTasksCaptor;

	private VerifyCCRExponentiationProofsProcessService service;

	private String electionEventId;

	@BeforeEach
	void setUp() {
		electionEventId = uuidGenerator.generate();
		service = new VerifyCCRExponentiationProofsProcessService(
				taskProgressService, workflowStepRunner, verificationCardSetService,
				electionEventContextPayloadService, controlComponentCodeSharesPayloadService,
				encryptedNodeLongReturnCodeSharesService, verifyCCRExponentiationProofsService,
				verificationResultService);
	}

	private VerificationCardSetEntity createVerificationCardSetEntity(final String verificationCardSetId, final int numberOfEligibleVoters) {
		return new VerificationCardSetEntity(verificationCardSetId, null, null, null, null, null, numberOfEligibleVoters, null);
	}

	@Nested
	@DisplayName("verify")
	class Verify {

		@Test
		@DisplayName("creates one task per GENERATED verification card set")
		void createsOneTaskPerGeneratedVerificationCardSet() {
			final String vcsId1 = uuidGenerator.generate();
			final String vcsId2 = uuidGenerator.generate();
			final VerificationCardSetEntity vcs1 = createVerificationCardSetEntity(vcsId1, 100);
			final VerificationCardSetEntity vcs2 = createVerificationCardSetEntity(vcsId2, 200);

			when(electionEventContextPayloadService.load(electionEventId)).thenReturn(mock(ElectionEventContextPayload.class));
			when(verificationCardSetService.getVerificationCardSets(Status.GENERATED)).thenReturn(ImmutableList.of(vcs1, vcs2));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, vcsId1))
					.thenReturn(ImmutableList.of(Path.of("vcs1-chunk-0")));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, vcsId2))
					.thenReturn(ImmutableList.of(Path.of("vcs2-chunk-0"), Path.of("vcs2-chunk-1")));

			service.verify(electionEventId);

			verify(workflowStepRunner).run(eq(VERIFY_CCR_EXPONENTIATION_PROOFS), workflowTasksCaptor.capture());
			assertEquals(2, workflowTasksCaptor.getValue().size());
		}

		@Test
		@DisplayName("sets subtask count to number of eligible voters times 8")
		void setsSubtaskCountBasedOnEligibleVoters() {
			final String vcsId = uuidGenerator.generate();
			final VerificationCardSetEntity vcs = createVerificationCardSetEntity(vcsId, 100);

			when(electionEventContextPayloadService.load(electionEventId)).thenReturn(mock(ElectionEventContextPayload.class));
			when(verificationCardSetService.getVerificationCardSets(Status.GENERATED)).thenReturn(ImmutableList.of(vcs));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, vcsId))
					.thenReturn(ImmutableList.of(Path.of("chunk-0")));

			service.verify(electionEventId);

			verify(workflowStepRunner).run(eq(VERIFY_CCR_EXPONENTIATION_PROOFS), workflowTasksCaptor.capture());
			assertEquals(800, workflowTasksCaptor.getValue().get(0).subtaskCount());
		}

		@Test
		@DisplayName("guarantees minimum subtask count of 1")
		void guaranteesMinimumSubtaskCount() {
			final String vcsId = uuidGenerator.generate();
			final VerificationCardSetEntity vcs = createVerificationCardSetEntity(vcsId, 0);

			when(electionEventContextPayloadService.load(electionEventId)).thenReturn(mock(ElectionEventContextPayload.class));
			when(verificationCardSetService.getVerificationCardSets(Status.GENERATED)).thenReturn(ImmutableList.of(vcs));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, vcsId))
					.thenReturn(ImmutableList.of(Path.of("chunk-0")));

			service.verify(electionEventId);

			verify(workflowStepRunner).run(eq(VERIFY_CCR_EXPONENTIATION_PROOFS), workflowTasksCaptor.capture());
			assertEquals(1, workflowTasksCaptor.getValue().get(0).subtaskCount());
		}

		@Test
		@DisplayName("passes empty task list when no GENERATED verification card sets exist")
		void passesEmptyTaskListWhenNoGeneratedVerificationCardSets() {
			when(electionEventContextPayloadService.load(electionEventId)).thenReturn(mock(ElectionEventContextPayload.class));
			when(verificationCardSetService.getVerificationCardSets(Status.GENERATED)).thenReturn(ImmutableList.of());

			service.verify(electionEventId);

			verify(workflowStepRunner).run(eq(VERIFY_CCR_EXPONENTIATION_PROOFS), workflowTasksCaptor.capture());
			assertEquals(0, workflowTasksCaptor.getValue().size());
		}

		@Test
		@DisplayName("throws for invalid election event id")
		void throwsForInvalidElectionEventId() {
			assertThrows(Exception.class, () -> service.verify("invalid"));
			verifyNoInteractions(workflowStepRunner);
		}
	}

}
