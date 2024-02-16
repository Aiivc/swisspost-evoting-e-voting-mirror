/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.constituteelectoralboard;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.CONSTITUTE_ELECTORAL_BOARD;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.BoardMember;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoard;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoardService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus;

@Service
@ConditionalOnProperty("role.isSetup")
public class ConstituteElectoralBoardService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConstituteElectoralBoardService.class);

	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final BallotBoxService ballotBoxService;
	private final ElectionEventService electionEventService;
	private final ElectoralBoardService electoralBoardService;
	private final ElectoralBoardConfigService electoralBoardConfigService;

	public ConstituteElectoralBoardService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final BallotBoxService ballotBoxService,
			final ElectionEventService electionEventService,
			final ElectoralBoardService electoralBoardService,
			final ElectoralBoardConfigService electoralBoardConfigService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.ballotBoxService = ballotBoxService;
		this.electionEventService = electionEventService;
		this.electoralBoardService = electoralBoardService;
		this.electoralBoardConfigService = electoralBoardConfigService;
	}

	public void constitute(final List<char[]> electoralBoardMembersPasswords) {
		checkNotNull(electoralBoardMembersPasswords);
		checkArgument(electoralBoardMembersPasswords.size() >= 2);
		electoralBoardMembersPasswords.forEach(Preconditions::checkNotNull);
		final List<char[]> passwords = electoralBoardMembersPasswords.stream().map(char[]::clone).toList();

		// Wipe the passwords after usage
		electoralBoardMembersPasswords.forEach(pw -> Arrays.fill(pw, '\u0000'));

		CompletableFuture.runAsync(() -> {
					workflowService.notify(CONSTITUTE_ELECTORAL_BOARD, WorkflowStatus.IN_PROGRESS);

					final String electionEventId = electionEventService.findElectionEventId();
					final ElectoralBoard electoralBoard = electoralBoardService.getElectoralBoard();

					LOGGER.debug("Constituting the Electoral Board...");
					final boolean constituted = electoralBoardConfigService.constitute(electionEventId, electoralBoard.id(), passwords);
					if (!constituted) {
						throw new IllegalStateException();
					}
					LOGGER.info("Electoral Board successfully constituted.");

					LOGGER.debug("Signing Electoral Board...");
					try {
						electoralBoardConfigService.sign(electionEventId, electoralBoard.id());
					} catch (final ResourceNotFoundException e) {
						throw new IllegalStateException(e);
					}
					LOGGER.info("Electoral Board successfully signed.");

					LOGGER.debug("Signing the Ballot Boxes...");
					ballotBoxService.signBallotBoxes(electionEventId);
					LOGGER.debug("Ballot Boxes successfully signed.");

				}, executorService)
				.thenRun(() -> {
					workflowService.notify(CONSTITUTE_ELECTORAL_BOARD, WorkflowStatus.COMPLETE);
					LOGGER.info("The workflow step [{}] has been successfully processed.", CONSTITUTE_ELECTORAL_BOARD.name());
				})
				.exceptionally(throwable -> {
					workflowService.notify(CONSTITUTE_ELECTORAL_BOARD, WorkflowStatus.ERROR);
					LOGGER.error("The workflow step [{}] has failed.", CONSTITUTE_ELECTORAL_BOARD.name());
					throw new IllegalStateException(
							String.format("The workflow step [%s] failed.", CONSTITUTE_ELECTORAL_BOARD.name()), throwable);
				});
	}

	public List<BoardMember> getElectoralBoardMembers() {
		final ElectoralBoard electoralBoard = electoralBoardService.getElectoralBoard();
		return electoralBoard.members();
	}
}
