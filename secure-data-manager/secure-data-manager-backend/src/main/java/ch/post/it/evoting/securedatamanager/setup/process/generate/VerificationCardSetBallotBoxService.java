/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generate;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

@Service
@ConditionalOnProperty("role.isSetup")
public class VerificationCardSetBallotBoxService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerificationCardSetBallotBoxService.class);

	private final BallotBoxService ballotBoxService;
	private final VerificationCardSetRepository verificationCardSetRepository;

	public VerificationCardSetBallotBoxService(
			final BallotBoxService ballotBoxService,
			final VerificationCardSetRepository verificationCardSetRepository) {
		this.ballotBoxService = ballotBoxService;
		this.verificationCardSetRepository = verificationCardSetRepository;
	}

	/**
	 * Updates the needed ballot box.
	 *
	 * @param electionEventId       The id of the election event.
	 * @param verificationCardSetId The id of the verification card set for which the data is updated.
	 */
	public void updateBallotBox(final String electionEventId, final String verificationCardSetId) {

		LOGGER.debug("Updating the ballot box. [electionEventId: {}, verificationCardSetId: {}]", electionEventId, verificationCardSetId);

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		// Get ballot box from verification card set repository.
		final String ballotBoxId = verificationCardSetRepository.getBallotBoxId(verificationCardSetId);
		checkState(ballotBoxId != null && !ballotBoxId.isEmpty(),
				"The related ballot box id is not valid. [electionEventId: %s, verificationCardSetId: %s]", electionEventId, verificationCardSetId);

		// Set ballot status to ready.
		if (ballotBoxService.hasStatus(ballotBoxId, BallotBoxStatus.LOCKED)) {
			ballotBoxService.updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.READY);
		}

		LOGGER.info("Ballot box updated successfully. [electionEventId: {}, verificationCardSetId: {}]", electionEventId, verificationCardSetId);
	}
}
