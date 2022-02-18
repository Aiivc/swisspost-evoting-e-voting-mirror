/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class AdministrationAuthorityLockProxyImpl.
 */
@Service
public class AdministrationAuthorityLockProxyImpl implements AdministrationAuthorityLockProxy {

	/**
	 * The administration authority lock service.
	 */
	@Autowired
	private AdministrationAuthorityLockService administrationAuthorityLockService;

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
	 * Lock administration authorities.
	 *
	 * @param entitiesToLock the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAdministrationAuthorities(final EntitiesToLock entitiesToLock) {

		LogUtil.debug(ActionOnResource.LOCK, "Locking administration authorities ...");

		final List<String> idsNotFound = new ArrayList<String>();

		final List<ResponseError> errors = validateLock(entitiesToLock, idsNotFound);

		final List<String> idsToLock = entitiesToLock.getIdsToLock();

		for (final String idNotFound : idsNotFound) {
			idsToLock.remove(idNotFound);
		}

		LogUtil.debug("Number of administration authorities  that cannot be found: " + idsNotFound.size());

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		lockEntitiesResponse.setResourceType("AdministrationAuthority");

		if (errors.isEmpty()) {
			lockEntitiesResponse = administrationAuthorityLockService.lockAdministrationAuthorities(idsToLock);
		} else {
			lockEntitiesResponse.setErrors(errors);
			lockEntitiesResponse.setResourceType(null);
		}

		lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());

		return lockEntitiesResponse;
	}

	/**
	 * Validate lock.
	 *
	 * @param entitiesToLock the entities to lock
	 * @param idsNotFound    the ids not found
	 * @return the list
	 */
	private List<ResponseError> validateLock(final EntitiesToLock entitiesToLock, final List<String> idsNotFound) {

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		LogUtil.debug("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(idToLock)) {
				LogUtil.error("Field contains line change.");
				errors.add(ResponseError.createError("administrationAuthority", "id", "administrationAuthority.id.contains.illegal.character"));
			}

			final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService.getAdministrationAuthorityById(idToLock);

			if (!administrationAuthorityData.getErrors().isEmpty()) {

				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid adminstration authority to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("AdministrationAuthority", "id", idToLock, "administrationAuthority.cannot.lock.invalid.id",
							"The id is invalid or the corresponding administration authority has been deleted."));
				}
			}
		}

		return errors;
	}

}
