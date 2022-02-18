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

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class AdministrationAuthorityRemoveProxyImpl.
 */
@Service
public class AdministrationAuthorityRemoveProxyImpl implements AdministrationAuthorityRemoveProxy {

	/**
	 * The administration authority remove service.
	 */
	@Autowired
	private AdministrationAuthorityRemoveService administrationAuthorityRemoveService;

	/**
	 * The administration authority service.
	 */
	@Autowired
	private AdministrationAuthorityService administrationAuthorityService;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Checks for bindings.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindings(final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.READ, "Checking if the administration authorities have bindings with election events...");

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("AdministrationAuthority");

		final List<String> administrationAuthoritiesToRemove = entitiesToRemove.getIdsToRemove();

		final HasBindingsData hasBindingsData = administrationAuthorityRemoveService.hasBindings(administrationAuthoritiesToRemove);

		hasBindingsResponse.setHasBindings(hasBindingsData.getHasBindings());
		hasBindingsResponse.setErrors(hasBindingsData.getErrors());

		return hasBindingsResponse;
	}

	/**
	 * Removes the administration authorities.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeAdministrationAuthorities(final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing administration authorities...");

		final List<String> idsLocked = new ArrayList<String>();
		final List<String> idsWithLockedChildren = new ArrayList<String>();
		final List<String> idsNotDeleted = new ArrayList<String>();

		final List<ResponseError> errors = validateRemove(entitiesToRemove, idsLocked, idsWithLockedChildren);

		final List<String> idsToRemove = entitiesToRemove.getIdsToRemove();

		for (final String idLocked : idsLocked) {
			idsToRemove.remove(idLocked);
			idsNotDeleted.add(idLocked);
		}

		for (final String idWithLockedChildren : idsWithLockedChildren) {
			idsToRemove.remove(idWithLockedChildren);
			idsNotDeleted.add(idWithLockedChildren);
		}

		LogUtil.debug("Number of administration authorities locked when trying to delete: " + idsLocked.size());
		LogUtil.debug(
				"Number of administration authorities with locked bound election events when trying to delete: " + idsWithLockedChildren.size());

		RemoveEntitiesResponse removeResponse = new RemoveEntitiesResponse();
		removeResponse.setResourceType("AdministrationAuthority");

		if (errors.isEmpty()) {
			removeResponse = administrationAuthorityRemoveService.deleteAdministrationAuthorities(idsToRemove);
		} else {
			removeResponse.setErrors(errors);
		}

		removeResponse.setNumberOfLockedEntities(idsLocked.size());
		removeResponse.setNumberOfEntitiesWithLockedChildren(idsWithLockedChildren.size());
		removeResponse.setIdsNotDeleted(idsNotDeleted);

		return removeResponse;
	}

	/**
	 * Validate remove.
	 *
	 * @param entitiesToRemove      the entities to remove
	 * @param idsLocked             the ids locked
	 * @param idsWithLockedChildren the ids with locked children
	 * @return the list
	 */
	private List<ResponseError> validateRemove(final EntitiesToRemove entitiesToRemove, final List<String> idsLocked,
			final List<String> idsWithLockedChildren) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		if (entitiesToRemove.getIdsToRemove() == null || entitiesToRemove.getIdsToRemove().isEmpty()) {
			return errors;
		}

		LogUtil.debug("Ignore locked flag is " + entitiesToRemove.isIgnoreLocked());

		for (final String idToRemove : entitiesToRemove.getIdsToRemove()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToRemove)) {
				LogUtil.error("Field contains illegal character.");
				errors.add(ResponseError.createError("administrationAuthority", "id", "administrationAuthority.id.contains.illegal.character"));
				continue;
			}

			final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService.getAdministrationAuthorityById(idToRemove);

			if (!administrationAuthorityData.getErrors().isEmpty()) {
				continue;
			}

			validateLocks(administrationAuthorityData, entitiesToRemove, idsLocked, idsWithLockedChildren, errors);
		}

		return errors;
	}

	/**
	 * Validate locks.
	 *
	 * @param administrationAuthorityData the administration authority data
	 * @param entitiesToRemove            the entities to remove
	 * @param idsLocked                   the ids locked
	 * @param idsWithLockedChildren       the ids with locked children
	 * @param errors                      the errors
	 */
	private void validateLocks(final AdministrationAuthorityData administrationAuthorityData, final EntitiesToRemove entitiesToRemove,
			final List<String> idsLocked, final List<String> idsWithLockedChildren, final List<ResponseError> errors) {

		final AdministrationAuthority administrationAuthority = administrationAuthorityData.getAdministrationAuthorities().get(0);

		final String idToRemove = administrationAuthority.getId();

		if (administrationAuthority.getStatus().equals(Status.LOCKED)) {
			idsLocked.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
				errors.add(ResponseError.createError("AdministrationAuthority", "id", idToRemove, "administrationAuthority.cannot.delete.locked",
						"Cannot delete entity because it is locked"));
			}
		} else if (hasAdministrationAuthorityLockedElectionEvents(administrationAuthority)) {
			idsWithLockedChildren.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error(

						"Cannot delete administration authority with id " + idToRemove + " because it is bound to locked election events.");
				errors.add(ResponseError
						.createError("AdministrationAuthority", "id", idToRemove, "administrationAuthority.cannot.delete.locked.electionEvents",
								"Cannot delete administration authority because it is bound to locked election events"));
			}
		}
	}

	/**
	 * Checks for administration authority locked election events.
	 *
	 * @param administrationAuthority the administration authority
	 * @return true, if successful
	 */
	private boolean hasAdministrationAuthorityLockedElectionEvents(final AdministrationAuthority administrationAuthority) {

		final Set<ElectionEvent> electionEvents = administrationAuthority.getElectionEvents();

		for (final ElectionEvent electionEvent : electionEvents) {
			if (electionEvent.getStatus().equals(Status.LOCKED)) {
				return true;
			}
		}

		return false;
	}

}
