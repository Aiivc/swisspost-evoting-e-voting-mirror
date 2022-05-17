/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;

/**
 * The Class AdministrationAuthorityLockServiceImpl.
 */
@Service
public class AdministrationAuthorityLockServiceImpl implements AdministrationAuthorityLockService {

	/**
	 * The administration authority repository.
	 */
	@Autowired
	private AdministrationAuthorityRepository administrationAuthorityRepository;

	/**
	 * Lock administration authorities.
	 *
	 * @param administrationAuthoritiesToLock the administration authorities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAdministrationAuthorities(final List<String> administrationAuthoritiesToLock) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		lockedEntitiesResponse.setResourceType("AdministrationAuthority");

		final List<AdministrationAuthority> administrationAuthorities = administrationAuthorityRepository.findAllById(administrationAuthoritiesToLock);

		int numberOfEntitiesLocked = 0;
		for (final AdministrationAuthority administrationAuthority : administrationAuthorities) {
			if (administrationAuthority.getStatus() != null && administrationAuthority.getStatus().equals(Status.LOCKED)) {
				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + administrationAuthority.getId() + " Administration authority was already locked.");
			} else {

				administrationAuthority.setStatus(Status.LOCKED);
				administrationAuthorityRepository.save(administrationAuthority);
				numberOfEntitiesLocked++;

				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + administrationAuthority.getId() + " Administration authority locked.");
			}
		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}

}
