/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetRemoveService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetRemoveProxy;

/**
 * The Class VotingCardSetRemoveProxyImpl.
 */
@Service
public class VotingCardSetRemoveProxyImpl implements VotingCardSetRemoveProxy {

	/**
	 * The voting card set remove service.
	 */
	@Autowired
	private VotingCardSetRemoveService votingCardSetRemoveService;

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The voting card set service.
	 */
	@Autowired
	private VotingCardSetService votingCardSetService;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * Removes the voting card sets.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeVotingCardSets(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing voting card sets...");

		final List<String> idsLocked = new ArrayList<String>();
		final List<String> idsNotDeleted = new ArrayList<String>();

		final int initialNumberOfIdsToRemove = entitiesToRemove.getIdsToRemove().size();

		final List<ResponseError> errors = validateRemove(entitiesToRemove, electionEventId, idsLocked);

		final List<String> idsToRemove = entitiesToRemove.getIdsToRemove();

		for (final String idLocked : idsLocked) {
			idsToRemove.remove(idLocked);
			idsNotDeleted.add(idLocked);
		}

		LogUtil.debug("Number of voting card sets locked when trying to delete: " + idsLocked.size());

		RemoveEntitiesResponse removeVotingCardSetsResponse = new RemoveEntitiesResponse();
		removeVotingCardSetsResponse.setResourceType("VotingCardSet");

		if (errors.isEmpty()) {
			removeVotingCardSetsResponse = votingCardSetRemoveService.deleteVotingCardSets(electionEventId, idsToRemove);
		} else {
			removeVotingCardSetsResponse.setErrors(errors);
		}
		removeVotingCardSetsResponse.setTotalEntities(initialNumberOfIdsToRemove);

		removeVotingCardSetsResponse.setNumberOfLockedEntities(idsLocked.size());
		removeVotingCardSetsResponse.setIdsNotDeleted(idsNotDeleted);

		return removeVotingCardSetsResponse;
	}

	/**
	 * Removes the all voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeAllVotingCardSets(final String electionEventId) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing all voting card sets of the election event...");

		final List<String> idsToRemove = votingCardSetRepository.findVotingCardSetIdsForElectionEvent(electionEventId);

		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		return removeVotingCardSets(electionEventId, entitiesToRemove);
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
	 * Validate remove.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @param electionEventId  the election event id
	 * @param idsLocked        the ids locked
	 * @return the list
	 */
	private List<ResponseError> validateRemove(final EntitiesToRemove entitiesToRemove, final String electionEventId, final List<String> idsLocked) {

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

		validateIdsForRemove(entitiesToRemove, idsLocked, errors);

		return errors;
	}

	/**
	 * Validate ids for remove.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @param idsLocked        the ids locked
	 * @param errors           the errors
	 */
	private void validateIdsForRemove(final EntitiesToRemove entitiesToRemove, final List<String> idsLocked, final List<ResponseError> errors) {

		for (final String idToRemove : entitiesToRemove.getIdsToRemove()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToRemove)) {
				LogUtil.error("Field contains illegal character.");
				errors.add(ResponseError.createError("VotingCardSet", "title", "votingCardSet.id.contains.illegal.character"));
				continue;
			}

			final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(idToRemove);

			if (!votingCardSetData.getErrors().isEmpty()) {
				continue;
			}

			final VotingCardSet votingCardSet = votingCardSetData.getVotingCardSets().get(0);

			if (votingCardSet.getStatus().equals(Status.LOCKED)) {
				idsLocked.add(idToRemove);
				if (!entitiesToRemove.isIgnoreLocked()) {
					LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
					errors.add(ResponseError.createError("VotingCardSet", "id", idToRemove, "votingCardSet.cannot.delete.locked",
							"Cannot delete entity because it is locked"));
				}
			}
		}
	}
}
