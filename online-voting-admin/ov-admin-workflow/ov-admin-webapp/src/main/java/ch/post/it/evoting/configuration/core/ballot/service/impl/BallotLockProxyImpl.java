/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotLockService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.configuration.core.ballot.service.BallotLockProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotLockProxyImpl.
 */
@Service
public class BallotLockProxyImpl implements BallotLockProxy {

	/**
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;

	/**
	 * The ballot lock service.
	 */
	@Autowired
	private BallotLockService ballotLockService;

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * Lock ballots.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockBallots(final String electionEventId, final EntitiesToLock entitiesToLock) {

		LogUtil.debug(ActionOnResource.LOCK, "Locking ballots ...");

		final List<String> idsNotFound = new ArrayList<String>();
		final List<String> idsNotReady = new ArrayList<String>();

		final int initialNumberOfIdsToLock = entitiesToLock.getIdsToLock().size();

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		if (!areBallotsFromCorrectElectionEvent(electionEventId, lockEntitiesResponse, entitiesToLock, errors)) {
			return lockEntitiesResponse;
		}

		validateLock(entitiesToLock, idsNotFound, idsNotReady, errors);

		final List<String> idsToLock = entitiesToLock.getIdsToLock();

		for (final String idNotFound : idsNotFound) {
			idsToLock.remove(idNotFound);
		}

		for (final String idNotReady : idsNotReady) {
			idsToLock.remove(idNotReady);
		}

		LogUtil.debug("Number of ballots that cannot be found: " + idsNotFound.size());

		LogUtil.debug("Number of ballots that are related to unlocked contests: " + idsNotReady.size());

		lockEntitiesResponse.setResourceType("Ballot");

		if (errors.isEmpty()) {
			lockEntitiesResponse = ballotLockService.lockBallots(electionEventId, idsToLock);
		} else {
			lockEntitiesResponse.setErrors(errors);
			lockEntitiesResponse.setResourceType(null);
		}
		lockEntitiesResponse.setTotalEntities(initialNumberOfIdsToLock);

		lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());
		lockEntitiesResponse.setNumberOfEntitiesNotReady(idsNotReady.size());
		lockEntitiesResponse.setIdsNotReady(idsNotReady);

		return lockEntitiesResponse;
	}

	/**
	 * Lock all ballots.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAllBallots(final String electionEventId) {

		final List<String> idsToLock = ballotRepository.findBallotIdsForElectionEvent(electionEventId);

		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.setIdsToLock(idsToLock);
		entitiesToLock.setIgnoreDeleted(true);
		entitiesToLock.setIgnoreMissingFields(true);
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		return lockBallots(electionEventId, entitiesToLock);
	}

	/**
	 * Are ballots from correct election event.
	 *
	 * @param electionEventId      the election event id
	 * @param lockEntitiesResponse the lock entities response
	 * @param entitiesToLock       the entities to lock
	 * @param errors               the errors
	 * @return true, if successful
	 */
	private boolean areBallotsFromCorrectElectionEvent(final String electionEventId, final LockEntitiesResponse lockEntitiesResponse,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		if (hasBallotFromDifferentElectionEvent(electionEventId, entitiesToLock.getIdsToLock(), errors)) {
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		return true;
	}

	/**
	 * Election event exists.
	 *
	 * @param electionEventId the election event id
	 * @return the response error
	 */
	private ResponseError electionEventExists(final String electionEventId) {

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			LogUtil.error("Invalid election event" + electionEventId);
			return electionEventData.getErrors().get(0);
		}

		return null;
	}

	/**
	 * Checks for ballot from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param ballotIds       the ballot ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasBallotFromDifferentElectionEvent(final String electionEventId, final List<String> ballotIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotId : ballotIds) {
			if (ballotId == null) {
				continue;
			}

			final BallotData ballotData = ballotService.getBallotById(ballotId);

			if (!ballotData.getErrors().isEmpty()) {
				continue;
			}

			electionEventIdOther = ballotData.getBallots().get(0).getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError
						.createError("Ballot", "id", ballotId, "system.invalid.election.event.id.for.ballot", "Invalid election event ID"));
				has = true;
			}
		}

		return has;
	}

	/**
	 * Validate lock.
	 *
	 * @param entitiesToLock the entities to lock
	 * @param idsNotFound    the ids not found
	 * @param idsNotReady    the ids not ready
	 * @param errors         the errors
	 */
	private void validateLock(final EntitiesToLock entitiesToLock, final List<String> idsNotFound, final List<String> idsNotReady,
			final List<ResponseError> errors) {

		LogUtil.debug("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToLock)) {
				LogUtil.error("Field contains illegal character.");
				errors.add(ResponseError.createError("Ballot", "id", "ballot.id.contains.illegal.character"));
				continue;
			}

			final BallotData ballotData = ballotService.getBallotById(idToLock);

			if (ballotData.getErrors().isEmpty()) {

				validateThatBallotIsBoundToLockedContests(entitiesToLock, idToLock, idsNotReady, errors);

			} else {
				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid ballot to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("Ballot", "id", idToLock, "ballot.cannot.lock.invalid.id",
							"The id is invalid or the corresponding ballot has been deleted."));
				}
			}
		}
	}

	/**
	 * Validate that ballot is bound to locked contests.
	 *
	 * @param entitiesToLock the entities to lock
	 * @param idToLock       the id to lock
	 * @param idsNotReady    the ids not ready
	 * @param errors         the errors
	 */
	private void validateThatBallotIsBoundToLockedContests(final EntitiesToLock entitiesToLock, final String idToLock, final List<String> idsNotReady,
			final List<ResponseError> errors) {

		final List<Contest> boundContests = contestRepository.findBoundToSpecificBallotContests(idToLock);

		if (boundContests == null || boundContests.isEmpty()) {
			idsNotReady.add(idToLock);

			if (!entitiesToLock.isIgnoreNotBoundToLockedEntities()) {
				LogUtil.error("Ballot with ID: " + idToLock + " cannot be locked cause it is not bound to any locked contest.");
				errors.add(ResponseError.createError("Ballot", "id", idToLock, "ballot.cannot.lock.not.bound.to.any.locked.contest",
						"The ballot cannot be locked cause it is not bound to any locked contest."));
			}

			return;
		}

		for (final Contest boundContest : boundContests) {

			if (!boundContest.getStatus().equals(Status.LOCKED)) {
				idsNotReady.add(idToLock);

				if (!entitiesToLock.isIgnoreNotBoundToLockedEntities()) {
					LogUtil.error("Ballot with ID: " + idToLock + " cannot be locked cause it is bound to unlocked contest.");
					errors.add(ResponseError.createError("Ballot", "id", idToLock, "ballot.cannot.lock.bound.to.unlocked.contest",
							"The ballot cannot be locked cause it is bound to unlocked contest."));
				}

				return;
			}
		}

	}

}
