/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxLockService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxLockProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToUnlock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxLockProxyImpl.
 */
@Service
public class BallotBoxLockProxyImpl implements BallotBoxLockProxy {

	private static final String IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY = "locked.ignore.strategy";
	private static final Boolean lockedIgnoreStrategy = Boolean.valueOf(PropertiesLoader.getProperty(IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY));
	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;
	/**
	 * The ballot box lock service.
	 */
	@Autowired
	private BallotBoxLockService ballotBoxLockService;
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;
	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;
	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * Lock ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockBallotBoxes(final String electionEventId, final EntitiesToLock entitiesToLock) {

		LogUtil.debug(ActionOnResource.LOCK, "Locking ballot boxes...");

		final List<String> idsNotFound = new ArrayList<String>();
		final List<String> idsNotReady = new ArrayList<String>();

		final int initialNumberOfIdsToLock = entitiesToLock.getIdsToLock().size();

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		if (!areBallotBoxesFromCorrectElectionEvent(electionEventId, lockEntitiesResponse, entitiesToLock, errors)) {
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

		LogUtil.debug("Number of ballot boxes that cannot be found: " + idsNotFound.size());
		LogUtil.debug("Number of ballot boxes that are not ready to be locked because they have not defined locked"
				+ " ballot or locked electoral authority: " + idsNotReady.size());

		lockEntitiesResponse.setResourceType("BallotBox");

		if (errors.isEmpty()) {
			lockEntitiesResponse = ballotBoxLockService.lockBallotBoxes(electionEventId, idsToLock);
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
	 * Lock all ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAllBallotBoxes(final String electionEventId) {

		final List<String> idsToLock = ballotBoxRepository.findBallotBoxIdsForElectionEvent(electionEventId);

		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.setIdsToLock(idsToLock);
		entitiesToLock.setIgnoreDeleted(true);
		entitiesToLock.setIgnoreMissingFields(true);
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		return lockBallotBoxes(electionEventId, entitiesToLock);
	}

	/**
	 * Unlock ballot boxes.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToUnlock the entities to unlock
	 * @return the unlock entities response
	 */
	@Override
	@Transactional
	public UnlockEntitiesResponse unlockBallotBoxes(final String electionEventId, final EntitiesToUnlock entitiesToUnlock) {

		UnlockEntitiesResponse unlockEntitiesResponse = new UnlockEntitiesResponse();

		unlockEntitiesResponse.setResourceType("BallotBox");

		final List<String> idsNotFound = new ArrayList<String>();

		final List<ResponseError> errors = validateUnlock(entitiesToUnlock, electionEventId, idsNotFound);

		LogUtil.debug("Number of IDs not found when trying to unlock: " + idsNotFound.size());

		if (errors.isEmpty()) {
			final List<String> ballotBoxesToUnlock = entitiesToUnlock.getIdsToUnlock();

			unlockEntitiesResponse = ballotBoxLockService.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);
		} else {
			unlockEntitiesResponse.setErrors(errors);
		}

		unlockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());

		return unlockEntitiesResponse;
	}

	/**
	 * Are ballot boxes from correct election event.
	 *
	 * @param electionEventId      the election event id
	 * @param lockEntitiesResponse the lock entities response
	 * @param entitiesToLock       the entities to lock
	 * @param errors               the errors
	 * @return true, if successful
	 */
	private boolean areBallotBoxesFromCorrectElectionEvent(final String electionEventId, final LockEntitiesResponse lockEntitiesResponse,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		if (hasBallotBoxFromDifferentElectionEvent(electionEventId, entitiesToLock.getIdsToLock(), errors)) {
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
	 * Checks for voting card set from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param ballotBoxIds    the voting card set ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasBallotBoxFromDifferentElectionEvent(final String electionEventId, final List<String> ballotBoxIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String ballotBoxId : ballotBoxIds) {
			if (ballotBoxId == null) {
				continue;
			}

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(ballotBoxId);

			if (!ballotBoxData.getErrors().isEmpty()) {
				continue;
			}

			electionEventIdOther = ballotBoxData.getBallotBoxes().get(0).getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError
						.createError("BallotBox", "id", ballotBoxId, "system.invalid.election.event.id.for.ballotBox", "Invalid election event ID"));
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

		LogUtil.debug("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted() + "\nIgnore not bound to parents flag is " + entitiesToLock
				.isIgnoreNotBoundToLockedEntities());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToLock)) {
				LogUtil.error("Field contains illegal character.");
				errors.add(ResponseError.createError("BallotBox", "id", "ballotBox.id.contains.illegal.character"));
				return;
			}

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(idToLock);

			if (ballotBoxData.getErrors().isEmpty()) {
				if (!lockedIgnoreStrategy) {
					validateBallotBoxParentBindings(ballotBoxData, entitiesToLock, idsNotReady, idToLock, errors);
				}
			} else {
				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid ballot box to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("BallotBox", "id", idToLock, "ballotBox.cannot.lock.invalid.id",
							"The id is invalid or the corresponding ballot box" + " has been deleted."));
				}
			}
		}
	}

	/**
	 * Validate ballot box parent bindings.
	 *
	 * @param ballotBoxData  the ballot box data
	 * @param entitiesToLock the entities to lock
	 * @param idsNotReady    the ids not ready
	 * @param idToLock       the id to lock
	 * @param errors         the errors
	 */
	private void validateBallotBoxParentBindings(final BallotBoxData ballotBoxData, final EntitiesToLock entitiesToLock,
			final List<String> idsNotReady, final String idToLock, final List<ResponseError> errors) {

		final BallotBox ballotBox = ballotBoxData.getBallotBoxes().get(0);

		final Ballot ballot = ballotBox.getBallot();
		final ElectoralAuthority electoralAuthority = ballotBox.getElectoralAuthority();

		if (ballot == null || electoralAuthority == null || !ballot.getStatus().equals(Status.LOCKED) || !electoralAuthority.getStatus()
				.equals(Status.LOCKED)) {

			idsNotReady.add(idToLock);

			if (entitiesToLock.isIgnoreNotBoundToLockedEntities()) {
				return;
			}
		}

		validateThatBallotBoxIsBoundToLockedBallot(idToLock, ballot, errors);
		validateThatBallotBoxIsBoundToLockedElectoralAuthority(idToLock, electoralAuthority, errors);
	}

	/**
	 * Validate unlock.
	 *
	 * @param entitiesToUnlock the entities to unlock
	 * @param electionEventId  the election event id
	 * @param idsNotFound      the ids not found
	 * @return the list
	 */
	private List<ResponseError> validateUnlock(final EntitiesToUnlock entitiesToUnlock, final String electionEventId,
			final List<String> idsNotFound) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			return errors;
		}

		LogUtil.debug("Ignore deleted flag is " + entitiesToUnlock.isIgnoreDeleted());

		for (final String idToUnlock : entitiesToUnlock.getIdsToUnlock()) {
			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(idToUnlock);

			if (!ballotBoxData.getErrors().isEmpty()) {
				idsNotFound.add(idToUnlock);

				if (!entitiesToUnlock.isIgnoreDeleted()) {
					LogUtil.error("Invalid ballot box to unlock with ID: " + idToUnlock);
					errors.add(ResponseError.createError("BallotBox", "id", idToUnlock, "ballotBox.cannot.unlock.invalid.id",
							"The id is invalid or the corresponding ballot box has been deleted."));
				}
			}
		}

		return errors;
	}

	/**
	 * Validate that ballot box is bound to locked ballot.
	 *
	 * @param ballotBoxId the ballot box id
	 * @param ballot      the ballot
	 * @param errors      the errors
	 */
	private void validateThatBallotBoxIsBoundToLockedBallot(final String ballotBoxId, final Ballot ballot, final List<ResponseError> errors) {

		if (ballot == null || !ballot.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("You cannot lock a ballot box without binding it to a locked ballot.");
			errors.add(ResponseError.createError("BallotBox", "ballot", "cannot.lock.ballotBox.without.locked.bound.ballot",
					"You must bind ballot box of id " + ballotBoxId + " to a locked ballot."));
		}
	}

	/**
	 * Validate that ballot box is bound to locked electoral authority.
	 *
	 * @param ballotBoxId        the ballot box id
	 * @param electoralAuthority the electoral authority
	 * @param errors             the errors
	 */
	private void validateThatBallotBoxIsBoundToLockedElectoralAuthority(final String ballotBoxId, final ElectoralAuthority electoralAuthority,
			final List<ResponseError> errors) {

		if (electoralAuthority == null || !electoralAuthority.getStatus().equals(Status.LOCKED)) {
			LogUtil.error("You cannot lock a ballot box without binding it to a locked electoral authority.");
			errors.add(ResponseError.createError("BallotBox", "electoralAuthority", "cannot.lock.ballotBox.without.locked.bound.electoralAuthority",
					"You must bind ballot box of id " + ballotBoxId + " to a locked electoral authority."));
		}
	}
}
