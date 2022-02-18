/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotRemoveService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.configuration.core.ballot.service.BallotRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotRemoveProxyImpl.
 */
@Service
public class BallotRemoveProxyImpl implements BallotRemoveProxy {

	/**
	 * The ballot remove service.
	 */
	@Autowired
	private BallotRemoveService ballotRemoveService;

	/**
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;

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
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindings(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.READ, "Checking if the ballots have bindings with ballot boxes or contests...");

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Ballot");

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			hasBindingsResponse.getErrors().add(error);
			return hasBindingsResponse;
		}

		final List<String> ballotsToRemove = entitiesToRemove.getIdsToRemove();

		final HasBindingsData hasBindingsData = ballotRemoveService.hasBindings(electionEventId, ballotsToRemove);

		hasBindingsResponse.setHasBindings(hasBindingsData.getHasBindings());
		hasBindingsResponse.setErrors(hasBindingsData.getErrors());

		return hasBindingsResponse;
	}

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindingsAll(final String electionEventId) {

		return hasBindings(electionEventId, prepareAllEntitiesToRemove(electionEventId));
	}

	/**
	 * Removes the ballots.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeBallots(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing ballots...");

		final List<String> idsLocked = new ArrayList<String>();
		final List<String> idsWithLockedChildren = new ArrayList<String>();
		final List<String> idsNotDeleted = new ArrayList<String>();

		final int initialNumberOfIdsToRemove = entitiesToRemove.getIdsToRemove().size();

		final List<ResponseError> errors = validateRemove(electionEventId, entitiesToRemove, idsLocked, idsWithLockedChildren);

		final List<String> idsToRemove = entitiesToRemove.getIdsToRemove();

		for (final String idLocked : idsLocked) {
			idsToRemove.remove(idLocked);
			idsNotDeleted.add(idLocked);
		}

		for (final String idWithLockedChildren : idsWithLockedChildren) {
			idsToRemove.remove(idWithLockedChildren);
			idsNotDeleted.add(idWithLockedChildren);
		}

		LogUtil.debug("Number of ballots locked when trying to delete: " + idsLocked.size());
		LogUtil.debug("Number of ballots with locked bound ballot boxes when trying to delete: " + idsWithLockedChildren.size());

		RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setResourceType("Ballot");

		if (errors.isEmpty()) {
			removeBallotsResponse = ballotRemoveService.deleteBallots(electionEventId, idsToRemove);
		} else {
			removeBallotsResponse.setErrors(errors);
		}

		removeBallotsResponse.setTotalEntities(initialNumberOfIdsToRemove);

		removeBallotsResponse.setNumberOfLockedEntities(idsLocked.size());
		removeBallotsResponse.setNumberOfEntitiesWithLockedChildren(idsWithLockedChildren.size());
		removeBallotsResponse.setIdsNotDeleted(idsNotDeleted);

		return removeBallotsResponse;
	}

	/**
	 * Removes all ballots.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeAllBallots(final String electionEventId) {

		return removeBallots(electionEventId, prepareAllEntitiesToRemove(electionEventId));
	}

	/**
	 * Prepare all entities to remove.
	 *
	 * @param electionEventId the election event id
	 * @return the entities to remove
	 */
	private EntitiesToRemove prepareAllEntitiesToRemove(final String electionEventId) {

		final List<String> idsToRemove = ballotRepository.findBallotIdsForElectionEvent(electionEventId);

		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		return entitiesToRemove;
	}

	/**
	 * Validate remove.
	 *
	 * @param electionEventId       the election event id
	 * @param entitiesToRemove      the entities to remove
	 * @param idsLocked             the ids locked
	 * @param idsWithLockedChildren the ids with locked children
	 * @return the list
	 */
	private List<ResponseError> validateRemove(final String electionEventId, final EntitiesToRemove entitiesToRemove, final List<String> idsLocked,
			final List<String> idsWithLockedChildren) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			return errors;
		}

		if (entitiesToRemove.getIdsToRemove() == null || entitiesToRemove.getIdsToRemove().isEmpty()) {
			return errors;
		}

		LogUtil.debug("Ignore locked flag is " + entitiesToRemove.isIgnoreLocked());

		for (final String idToRemove : entitiesToRemove.getIdsToRemove()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToRemove)) {
				LogUtil.error("Field contains illegal character.");
				errors.add(ResponseError.createError("Ballot", "id", "ballot.id.contains.illegal.character"));
				continue;
			}

			final BallotData ballotData = ballotService.getBallotById(idToRemove);

			if (!ballotData.getErrors().isEmpty()) {
				continue;
			}

			final Ballot ballot = ballotData.getBallots().get(0);

			validateLockAndDependencies(ballot, idsLocked, idToRemove, entitiesToRemove, idsWithLockedChildren, errors);
		}

		return errors;
	}

	/**
	 * Validate lock and dependencies.
	 *
	 * @param ballot                the ballot
	 * @param idsLocked             the ids locked
	 * @param idToRemove            the id to remove
	 * @param entitiesToRemove      the entities to remove
	 * @param idsWithLockedChildren the ids with locked children
	 * @param errors                the errors
	 */
	private void validateLockAndDependencies(final Ballot ballot, final List<String> idsLocked, final String idToRemove,
			final EntitiesToRemove entitiesToRemove, final List<String> idsWithLockedChildren, final List<ResponseError> errors) {

		if (ballot.getStatus().equals(Status.LOCKED)) {
			idsLocked.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
				errors.add(ResponseError
						.createError("Ballot", "id", idToRemove, "ballot.cannot.delete.locked", "Cannot delete entity because it is locked"));
			}
		} else if (hasBallotLockedBoundBallotBoxes(ballot)) {
			idsWithLockedChildren.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete ballot with id " + idToRemove + " because it is bound to locked ballot boxes.");
				errors.add(ResponseError.createError("Ballot", "id", idToRemove, "ballot.cannot.delete.locked.ballotBoxes",
						"Cannot delete ballot because it is bound to locked ballot boxes"));
			}
		}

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
	 * Checks for ballot locked bound ballot boxes.
	 *
	 * @param ballot the ballot
	 * @return true, if successful
	 */
	private boolean hasBallotLockedBoundBallotBoxes(final Ballot ballot) {

		final Set<BallotBox> ballotBoxes = ballot.getBallotBoxes();

		for (final BallotBox ballotBox : ballotBoxes) {
			if (ballotBox.getStatus().equals(Status.LOCKED)) {
				return true;
			}
		}

		return false;
	}

}
