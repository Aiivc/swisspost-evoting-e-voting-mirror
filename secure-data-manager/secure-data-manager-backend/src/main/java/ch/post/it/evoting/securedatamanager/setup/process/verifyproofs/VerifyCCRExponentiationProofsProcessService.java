/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.VERIFY_CCR_EXPONENTIATION_PROOFS;
import static com.google.common.base.Preconditions.checkState;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService.ControlComponentCodeSharesPayloadsChunk;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedNodeLongReturnCodeSharesChunk;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedNodeLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.VerifyCCRExponentiationProofsService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetEntity;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;
import ch.post.it.evoting.securedatamanager.shared.workflow.TaskProgressService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@Service
@ConditionalOnProperty("role.isSetup")
public class VerifyCCRExponentiationProofsProcessService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyCCRExponentiationProofsProcessService.class);

	private final TaskProgressService taskProgressService;
	private final WorkflowStepRunner workflowStepRunner;
	private final VerificationCardSetService verificationCardSetService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final ControlComponentCodeSharesPayloadService controlComponentCodeSharesPayloadService;
	private final EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService;
	private final VerifyCCRExponentiationProofsService verifyCCRExponentiationProofsService;
	private final CCRExponentiationProofsVerificationResultService verificationResultService;

	public VerifyCCRExponentiationProofsProcessService(
			final TaskProgressService taskProgressService,
			final WorkflowStepRunner workflowStepRunner,
			final VerificationCardSetService verificationCardSetService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final ControlComponentCodeSharesPayloadService controlComponentCodeSharesPayloadService,
			final EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService,
			final VerifyCCRExponentiationProofsService verifyCCRExponentiationProofsService,
			final CCRExponentiationProofsVerificationResultService verificationResultService) {
		this.taskProgressService = taskProgressService;
		this.workflowStepRunner = workflowStepRunner;
		this.verificationCardSetService = verificationCardSetService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.controlComponentCodeSharesPayloadService = controlComponentCodeSharesPayloadService;
		this.encryptedNodeLongReturnCodeSharesService = encryptedNodeLongReturnCodeSharesService;
		this.verifyCCRExponentiationProofsService = verifyCCRExponentiationProofsService;
		this.verificationResultService = verificationResultService;
	}

	/**
	 * Verifies the CCR exponentiation proofs for all verification card sets that have not been verified yet.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 */
	public void verify(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Verifying CCR exponentiation proofs... [electionEventId: {}]", electionEventId);

		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);
		// Retrieve all verification card sets not yet verified.
		final ImmutableList<VerificationCardSetEntity> verificationCardSets = verificationCardSetService.getVerificationCardSets(Status.GENERATED);

		// Each verification card requires 8 exponentiation proofs (4 control component nodes × 2 proof types).
		// Only create tasks for verification card sets that have unverified chunks remaining.
		final ImmutableList<WorkflowTask> workflowTasks = verificationCardSets.stream()
				.map(verificationCardSet -> {
					final String verificationCardSetId = verificationCardSet.getVerificationCardSetId();

					final ImmutableList<Path> chunkPaths = controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(
							electionEventId, verificationCardSetId);

					final int subtaskCount = verificationCardSet.getNumberOfEligibleVoters() * 8;

					return new WorkflowTask(
							() -> performVerificationForCardSet(electionEventId, electionEventContextPayload, verificationCardSetId, chunkPaths),
							() -> LOGGER.info("CCR exponentiation proofs successfully verified. [electionEventId: {}, verificationCardSetId: {}]",
									electionEventId, verificationCardSetId),
							throwable -> LOGGER.error(
									"CCR exponentiation proofs verification failed. [electionEventId: {}, verificationCardSetId: {}]",
									electionEventId, verificationCardSetId, throwable),
							Math.max(subtaskCount, 1)
					);
				})
				.collect(ImmutableList.toImmutableList());

		if (workflowTasks.isEmpty()) {
			LOGGER.info("All verification card sets already verified. [electionEventId: {}]", electionEventId);
		}

		workflowStepRunner.run(VERIFY_CCR_EXPONENTIATION_PROOFS, workflowTasks);
	}

	private void performVerificationForCardSet(final String electionEventId, final ElectionEventContextPayload electionEventContextPayload,
			final String verificationCardSetId, final ImmutableList<Path> chunkPaths) {

		final PrimesMappingTable primesMappingTable = electionEventContextPayloadService.loadPrimesMappingTable(electionEventId,
				verificationCardSetId);

		chunkPaths.stream()
				.parallel()
				.forEach(chunkPath -> {
					final ControlComponentCodeSharesPayloadsChunk chunk = controlComponentCodeSharesPayloadService.load(chunkPath);
					final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk =
							encryptedNodeLongReturnCodeSharesService.convertControlComponentCodeSharesPayloadsChunk(
									electionEventId, verificationCardSetId, chunk);

					final int chunkId = encryptedNodeLongReturnCodeSharesChunk.getChunkId();
					final boolean proofsVerified = verifyCCRExponentiationProofsService.verifyCCRExponentiationProofs(
							electionEventContextPayload, primesMappingTable, verificationCardSetId,
							encryptedNodeLongReturnCodeSharesChunk,
							() -> taskProgressService.incrementProgress(VERIFY_CCR_EXPONENTIATION_PROOFS));

					// Persist the verification result with hash.
					verificationResultService.saveResult(proofsVerified, chunk.payloads(), electionEventId, verificationCardSetId, chunkId);

					checkState(proofsVerified,
							"The CCR exponentiation proofs verification failed. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
							electionEventId, verificationCardSetId, chunkId);

					LOGGER.info(
							"CCR exponentiation proofs successfully verified. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
							electionEventId, verificationCardSetId, chunkId);
				});

		verificationCardSetService.updateStatus(verificationCardSetId, Status.VERIFIED);
	}

}
