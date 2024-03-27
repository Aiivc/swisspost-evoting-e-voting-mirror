/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.constituteelectoralboard;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.CONSTITUTE_ELECTORAL_BOARD;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.BoardMember;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoard;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoardService;
import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;

@Service
@ConditionalOnProperty("role.isSetup")
public class ConstituteElectoralBoardService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConstituteElectoralBoardService.class);

	private final BallotBoxService ballotBoxService;
	private final ElectionEventService electionEventService;
	private final ElectoralBoardService electoralBoardService;
	private final ElectoralBoardConfigService electoralBoardConfigService;
	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;

	public ConstituteElectoralBoardService(
			final BallotBoxService ballotBoxService,
			final ElectionEventService electionEventService,
			final ElectoralBoardService electoralBoardService,
			final ElectoralBoardConfigService electoralBoardConfigService,
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner) {
		this.ballotBoxService = ballotBoxService;
		this.electionEventService = electionEventService;
		this.electoralBoardService = electoralBoardService;
		this.electoralBoardConfigService = electoralBoardConfigService;
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
	}

	public void constitute(final List<char[]> electoralBoardMembersPasswords) {
		checkNotNull(electoralBoardMembersPasswords);
		checkArgument(electoralBoardMembersPasswords.size() >= 2);
		electoralBoardMembersPasswords.forEach(Preconditions::checkNotNull);
		final List<char[]> passwords = electoralBoardMembersPasswords.stream().map(char[]::clone).toList();

		// Wipe the passwords after usage
		electoralBoardMembersPasswords.forEach(pw -> Arrays.fill(pw, '\u0000'));

		workflowCompletableFutureRunner.run(CONSTITUTE_ELECTORAL_BOARD, () -> {
			final String electionEventId = electionEventService.findElectionEventId();
			final ElectoralBoard electoralBoard = electoralBoardService.getElectoralBoard();

			LOGGER.debug("Constituting the Electoral Board...");
			final boolean constituted = electoralBoardConfigService.constitute(electionEventId, electoralBoard.id(), passwords);
			if (!constituted) {
				throw new IllegalStateException(
						"Failed to constitute the Electoral Board. [electionEventId: %s, electoralBoardId: %s]".formatted(electionEventId,
								electoralBoard.id()));
			}
			LOGGER.info("Electoral Board successfully constituted.");

			LOGGER.debug("Signing Electoral Board...");
			try {
				electoralBoardConfigService.sign(electionEventId, electoralBoard.id());
			} catch (final ResourceNotFoundException e) {
				final String errorMessage = String.format("Failed to sign the Electoral Board. [electionEventId: %s, electoralBoardId: %s]",
						electionEventId,
						electoralBoard.id());
				throw new IllegalStateException(errorMessage, e);
			}
			LOGGER.info("Electoral Board successfully signed.");

			LOGGER.debug("Signing the Ballot Boxes...");
			ballotBoxService.signBallotBoxes(electionEventId);
			LOGGER.debug("Ballot Boxes successfully signed.");
		});
	}

	public List<BoardMember> getElectoralBoardMembers() {
		final ElectoralBoard electoralBoard = electoralBoardService.getElectoralBoard();
		return electoralBoard.members();
	}
}
