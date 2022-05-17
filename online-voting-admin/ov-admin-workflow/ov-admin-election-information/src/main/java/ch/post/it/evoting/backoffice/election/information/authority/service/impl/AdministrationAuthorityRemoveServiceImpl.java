/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;

/**
 * The Class AdministrationAuthorityRemoveServiceImpl.
 */
@Service
public class AdministrationAuthorityRemoveServiceImpl implements AdministrationAuthorityRemoveService {

	/**
	 * The administration authority repository.
	 */
	@Autowired
	private AdministrationAuthorityRepository administrationAuthorityRepository;

	/**
	 * The bindings resolver service.
	 */
	@Autowired
	private BindingsResolverService bindingsResolverService;

	/**
	 * The administration authority and election events binding service.
	 */
	@Autowired
	private AdministrationAuthorityAndElectionEventsBindingService administrationAuthorityAndElectionEventsBindingService;

	/**
	 * Checks for bindings.
	 *
	 * @param administrationAuthorityIds the administration authority ids
	 * @return the checks for bindings data
	 */
	@Override
	public HasBindingsData hasBindings(final List<String> administrationAuthorityIds) {

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.setHasBindings(false);

		for (final String administrationAuthorityId : administrationAuthorityIds) {

			if (administrationAuthorityId != null && bindingsResolverService.hasTheAdministrationAuthorityBindings(administrationAuthorityId)) {
				LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + administrationAuthorityId + " The administration authority has bindings.");
				hasBindingsData.setHasBindings(true);
				break;
			}
		}

		return hasBindingsData;
	}

	/**
	 * Delete administration authorities.
	 *
	 * @param administrationAuthoritiesToDelete the administration authorities to delete
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse deleteAdministrationAuthorities(final List<String> administrationAuthoritiesToDelete) {

		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setResourceType("AdministrationAuthority");

		if (administrationAuthoritiesToDelete == null) {
			LogUtil.error("Null administration authorities to delete list");
			return removeElectoralAuthoritiesResponse;
		}

		for (final String administrationAuthorityId : administrationAuthoritiesToDelete) {

			if (administrationAuthorityId != null) {

				final Optional<AdministrationAuthority> administrationAuthority = administrationAuthorityRepository.findById(administrationAuthorityId);

				if (administrationAuthority.isPresent()) {
					if (!administrationAuthority.get().getStatus().equals(Status.LOCKED)) {

						administrationAuthorityAndElectionEventsBindingService
								.unbindElectionEventsFromAdministrationAuthority(administrationAuthorityId);

						administrationAuthorityRepository.deleteById(administrationAuthorityId);

						LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + administrationAuthorityId + " Administration authority deleted.");
					}
				} else {
					LogUtil.error("OBJECT_ID=" + administrationAuthorityId + " Administration authority was not found.");
				}
			}
		}

		return removeElectoralAuthoritiesResponse;
	}

}
