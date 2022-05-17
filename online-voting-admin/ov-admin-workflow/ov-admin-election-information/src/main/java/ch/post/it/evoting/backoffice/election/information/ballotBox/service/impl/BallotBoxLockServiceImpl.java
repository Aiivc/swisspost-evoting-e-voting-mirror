/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxLockService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;

/**
 * The Class BallotBoxLockServiceImpl.
 */
@Service
public class BallotBoxLockServiceImpl implements BallotBoxLockService {

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * Lock ballot boxes.
	 *
	 * @param electionEventId   the election event id
	 * @param ballotBoxesToLock the ballot boxes to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockBallotBoxes(final String electionEventId, final List<String> ballotBoxesToLock) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		if (hasBallotBoxFromDifferentElectionEvent(electionEventId, ballotBoxesToLock, errors)) {
			lockedEntitiesResponse.setErrors(errors);
			return lockedEntitiesResponse;
		}

		lockedEntitiesResponse.setResourceType("BallotBox");

		final List<BallotBox> ballotBoxes = ballotBoxRepository.findAllById(ballotBoxesToLock);

		int numberOfEntitiesLocked = 0;
		for (final BallotBox ballotBox : ballotBoxes) {
			if (ballotBox.getStatus() != null && ballotBox.getStatus().equals(Status.LOCKED)) {
				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + ballotBox.getId() + " Ballot box was already locked.");

			} else {
				ballotBox.setStatus(Status.LOCKED);
				ballotBoxRepository.save(ballotBox);
				numberOfEntitiesLocked++;

				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + ballotBox.getId() + " Ballot box locked.");
			}

		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}

	/**
	 * Unlock ballot boxes.
	 *
	 * @param electionEventId     the election event id
	 * @param ballotBoxesToUnlock the ballot boxes to unlock
	 * @return the unlock entities response
	 */
	@Override
	@Transactional
	public UnlockEntitiesResponse unlockBallotBoxes(final String electionEventId, final List<String> ballotBoxesToUnlock) {

		final UnlockEntitiesResponse unlockedEntitiesResponse = new UnlockEntitiesResponse();

		unlockedEntitiesResponse.setResourceType("BallotBox");

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		if (hasBallotBoxFromDifferentElectionEvent(electionEventId, ballotBoxesToUnlock, errors)) {
			unlockedEntitiesResponse.setErrors(errors);
			return unlockedEntitiesResponse;
		}

		final List<BallotBox> ballotBoxes = ballotBoxRepository.findAllById(ballotBoxesToUnlock);

		for (final BallotBox ballotBox : ballotBoxes) {
			ballotBox.setStatus(Status.NEW);
			ballotBoxRepository.save(ballotBox);
		}

		return unlockedEntitiesResponse;
	}

	/**
	 * Checks for ballot box from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param ballotBoxIds    the ballot box ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasBallotBoxFromDifferentElectionEvent(final String electionEventId, final List<String> ballotBoxIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotBoxId : ballotBoxIds) {
			if (ballotBoxId != null) {

				final Optional<BallotBox> ballotBox = ballotBoxRepository.findById(ballotBoxId);

				if (ballotBox.isPresent()) {

					electionEventIdOther = ballotBox.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError.createError("BallotBox", "id", ballotBoxId, "system.invalid.election.event.id.for.ballotBox",
								"Invalid election event ID"));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}
}
