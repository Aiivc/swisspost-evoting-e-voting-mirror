/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.AuthorityBuilder;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.exception.AdministrationAuthorityException;
import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationBoardMemberRepository;
import ch.post.it.evoting.backoffice.election.information.tenant.TenantService;

/**
 * The Class AdministrationAuthorityServiceImpl.
 */
@Service
public class AdministrationAuthorityServiceImpl implements AdministrationAuthorityService {

	/**
	 * The administration authority repository.
	 */
	@Autowired
	private AdministrationAuthorityRepository administrationAuthorityRepository;

	/**
	 * The administration board member repository.
	 */
	@Autowired
	private AdministrationBoardMemberRepository administrationBoardMemberRepository;

	@Autowired
	private TenantService tenantService;

	@Autowired
	private AdministrationAuthorityAndElectionEventsBindingService administrationAuthorityAndElectionEventsBindingService;

	/**
	 * Gets the administration authorities.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the administration authorities
	 */
	@Override
	public AdministrationAuthorityPage getAdministrationAuthorities(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "Getting administration authorities");

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		AdministrationAuthorityPage administrationAuthorityPage;
		Page<AdministrationAuthority> page;

		try {
			page = administrationAuthorityRepository.findAll(pageRequest);

			administrationAuthorityPage = buildAdministrationAuthorityPage(page);

		} catch (final PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to build Administration Authority Page");

			administrationAuthorityPage = new AdministrationAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<>());
		}

		LogUtil.debug("Number of administration authorities retrieved: " + administrationAuthorityPage.getTotalElements());

		return administrationAuthorityPage;
	}

	/**
	 * Creates the administration authority.
	 *
	 * @param requestData the request data
	 * @return the creates the administration authority response
	 */
	@Override
	@Transactional
	public CreateAdministrationAuthorityResponse createAdministrationAuthority(final CreateUpdateAdministrationAuthorityRequest requestData) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating Administration Authority...");

		final CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = new CreateAdministrationAuthorityResponse();

		try {
			final Tenant tenant = tenantService.getTenantById(requestData.getTenantId());

			final AuthorityBuilder administrationAuthorityBuilder = new AdministrationAuthorityBuilderImpl(requestData, tenant);

			final AdministrationAuthority newAdministrationAuthority = (AdministrationAuthority) administrationAuthorityBuilder.build();

			storeNewAdministrationAuthority(newAdministrationAuthority);

			createAdministrationAuthorityResponse.setId(newAdministrationAuthority.getId());
			createAdministrationAuthorityResponse.setTenantId(tenant.getId());

		} catch (final AdministrationAuthorityException eee) {
			LogUtil.error(eee, "Error trying to create the administration authority.");
			createAdministrationAuthorityResponse.getErrors()
					.add(ResponseError.createError("AdministrationAuthority", "N/A", "system.administrationAuthority.could.not.create"));
		}

		return createAdministrationAuthorityResponse;
	}

	/**
	 * Update administration authority by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the administration authority data
	 * @see AdministrationAuthorityService#updateAdministrationAuthorityById(CreateUpdateAdministrationAuthorityRequest, java.lang.String)
	 */
	@Override
	@Transactional
	public AdministrationAuthorityData updateAdministrationAuthorityById(final CreateUpdateAdministrationAuthorityRequest requestData,
			final String id) {
		LogUtil.debug("Updating Administration Authority...");

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();

		try {
			final Optional<AdministrationAuthority> administrationAuthority = administrationAuthorityRepository.findById(id);

			if (!administrationAuthority.isPresent() || requestData == null) {
				administrationAuthorityData.getErrors().add(ResponseError.createError("AdministrationAuthority", "N/A", "entity.not.found"));
			} else {
				buildAndSaveAdministrationAuthority(requestData, administrationAuthority.get());
				buildAdministrationAuthorityData(administrationAuthority.get(), administrationAuthorityData);
			}
		} catch (final AdministrationAuthorityException eee) {
			LogUtil.error(eee, "Error trying to update administration authority by id.");
			administrationAuthorityData.getErrors()
					.add(ResponseError.createError("AdministrationAuthority", "N/A", "system.administrationAuthority.could.not.update"));
		}

		return administrationAuthorityData;
	}

	/**
	 * Gets the administration authority by id.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @return the administration authority data
	 */
	@Override
	public AdministrationAuthorityData getAdministrationAuthorityById(final String administrationAuthorityId) {

		LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + administrationAuthorityId + " Getting administration authority.");

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		final Optional<AdministrationAuthority> administrationAuthority = administrationAuthorityRepository.findById(administrationAuthorityId);

		if (!administrationAuthority.isPresent()) {
			LogUtil.error("OBJECT_ID=" + administrationAuthorityId + " Administration authority was not found.");
			administrationAuthorityData.getErrors()
					.add(ResponseError.createError("AdministrationAuthority", "id", "system.administrationAuthority.not.found"));
		} else {
			administrationAuthorityData.getAdministrationAuthorities().add(administrationAuthority.get());
		}
		return administrationAuthorityData;
	}

	/**
	 * Builds the and save administration authority.
	 *
	 * @param requestData             the request data
	 * @param administrationAuthority the administration authority
	 */
	private void buildAndSaveAdministrationAuthority(final CreateUpdateAdministrationAuthorityRequest requestData,
			final AdministrationAuthority administrationAuthority) {

		administrationAuthorityAndElectionEventsBindingService.unbindElectionEventsFromAdministrationAuthority(administrationAuthority.getId());

		administrationBoardMemberRepository.deleteAll(administrationAuthority.getAdministrationBoardMembers());

		final AuthorityBuilder administrationAuthorityBuilder = new AdministrationAuthorityBuilderImpl(administrationAuthority, requestData,
				administrationAuthority.getTenant());

		final AdministrationAuthority admAuthority = (AdministrationAuthority) administrationAuthorityBuilder.build();

		final Set<ElectionEvent> electionEvents = administrationAuthorityAndElectionEventsBindingService
				.bindElectionEventsToAdministrationAuthority(admAuthority.getId(), requestData.getBoundElectionEventIds());

		admAuthority.setElectionEvents(electionEvents);

		LogUtil.debug(ActionOnResource.UPDATE,
				"OBJECT_ID=" + admAuthority.getId() + " Updating administration authority with title: " + admAuthority.getTitle());

		final AdministrationAuthority updatedAdministrationAuthority = administrationAuthorityRepository.save(admAuthority);
		LogUtil.info(ActionOnResource.UPDATE, "OBJECT_ID=" + updatedAdministrationAuthority.getId() + " Updated administration authority.");
	}

	/**
	 * Builds the administration authority data.
	 *
	 * @param updatedAdministrationAuthority the updated administration authority
	 * @param administrationAuthorityData    the administration authority data
	 */
	private void buildAdministrationAuthorityData(final AdministrationAuthority updatedAdministrationAuthority,
			final AdministrationAuthorityData administrationAuthorityData) {
		administrationAuthorityData.getAdministrationAuthorities().add(updatedAdministrationAuthority);
	}

	/**
	 * Store new administration authority.
	 *
	 * @param newAdministrationAuthority the new administration authority
	 */
	private void storeNewAdministrationAuthority(final AdministrationAuthority newAdministrationAuthority) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating administration authority with title: " + newAdministrationAuthority.getTitle());
		administrationAuthorityRepository.save(newAdministrationAuthority);

		LogUtil.info(ActionOnResource.CREATE, "OBJECT_ID=" + newAdministrationAuthority.getId() + " New electoral authority created.");
	}

	/**
	 * Builds the administration authority page.
	 *
	 * @param page the page
	 * @return the administration authority page
	 */
	private AdministrationAuthorityPage buildAdministrationAuthorityPage(final Page<AdministrationAuthority> page) {

		final AdministrationAuthorityPage administrationAuthorityPage;

		if (page == null) {
			administrationAuthorityPage = new AdministrationAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<AdministrationAuthority>());
		} else {
			administrationAuthorityPage = new AdministrationAuthorityPage(page.getTotalPages(), page.getTotalElements(), page.getSize(),
					page.getNumber(), page.getNumberOfElements(), page.getContent());
		}

		return administrationAuthorityPage;
	}

}
