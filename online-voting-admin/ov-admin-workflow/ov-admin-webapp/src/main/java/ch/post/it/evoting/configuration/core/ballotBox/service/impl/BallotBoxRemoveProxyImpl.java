/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxRemoveService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxRemoveProxyImpl.
 */
@Service
public class BallotBoxRemoveProxyImpl implements BallotBoxRemoveProxy {

	/**
	 * The ballot box remove service.
	 */
	@Autowired
	private BallotBoxRemoveService ballotBoxRemoveService;

	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;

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
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindings(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.READ, "Checking if the ballot boxes have bindings with voting card sets...");

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("BallotBox");

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			hasBindingsResponse.getErrors().add(error);
			return hasBindingsResponse;
		}

		final List<String> ballotBoxesToRemove = entitiesToRemove.getIdsToRemove();

		final HasBindingsData hasBindingsData = ballotBoxRemoveService.hasBindings(electionEventId, ballotBoxesToRemove);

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
	 * Removes the ballot boxes.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeBallotBoxes(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing ballot boxes...");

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

		LogUtil.debug("Number of ballot boxes locked when trying to delete: " + idsLocked.size());
		LogUtil.debug("Number of ballot boxes with locked bound voting card sets when trying to delete: " + idsWithLockedChildren.size());

		RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setResourceType("BallotBox");

		if (errors.isEmpty()) {
			removeBallotBoxesResponse = ballotBoxRemoveService.deleteBallotBoxes(electionEventId, idsToRemove);
		} else {
			removeBallotBoxesResponse.setErrors(errors);
		}

		removeBallotBoxesResponse.setTotalEntities(initialNumberOfIdsToRemove);

		removeBallotBoxesResponse.setNumberOfLockedEntities(idsLocked.size());
		removeBallotBoxesResponse.setNumberOfEntitiesWithLockedChildren(idsWithLockedChildren.size());
		removeBallotBoxesResponse.setIdsNotDeleted(idsNotDeleted);

		return removeBallotBoxesResponse;
	}

	/**
	 * Removes the all ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeAllBallotBoxes(final String electionEventId) {

		return removeBallotBoxes(electionEventId, prepareAllEntitiesToRemove(electionEventId));
	}

	/**
	 * Prepare all entities to remove.
	 *
	 * @param electionEventId the election event id
	 * @return the entities to remove
	 */
	private EntitiesToRemove prepareAllEntitiesToRemove(final String electionEventId) {

		final List<String> idsToRemove = ballotBoxRepository.findBallotBoxIdsForElectionEvent(electionEventId);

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
				errors.add(ResponseError.createError("BallotBox", "id", "ballotBox.id.contains.illegal.character"));
				continue;
			}

			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(idToRemove);

			if (!ballotBoxData.getErrors().isEmpty()) {
				continue;
			}

			final BallotBox ballotBox = ballotBoxData.getBallotBoxes().get(0);

			validateLockAndDependencies(ballotBox, idToRemove, entitiesToRemove, idsLocked, idsWithLockedChildren, errors);
		}

		return errors;
	}

	/**
	 * Validate lock and dependencies.
	 *
	 * @param ballotBox             the ballot box
	 * @param idToRemove            the id to remove
	 * @param entitiesToRemove      the entities to remove
	 * @param idsLocked             the ids locked
	 * @param idsWithLockedChildren the ids with locked children
	 * @param errors                the errors
	 */
	private void validateLockAndDependencies(final BallotBox ballotBox, final String idToRemove, final EntitiesToRemove entitiesToRemove,
			final List<String> idsLocked, final List<String> idsWithLockedChildren, final List<ResponseError> errors) {

		if (ballotBox.getStatus().equals(Status.LOCKED)) {
			idsLocked.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
				errors.add(ResponseError
						.createError("BallotBox", "id", idToRemove, "ballotBox.cannot.delete.locked", "Cannot delete entity because it is locked"));
			}
		} else if (hasBallotBoxLockedBoundVotingCardSets(ballotBox)) {
			idsWithLockedChildren.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error(

						"Cannot delete ballot box with id " + idToRemove + " because it is bound to locked voting card sets.");
				errors.add(ResponseError.createError("BallotBox", "id", idToRemove, "ballotBox.cannot.delete.locked.votingCardSets",
						"Cannot delete ballot box because it is bound to locked voting card sets"));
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
	 * Checks for ballot box locked bound voting card sets.
	 *
	 * @param ballotBox the ballot box
	 * @return true, if successful
	 */
	private boolean hasBallotBoxLockedBoundVotingCardSets(final BallotBox ballotBox) {

		final Set<VotingCardSet> votingCardSets = ballotBox.getVotingCardSets();

		for (final VotingCardSet votingCardSet : votingCardSets) {
			if (votingCardSet.getStatus().equals(Status.LOCKED)) {
				return true;
			}
		}

		return false;
	}

}
