/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventRemoveService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventRemoveProxy;

/**
 * The Class ElectionEventRemoveProxyImpl.
 */
@Service
public class ElectionEventRemoveProxyImpl implements ElectionEventRemoveProxy {

	/**
	 * The election event remove service.
	 */
	@Autowired
	private ElectionEventRemoveService electionEventRemoveService;

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * Checks for bindings.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindings(final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.READ, "Checking if the election events have bindings with other entities...");

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectionEvent");

		final List<String> electionEventsToRemove = entitiesToRemove.getIdsToRemove();

		final HasBindingsData hasBindingsData = electionEventRemoveService.hasBindings(electionEventsToRemove);

		hasBindingsResponse.setHasBindings(hasBindingsData.getHasBindings());
		hasBindingsResponse.setErrors(hasBindingsData.getErrors());

		return hasBindingsResponse;
	}

	/**
	 * Removes the election events.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeElectionEvents(final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing election events...");

		final List<String> idsLocked = new ArrayList<String>();
		final List<String> idsNotDeleted = new ArrayList<String>();

		final List<ResponseError> errors = validateRemove(entitiesToRemove, idsLocked);

		final List<String> idsToRemove = entitiesToRemove.getIdsToRemove();

		for (final String idLocked : idsLocked) {
			idsToRemove.remove(idLocked);
			idsNotDeleted.add(idLocked);
		}

		final RemoveEntitiesResponse removeElectionEventsResponse = new RemoveEntitiesResponse();
		removeElectionEventsResponse.setResourceType("ElectionEvent");

		if (errors.isEmpty()) {
			final List<String> notDeleted = electionEventRemoveService.deleteElectionEvents(idsToRemove);

			for (final String notDeletedId : notDeleted) {

				if (!idsNotDeleted.contains(notDeletedId)) {
					idsNotDeleted.add(notDeletedId);
				}
			}
			removeElectionEventsResponse.setTotalEntities(entitiesToRemove.getIdsToRemove().size());

		} else {
			removeElectionEventsResponse.setErrors(errors);
		}

		removeElectionEventsResponse.setNumberOfLockedEntities(idsLocked.size());
		removeElectionEventsResponse.setIdsNotDeleted(idsNotDeleted);

		return removeElectionEventsResponse;
	}

	/**
	 * Validate remove.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @param idsLocked        the ids locked
	 * @return the list
	 */
	private List<ResponseError> validateRemove(final EntitiesToRemove entitiesToRemove, final List<String> idsLocked) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		LogUtil.debug("Ignore locked flag is " + entitiesToRemove.isIgnoreLocked());

		if (entitiesToRemove.getIdsToRemove() == null || entitiesToRemove.getIdsToRemove().isEmpty()) {
			return errors;
		}

		for (final String idToRemove : entitiesToRemove.getIdsToRemove()) {

			final ElectionEventData electionEventData = electionEventService.getElectionEventById(idToRemove);

			if (!electionEventData.getErrors().isEmpty()) {
				continue;
			}

			final ElectionEvent electionEvent = electionEventData.getElectionEvents().get(0);

			if (electionEvent.getStatus().equals(Status.LOCKED)) {
				idsLocked.add(idToRemove);
				if (!entitiesToRemove.isIgnoreLocked()) {
					LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
					errors.add(ResponseError.createError("ElectionEvent", "id", idToRemove, "electionEvent.cannot.delete.locked",
							"Cannot delete entity because it is locked"));
				}
			}
		}
		return errors;
	}
}
