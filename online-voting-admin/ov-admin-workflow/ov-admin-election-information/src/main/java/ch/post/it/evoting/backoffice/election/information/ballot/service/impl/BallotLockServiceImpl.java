/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotLockService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;

/**
 * The Class BallotLockServiceImpl.
 */
@Service
public class BallotLockServiceImpl implements BallotLockService {

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * Lock ballots.
	 *
	 * @param electionEventId the election event id
	 * @param ballotsToLock   the ballots to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockBallots(final String electionEventId, final List<String> ballotsToLock) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		if (hasBallotFromDifferentElectionEvent(electionEventId, ballotsToLock, errors)) {
			lockedEntitiesResponse.setErrors(errors);
			return lockedEntitiesResponse;
		}

		lockedEntitiesResponse.setResourceType("Ballot");

		final List<Ballot> ballots = ballotRepository.findAllById(ballotsToLock);

		int numberOfEntitiesLocked = 0;
		for (final Ballot ballot : ballots) {
			if (ballot.getStatus() != null && ballot.getStatus().equals(Status.LOCKED)) {
				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + ballot.getId() + " Ballot was already locked.");

			} else {

				ballot.setStatus(Status.LOCKED);
				ballotRepository.save(ballot);
				numberOfEntitiesLocked++;

				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + ballot.getId() + " Ballot locked.");
			}

		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}

	/**
	 * Checks for electoral authority from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param ballotIds       the electoral authority ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasBallotFromDifferentElectionEvent(final String electionEventId, final List<String> ballotIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotId : ballotIds) {
			if (ballotId != null) {

				final Optional<Ballot> ballot = ballotRepository.findById(ballotId);

				if (ballot.isPresent()) {

					electionEventIdOther = ballot.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError
								.createError("Ballot", "id", ballotId, "system.invalid.election.event.id.for.ballot", "Invalid election event ID"));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}

}
