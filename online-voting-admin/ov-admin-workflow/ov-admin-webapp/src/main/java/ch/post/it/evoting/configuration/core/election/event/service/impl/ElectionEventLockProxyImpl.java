/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventLockService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventLockProxy;

/**
 * The Class ElectionEventLockProxyImpl.
 */
@Service
public class ElectionEventLockProxyImpl implements ElectionEventLockProxy {

	/**
	 * The property to indicate if ignore bounds between entities
	 **/
	private static final String IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY = "locked.ignore.strategy";
	/**
	 * Boolean value for ignore locked strategy
	 **/
	private static final Boolean lockedIgnoreStrategy = Boolean.valueOf(PropertiesLoader.getProperty(IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY));
	/**
	 * The election event lock service.
	 */
	@Autowired
	private ElectionEventLockService electionEventLockService;
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * Lock election events.
	 *
	 * @param entitiesToLock the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockElectionEvents(final EntitiesToLock entitiesToLock) {

		LogUtil.debug(ActionOnResource.LOCK, "Locking election events ...");

		final List<String> idsNotFound = new ArrayList<String>();
		final List<String> idsNotReady = new ArrayList<String>();

		final List<ResponseError> errors = validateLock(entitiesToLock, idsNotFound, idsNotReady);

		final List<String> idsToLock = entitiesToLock.getIdsToLock();

		for (final String idNotFound : idsNotFound) {
			idsToLock.remove(idNotFound);
		}

		for (final String idNotReady : idsNotReady) {
			idsToLock.remove(idNotReady);
		}

		LogUtil.debug("Number of election events that cannot be found: " + idsNotFound.size());
		LogUtil.debug("Number of election events that are not ready to be locked because they have not defined locked administration authority: "
				+ idsNotReady.size());

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		lockEntitiesResponse.setResourceType("ElectionEvent");

		if (errors.isEmpty()) {
			final List<String> electionEventToLock = entitiesToLock.getIdsToLock();
			lockEntitiesResponse = electionEventLockService.lockElectionEvents(electionEventToLock);

			lockEntitiesResponse.setTotalEntities(entitiesToLock.getIdsToLock().size());
		} else {
			lockEntitiesResponse.setResourceType(null);
			lockEntitiesResponse.setErrors(errors);
		}

		lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());
		lockEntitiesResponse.setNumberOfEntitiesNotReady(idsNotReady.size());
		lockEntitiesResponse.setIdsNotReady(idsNotReady);

		return lockEntitiesResponse;
	}

	/**
	 * Validate lock.
	 *
	 * @param entitiesToLock the entities to lock
	 * @param idsNotFound    the ids not found
	 * @param idsNotReady    the ids not ready
	 * @return the list
	 */
	private List<ResponseError> validateLock(final EntitiesToLock entitiesToLock, final List<String> idsNotFound, final List<String> idsNotReady) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		LogUtil.debug("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted() + "\nIgnore not bound to parents flag is " + entitiesToLock
				.isIgnoreNotBoundToLockedEntities());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			final ElectionEventData electionEventData = electionEventService.getElectionEventById(idToLock);

			if (electionEventData.getErrors().isEmpty()) {

				if (!lockedIgnoreStrategy) {
					validateThatElectionEventIsBoundToLockedAdministrationBoard(electionEventData,
							electionEventData.getElectionEvents().get(0).getId(), entitiesToLock, idsNotReady, idToLock, errors);
				}

			} else {
				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid election event to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("ElectionEvent", "id", idToLock, "electionEvent.cannot.lock.invalid.id",
							"The id is invalid or the corresponding election event has been deleted."));
				}
			}
		}

		return errors;
	}

	/**
	 * Validate that election event is bound to locked administration board.
	 *
	 * @param electionEventData the election event data
	 * @param electionEventId   the election event id
	 * @param entitiesToLock    the entities to lock
	 * @param idsNotReady       the ids not ready
	 * @param idToLock          the id to lock
	 * @param errors            the errors
	 */
	private void validateThatElectionEventIsBoundToLockedAdministrationBoard(final ElectionEventData electionEventData, final String electionEventId,
			final EntitiesToLock entitiesToLock, final List<String> idsNotReady, final String idToLock, final List<ResponseError> errors) {

		final ElectionEvent electionEvent = electionEventData.getElectionEvents().get(0);

		final AdministrationAuthority administrationAuthority = electionEvent.getAdministrationAuthority();

		if (administrationAuthority == null || !administrationAuthority.getStatus().equals(Status.LOCKED)) {

			idsNotReady.add(idToLock);

			if (!entitiesToLock.isIgnoreNotBoundToLockedEntities()) {
				LogUtil.error("You cannot lock a election event without binding it to a locked administration authority.");
				errors.add(ResponseError.createError("ElectionEvent", "administrationAuthority",
						"cannot.lock.electionEvent.without.locked.bound.administrationAuthority",
						"You must bind election event of id " + electionEventId + " to a locked administration authority."));
			}
		}

	}
}
