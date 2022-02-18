/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class ElectoralAuthorityLockProxyImpl.
 */
@Service
public class ElectoralAuthorityLockProxyImpl implements ElectoralAuthorityLockProxy {

	private static final String EA_RESOURCE_TYPE = "ElectoralAuthority";

	/**
	 * The electoral authority service.
	 */
	@Autowired
	private ElectoralAuthorityService electoralAuthorityService;

	/**
	 * The electoral authority lock service.
	 */
	@Autowired
	private ElectoralAuthorityLockService electoralAuthorityLockService;

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The Administration authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * Lock electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockElectoralAuthorities(final String electionEventId, final EntitiesToLock entitiesToLock) {

		LogUtil.debug(ActionOnResource.LOCK, "Locking electoral authorities ...");

		final List<String> idsNotFound = new ArrayList<>();

		final int initialNumberOfIdsToLock = entitiesToLock.getIdsToLock().size();

		final List<ResponseError> errors = new ArrayList<>();
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		if (!areElectoralAuthoritiesFromCorrectElectionEvent(electionEventId, lockEntitiesResponse, entitiesToLock, errors)) {
			return lockEntitiesResponse;
		}

		validateLock(entitiesToLock, idsNotFound, errors);

		final List<String> idsToLock = entitiesToLock.getIdsToLock();

		for (final String idNotFound : idsNotFound) {
			idsToLock.remove(idNotFound);
		}

		LogUtil.debug("Number of electoral authorities that cannot be found: " + idsNotFound.size());

		if (!errors.isEmpty()) {
			lockEntitiesResponse.setErrors(errors);
		} else if (!idsToLock.isEmpty()) {
			lockEntitiesResponse = electoralAuthorityLockService.lockElectoralAuthorities(electionEventId, idsToLock);
		}

		lockEntitiesResponse.setTotalEntities(initialNumberOfIdsToLock);

		lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());

		lockEntitiesResponse.setResourceType(EA_RESOURCE_TYPE);

		return lockEntitiesResponse;
	}

	/**
	 * Lock all electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAllElectoralAuthorities(final String electionEventId) {

		final List<String> idsToLock = electoralAuthorityRepository.findElectoralAuthorityIdsForElectionEvent(electionEventId);

		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.setIdsToLock(idsToLock);
		entitiesToLock.setIgnoreDeleted(true);
		entitiesToLock.setIgnoreMissingFields(true);
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		return lockElectoralAuthorities(electionEventId, entitiesToLock);
	}

	/**
	 * Are electoral authorities from correct election event.
	 *
	 * @param electionEventId      the election event id
	 * @param lockEntitiesResponse the lock entities response
	 * @param entitiesToLock       the entities to lock
	 * @param errors               the errors
	 * @return true, if successful
	 */
	private boolean areElectoralAuthoritiesFromCorrectElectionEvent(final String electionEventId, final LockEntitiesResponse lockEntitiesResponse,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		if (hasElectoralAuthorityFromDifferentElectionEvent(electionEventId, entitiesToLock.getIdsToLock(), errors)) {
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
	 * Checks for electoral authority from different election event.
	 *
	 * @param electionEventId       the election event id
	 * @param electoralAuthorityIds the electoral authority ids
	 * @param errors                the errors
	 * @return true, if successful
	 */
	private boolean hasElectoralAuthorityFromDifferentElectionEvent(final String electionEventId, final List<String> electoralAuthorityIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String electoralAuthorityId : electoralAuthorityIds) {
			if (electoralAuthorityId == null) {
				continue;
			}

			final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId);

			if (!electoralAuthorityData.getErrors().isEmpty()) {
				continue;
			}

			electionEventIdOther = electoralAuthorityData.getElectoralAuthorities().get(0).getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError
						.createError("ElectoralAuthority", "id", electoralAuthorityId, "system.invalid.election.event.id.for.electoralAuthority",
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
	 * @param errors         the errors
	 */
	private void validateLock(final EntitiesToLock entitiesToLock, final List<String> idsNotFound, final List<ResponseError> errors) {

		LogUtil.debug("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(idToLock);

			if (!electoralAuthorityData.getErrors().isEmpty()) {

				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid electoral authority to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("ElectoralAuthority", "id", idToLock, "electoralAuthority.cannot.lock.invalid.id",
							"The id is invalid or the corresponding electoral authority has been deleted."));
				}
			}
		}
	}

}
