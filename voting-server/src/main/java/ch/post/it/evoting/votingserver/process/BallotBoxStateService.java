/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
public class BallotBoxStateService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotBoxStateService.class);

	private final BallotBoxStateRepository ballotBoxStateRepository;

	public BallotBoxStateService(final BallotBoxStateRepository ballotBoxStateRepository) {
		this.ballotBoxStateRepository = ballotBoxStateRepository;
	}

	public void saveBallotBoxStates(final ImmutableList<BallotBoxStateEntity> ballotBoxStateEntities) {
		checkNotNull(ballotBoxStateEntities);
		checkArgument(!ballotBoxStateEntities.isEmpty(), "The ballot box states must not be empty.");

		ballotBoxStateRepository.saveAll(ballotBoxStateEntities);
	}

	public BallotBoxStatus getStatus(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		return getBallotBoxStateEntity(ballotBoxId).getStatus();
	}

	/**
	 * Updates the persisted mixing status of the given ballot box, enforcing the allowed status lifecycle transitions.
	 * <p>
	 * The target status must be one of the mixing lifecycle statuses ({@link BallotBoxStatus#MIXING}, {@link BallotBoxStatus#MIXED} or
	 * {@link BallotBoxStatus#MIXING_ERROR}). The allowed transitions are the following:
	 * <ul>
	 *     <li>{@link BallotBoxStatus#MIXING} is only (re)started from {@link BallotBoxStatus#MIXING_NOT_STARTED} or
	 *     {@link BallotBoxStatus#MIXING_ERROR}. Requesting it from any other status leaves the status unchanged so that a duplicate request
	 *     (for example a client retry) is idempotent.</li>
	 *     <li>{@link BallotBoxStatus#MIXED} and {@link BallotBoxStatus#MIXING_ERROR} can only be reached from {@link BallotBoxStatus#MIXING}.</li>
	 * </ul>
	 *
	 * @param ballotBoxId the ballot box id whose status must be updated. Must be non-null and a valid UUID.
	 * @param status      the target status. Must be non-null and one of {@link BallotBoxStatus#MIXING}, {@link BallotBoxStatus#MIXED} or
	 *                    {@link BallotBoxStatus#MIXING_ERROR}.
	 * @throws NullPointerException      if {@code status} is null.
	 * @throws FailedValidationException if {@code ballotBoxId} is not a valid UUID.
	 * @throws IllegalArgumentException  if {@code status} is not one of {@link BallotBoxStatus#MIXING}, {@link BallotBoxStatus#MIXED} or
	 *                                   {@link BallotBoxStatus#MIXING_ERROR}.
	 * @throws IllegalStateException     if
	 *                                   <ul>
	 *                                       <li>no ballot box state exists for the given ballot box id.</li>
	 *                                       <li>the target status is {@link BallotBoxStatus#MIXED} or {@link BallotBoxStatus#MIXING_ERROR}
	 *                                       while the current status is not {@link BallotBoxStatus#MIXING}.</li>
	 *                                   </ul>
	 */
	public void updateStatus(final String ballotBoxId, final BallotBoxStatus status) {
		validateUUID(ballotBoxId);
		checkNotNull(status);
		checkArgument(BallotBoxStatus.MIXING.equals(status) || BallotBoxStatus.MIXED.equals(status) || BallotBoxStatus.MIXING_ERROR.equals(status),
				"The ballot box status can only be updated to MIXING, MIXED or MIXING_ERROR. [status: %s]", status);

		final BallotBoxStateEntity ballotBoxStateEntity = getBallotBoxStateEntity(ballotBoxId);
		final BallotBoxStatus currentStatus = ballotBoxStateEntity.getStatus();

		if (BallotBoxStatus.MIXING.equals(status) &&
				!(BallotBoxStatus.MIXING_NOT_STARTED.equals(currentStatus) || BallotBoxStatus.MIXING_ERROR.equals(currentStatus))) {
			// Only (re)start mixing from a not started or errored ballot box status. Any other status is left unchanged so that a duplicate request
			// (for example a client retry) is idempotent. The control components' exactly-once processing remains the authority preventing an already
			// mixed ballot box from being mixed again.
			LOGGER.warn(
					"Mixing requested for a ballot box that is not in a startable status. The request is treated as idempotent. [ballotBoxId: {}, status: {}]",
					ballotBoxId, currentStatus);
			return;
		}

		if (BallotBoxStatus.MIXING_ERROR.equals(status) || BallotBoxStatus.MIXED.equals(status)) {
			checkState(BallotBoxStatus.MIXING.equals(currentStatus),
					"The ballot box status cannot be updated to the desired status. [ballotBoxId: %s, status: %s, currentStatus: %s]", ballotBoxId,
					status, currentStatus);
		}

		ballotBoxStateEntity.updateStatus(status);
		ballotBoxStateRepository.save(ballotBoxStateEntity);

		LOGGER.info("Ballot box status updated. [ballotBoxId: {}, status: {}]", ballotBoxId, status);
	}

	private BallotBoxStateEntity getBallotBoxStateEntity(final String ballotBoxId) {
		return ballotBoxStateRepository.findById(ballotBoxId)
				.orElseThrow(() -> new IllegalStateException(String.format("Ballot box state not found. [ballotBoxId: %s]", ballotBoxId)));
	}
}
