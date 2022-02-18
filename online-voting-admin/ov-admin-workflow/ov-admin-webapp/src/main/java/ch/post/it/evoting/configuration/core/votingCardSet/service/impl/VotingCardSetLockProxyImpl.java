/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetLockService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetLockProxy;

/**
 * The Class VotingCardSetLockProxyImpl.
 */
@Service
public class VotingCardSetLockProxyImpl implements VotingCardSetLockProxy {

	private static final String VCS_RESOURCE_TYPE = "VotingCardSet";

	/**
	 * The voting card set service.
	 */
	@Autowired
	private VotingCardSetService votingCardSetService;

	/**
	 * The voting card set lock service.
	 */
	@Autowired
	private VotingCardSetLockService votingCardSetLockService;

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

	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * Lock voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockVotingCardSets(final String electionEventId, final EntitiesToLock entitiesToLock) {

		LogUtil.info(ActionOnResource.LOCK, "Locking voting card sets ...");

		final List<String> idsNotFound = new ArrayList<>();
		final List<String> idsNotReady = new ArrayList<>();

		final int initialNumberOfIdsToLock = entitiesToLock.getIdsToLock().size();

		final List<ResponseError> errors = new ArrayList<>();
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		if (!areVotingCardSetsFromCorrectElectionEvent(electionEventId, lockEntitiesResponse, entitiesToLock, errors)) {
			return lockEntitiesResponse;
		}

		validateLock(entitiesToLock, idsNotFound, idsNotReady, errors);
		if (!errors.isEmpty()) {
			lockEntitiesResponse.setErrors(errors);
			lockEntitiesResponse.setResourceType(VCS_RESOURCE_TYPE);
			lockEntitiesResponse.setTotalEntities(initialNumberOfIdsToLock);
			lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());
			lockEntitiesResponse.setNumberOfEntitiesNotReady(idsNotReady.size());
			lockEntitiesResponse.setIdsNotReady(idsNotReady);
			return lockEntitiesResponse;
		}

		final List<String> idsToLock = entitiesToLock.getIdsToLock();

		for (final String idNotFound : idsNotFound) {
			idsToLock.remove(idNotFound);
		}

		for (final String idNotReady : idsNotReady) {
			idsToLock.remove(idNotReady);
		}

		LogUtil.debug("Number of voting card sets that cannot be found: " + idsNotFound.size());
		LogUtil.debug(
				"Number of voting card sets that are not ready to be locked because they have not defined locked ballot box: " + idsNotReady.size());

		if (idsToLock.isEmpty()) {
			final ResponseError responseError = new ResponseError();
			responseError.setMessage("None of the voting card set ids provided were found");
			errors.add(responseError);
			lockEntitiesResponse.setErrors(errors);
		} else {
			lockEntitiesResponse = votingCardSetLockService.lockVotingCardSets(electionEventId, idsToLock);
		}

		lockEntitiesResponse.setResourceType(VCS_RESOURCE_TYPE);
		lockEntitiesResponse.setTotalEntities(initialNumberOfIdsToLock);
		lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());
		lockEntitiesResponse.setNumberOfEntitiesNotReady(idsNotReady.size());
		lockEntitiesResponse.setIdsNotReady(idsNotReady);

		return lockEntitiesResponse;
	}

	/**
	 * Lock all voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAllVotingCardSets(final String electionEventId) {

		final List<String> idsToLock = votingCardSetRepository.findVotingCardSetIdsForElectionEvent(electionEventId);

		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.setIdsToLock(idsToLock);
		entitiesToLock.setIgnoreDeleted(true);
		entitiesToLock.setIgnoreMissingFields(true);
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		return lockVotingCardSets(electionEventId, entitiesToLock);
	}

	/**
	 * Are voting card sets from correct election event.
	 *
	 * @param electionEventId      the election event id
	 * @param lockEntitiesResponse the lock entities response
	 * @param entitiesToLock       the entities to lock
	 * @param errors               the errors
	 * @return true, if successful
	 */
	private boolean areVotingCardSetsFromCorrectElectionEvent(final String electionEventId, final LockEntitiesResponse lockEntitiesResponse,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		if (hasVotingCardSetFromDifferentElectionEvent(electionEventId, entitiesToLock.getIdsToLock(), errors)) {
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
	 * @param electionEventId  the election event id
	 * @param votingCardSetIds the voting card set ids
	 * @param errors           the errors
	 * @return true, if successful
	 */
	private boolean hasVotingCardSetFromDifferentElectionEvent(final String electionEventId, final List<String> votingCardSetIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String votingCardSetId : votingCardSetIds) {
			if (votingCardSetId == null) {
				continue;
			}

			final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(votingCardSetId);

			if (!votingCardSetData.getErrors().isEmpty()) {
				continue;
			}

			electionEventIdOther = votingCardSetData.getVotingCardSets().get(0).getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError.createError("VotingCardSet", "id", votingCardSetId, "system.invalid.election.event.id.for.votingCardSet",
						"Invalid election event ID"));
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

		LogUtil.info("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted() + "\nIgnore not bound to parents flag is " + entitiesToLock
				.isIgnoreNotBoundToLockedEntities());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToLock)) {
				LogUtil.error("Field contains illegal character.");
				errors.add(ResponseError.createError("VotingCardSet", "title", "votingCardSet.id.contains.illegal.character"));
				continue;
			}

			final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(idToLock);

			if (votingCardSetData.getErrors().isEmpty()) {

				validateThatVotingCardSetIsBoundToLockedBallotBox(entitiesToLock, votingCardSetData, idsNotReady, errors);

			} else {
				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid voting card set to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("VotingCardSet", "id", idToLock, "votingCardSet.cannot.lock.invalid.id",
							"The id is invalid or the corresponding voting card set has been deleted."));
				}
			}
		}
	}

	/**
	 * Validate that voting card set is bound to locked ballot box.
	 *
	 * @param entitiesToLock    the entities to lock
	 * @param votingCardSetData the voting card set data
	 * @param idsNotReady       the ids not ready
	 * @param errors            the errors
	 */
	private void validateThatVotingCardSetIsBoundToLockedBallotBox(final EntitiesToLock entitiesToLock, final VotingCardSetData votingCardSetData,
			final List<String> idsNotReady, final List<ResponseError> errors) {

		final VotingCardSet votingCardSet = votingCardSetData.getVotingCardSets().get(0);
		final String votingCardSetId = votingCardSet.getId();
		final BallotBox ballotBox = votingCardSet.getBallotBox();

		if (ballotBox == null || !ballotBox.getStatus().equals(Status.LOCKED)) {
			idsNotReady.add(votingCardSetId);

			if (!entitiesToLock.isIgnoreNotBoundToLockedEntities()) {
				LogUtil.error(

						"You cannot lock a voting card set without binding it to a locked ballot box.");
				errors.add(ResponseError.createError("VotingCardSet", "ballotBox", "cannot.lock.votingCardSet.without.locked.bound.ballotBox",
						"You must bind voting card set of id " + votingCardSetId + " to a locked ballot box."));
			}
		}
	}

}
