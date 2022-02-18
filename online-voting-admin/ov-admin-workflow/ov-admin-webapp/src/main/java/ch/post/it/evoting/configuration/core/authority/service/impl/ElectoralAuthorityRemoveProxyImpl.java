/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class ElectoralAuthorityRemoveProxyImpl.
 */
@Service
public class ElectoralAuthorityRemoveProxyImpl implements ElectoralAuthorityRemoveProxy {

	/**
	 * The electoral authority remove service.
	 */
	@Autowired
	private ElectoralAuthorityRemoveService electoralAuthorityRemoveService;

	/**
	 * The electoral authority service.
	 */
	@Autowired
	private ElectoralAuthorityService electoralAuthorityService;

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
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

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

		LogUtil.debug(ActionOnResource.READ, "Checking if the electoral authorities have bindings with ballot boxes...");

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectoralAuthority");

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			hasBindingsResponse.getErrors().add(error);
			return hasBindingsResponse;
		}

		final List<String> electoralAuthoritiesToRemove = entitiesToRemove.getIdsToRemove();

		final HasBindingsData hasBindingsData = electoralAuthorityRemoveService.hasBindings(electionEventId, electoralAuthoritiesToRemove);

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
	 * Removes the electoral authorities.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the electoral authorities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeElectoralAuthorities(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing electoral authorities...");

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

		LogUtil.debug("Number of electoral authorities locked when trying to delete: " + idsLocked.size());
		LogUtil.debug("Number of electoral authorities with locked bound ballot boxes when trying to delete: " + idsWithLockedChildren.size());

		RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		if (errors.isEmpty()) {
			removeElectoralAuthoritiesResponse = electoralAuthorityRemoveService.deleteElectoralAuthorities(electionEventId, idsToRemove);
		} else {
			removeElectoralAuthoritiesResponse.setErrors(errors);
		}

		removeElectoralAuthoritiesResponse.setTotalEntities(initialNumberOfIdsToRemove);

		removeElectoralAuthoritiesResponse.setNumberOfLockedEntities(idsLocked.size());
		removeElectoralAuthoritiesResponse.setNumberOfEntitiesWithLockedChildren(idsWithLockedChildren.size());
		removeElectoralAuthoritiesResponse.setIdsNotDeleted(idsNotDeleted);

		return removeElectoralAuthoritiesResponse;
	}

	/**
	 * Removes all electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeAllElectoralAuthorities(final String electionEventId) {

		return removeElectoralAuthorities(electionEventId, prepareAllEntitiesToRemove(electionEventId));
	}

	/**
	 * Prepare all entities to remove.
	 *
	 * @param electionEventId the election event id
	 * @return the entities to remove
	 */
	private EntitiesToRemove prepareAllEntitiesToRemove(final String electionEventId) {

		final List<String> idsToRemove = electoralAuthorityRepository.findElectoralAuthorityIdsForElectionEvent(electionEventId);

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
				errors.add(ResponseError.createError("electoralAuthority", "id", "electoralAuthority.id.contains.illegal.character"));
				continue;
			}

			final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(idToRemove);

			if (!electoralAuthorityData.getErrors().isEmpty()) {
				continue;
			}

			final ElectoralAuthority electoralAuthority = electoralAuthorityData.getElectoralAuthorities().get(0);

			validateLockAndDependencies(electoralAuthority, idsLocked, idToRemove, entitiesToRemove, idsWithLockedChildren, errors);

		}

		return errors;
	}

	/**
	 * Validate lock and dependencies.
	 *
	 * @param electoralAuthority    the electoral authority
	 * @param idsLocked             the ids locked
	 * @param idToRemove            the id to remove
	 * @param entitiesToRemove      the entities to remove
	 * @param idsWithLockedChildren the ids with locked children
	 * @param errors                the errors
	 */
	private void validateLockAndDependencies(final ElectoralAuthority electoralAuthority, final List<String> idsLocked, final String idToRemove,
			final EntitiesToRemove entitiesToRemove, final List<String> idsWithLockedChildren, final List<ResponseError> errors) {

		if (electoralAuthority.getStatus().equals(Status.LOCKED)) {
			idsLocked.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
				errors.add(ResponseError.createError("ElectoralAuthority", "id", idToRemove, "electoralAuthority.cannot.delete.locked",
						"Cannot delete entity because it is locked"));
			}
		} else if (hasElectoralAuthorityLockedBoundBallotBoxes(electoralAuthority)) {
			idsWithLockedChildren.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete electoral authority with id " + idToRemove + " because it is bound to locked ballot boxes.");
				errors.add(ResponseError.createError("ElectoralAuthority", "id", idToRemove, "electoralAuthority.cannot.delete.locked.ballotBoxes",
						"Cannot delete electoral authority because it is bound to locked ballot boxes"));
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
	 * Checks for electoral authority locked bound ballot boxes.
	 *
	 * @param electoralAuthority the electoral authority
	 * @return true, if successful
	 */
	private boolean hasElectoralAuthorityLockedBoundBallotBoxes(final ElectoralAuthority electoralAuthority) {

		final Set<BallotBox> ballotBoxes = electoralAuthority.getBallotBoxes();

		for (final BallotBox ballotBox : ballotBoxes) {
			if (ballotBox.getStatus().equals(Status.LOCKED)) {
				return true;
			}
		}

		return false;
	}
}
