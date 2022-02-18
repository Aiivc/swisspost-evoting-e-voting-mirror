/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.rest.resource.assembly.AdministrationAuthorityListResourceAssembly;
import ch.post.it.evoting.configuration.core.authority.rest.resource.assembly.AdministrationAuthorityListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityProxy;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class AdministrationAuthorityProxyImpl.
 */
@Service
public class AdministrationAuthorityProxyImpl implements AdministrationAuthorityProxy {

	/**
	 * The Constant ADMINISTRATION_AUTHORITY.
	 */
	private static final String ADMINISTRATION_AUTHORITY = "AdministrationAuthority";

	/**
	 * The Constant UPDATE.
	 */
	private static final String UPDATE = "update";

	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;

	/**
	 * The administration authority service.
	 */
	@Autowired
	private AdministrationAuthorityService administrationAuthorityService;

	/**
	 * The administration authority data validator.
	 */
	@Autowired
	private AdministrationAuthorityDataValidator administrationAuthorityDataValidator;

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * Gets the administration authorities with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the administration authorities with pagination
	 */
	@Override
	public AdministrationAuthorityListResourceWithPagination getAdministrationAuthoritiesWithPagination(final PaginationInfo paginationInfo) {
		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		AdministrationAuthorityPage administrationAuthorityPage = administrationAuthorityService
				.getAdministrationAuthorities(paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		administrationAuthorityPage = validateAdministrationAuthorities(administrationAuthorityPage);

		return new AdministrationAuthorityListResourceWithPaginationAssembly(administrationAuthorityPage, paginationInfo,
				localeService.getCurrentUserLocale()).toResource();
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

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = new CreateAdministrationAuthorityResponse();

		administrationAuthorityDataValidator.validate(requestData, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			LogUtil.error("Invalid create administration authority request.");
			createAdministrationAuthorityResponse.setMessage("Invalid create administration authority request.");
			ErrorResults.buildResponseErrors(createAdministrationAuthorityResponse.getErrors(), "administrationAuthority",
					customAbstractBindingResult.getFieldErrors());
		} else {
			createAdministrationAuthorityResponse = administrationAuthorityService.createAdministrationAuthority(requestData);
			if (!requestData.getBoundElectionEventIds().isEmpty()) {
				administrationAuthorityService.updateAdministrationAuthorityById(requestData, createAdministrationAuthorityResponse.getId());
			}
		}

		return createAdministrationAuthorityResponse;
	}

	/**
	 * Update administration authorities.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the administration authority list resource
	 */
	@Override
	@Transactional
	public AdministrationAuthorityListResource updateAdministrationAuthorities(final CreateUpdateAdministrationAuthorityRequest requestData,
			final String fieldName, final String fieldValue) {

		AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();

		requestData.setMode(UPDATE);
		final AdministrationAuthoritySelectableField administrationAuthoritySelectableField = AdministrationAuthoritySelectableField
				.getByFieldName(fieldName);

		if (administrationAuthoritySelectableField == null) {
			administrationAuthorityListResource.getErrors().add(ResponseError
					.createError(ADMINISTRATION_AUTHORITY, fieldName, "administrationAuthority." + fieldName + ".field.not.supported"));
			LogUtil.error("administrationAuthority." + fieldName + ".field.not.supported");
		} else if ("id".equals(administrationAuthoritySelectableField.getFieldName())) {
			administrationAuthorityListResource = validateAndSendUpdateRequest(requestData, administrationAuthorityListResource, fieldValue);
		}

		return administrationAuthorityListResource;
	}

	/**
	 * Gets the administration authorities.
	 *
	 * @param fieldName  the field name
	 * @param fieldValue the field value
	 * @return the administration authorities
	 */
	@Override
	@Transactional
	public AdministrationAuthorityListResource getAdministrationAuthorities(final String fieldName, final String fieldValue) {

		AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();

		final AdministrationAuthoritySelectableField administrationAuthoritySelectableField = AdministrationAuthoritySelectableField
				.getByFieldName(fieldName);

		if (administrationAuthoritySelectableField == null) {
			final ResponseError error = new ResponseError();
			error.setResource(ADMINISTRATION_AUTHORITY);
			error.setField(fieldName);
			error.setCode("administrationAuthority.field.not.supported");

			LogUtil.error("administrationAuthority.field.not.supported");

			administrationAuthorityListResource.getErrors().add(error);
		} else if ("id".equals(administrationAuthoritySelectableField.getFieldName())) {
			final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService.getAdministrationAuthorityById(fieldValue);

			administrationAuthorityListResource = validateGetAdministrationAuthorityResponse(administrationAuthorityData,
					administrationAuthorityListResource);
		}

		return administrationAuthorityListResource;
	}

	/**
	 * Validate get administration authority response.
	 *
	 * @param administrationAuthorityData         the administration authority data
	 * @param administrationAuthorityListResource the administration authority list resource
	 * @return the administration authority list resource
	 */
	private AdministrationAuthorityListResource validateGetAdministrationAuthorityResponse(
			final AdministrationAuthorityData administrationAuthorityData, final AdministrationAuthorityListResource administrationAuthorityListResource) {

		if (!administrationAuthorityData.getErrors().isEmpty()) {
			final List<ResponseError> errors = administrationAuthorityListResource.getErrors();

			for (final ResponseError responseError : administrationAuthorityData.getErrors()) {
				errors.add(responseError);
			}
			return administrationAuthorityListResource;
		} else {
			final AdministrationAuthorityListResourceAssembly administrationAuthorityListResourceAssembly = new AdministrationAuthorityListResourceAssembly(
					localeService.getCurrentUserLocale(), administrationAuthorityListResource);
			final AdministrationAuthorityListResource admAuthorityListResource = administrationAuthorityListResourceAssembly
					.toResource(administrationAuthorityData);
			return admAuthorityListResource;
		}
	}

	/**
	 * Validate and send update request.
	 *
	 * @param requestData                         the request data
	 * @param administrationAuthorityListResource the administration authority list resource
	 * @param administrationAuthorityId           the administration authority id
	 * @return the administration authority list resource
	 */
	private AdministrationAuthorityListResource validateAndSendUpdateRequest(final CreateUpdateAdministrationAuthorityRequest requestData,
			final AdministrationAuthorityListResource administrationAuthorityListResource, final String administrationAuthorityId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		administrationAuthorityDataValidator.validateConsideringLocks(requestData, administrationAuthorityId, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(administrationAuthorityListResource.getErrors(), ADMINISTRATION_AUTHORITY,
					customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating Administration Authority has errors");
		} else {

			final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService
					.updateAdministrationAuthorityById(requestData, administrationAuthorityId);

			convertUpdateResponse(administrationAuthorityData, administrationAuthorityListResource);

		}
		return administrationAuthorityListResource;
	}

	/**
	 * Convert update response.
	 *
	 * @param administrationAuthorityData          the administration authority data
	 * @param administrationAuthoritytListResource the administration authorityt list resource
	 * @return the administration authority list resource
	 */
	private AdministrationAuthorityListResource convertUpdateResponse(final AdministrationAuthorityData administrationAuthorityData,
			final AdministrationAuthorityListResource administrationAuthoritytListResource) {

		validateUpdateResponse(administrationAuthorityData, administrationAuthoritytListResource);

		if (!administrationAuthoritytListResource.getErrors().isEmpty()) {
			return administrationAuthoritytListResource;
		}

		final AdministrationAuthorityListResourceAssembly administrationAuthorityListResourceAssembly = new AdministrationAuthorityListResourceAssembly(
				localeService.getCurrentUserLocale(), administrationAuthoritytListResource);

		return administrationAuthorityListResourceAssembly.toResource(administrationAuthorityData);
	}

	/**
	 * Validate update response.
	 *
	 * @param administrationAuthorityData         the administration authority data
	 * @param administrationAuthorityListResource the administration authority list resource
	 */
	private void validateUpdateResponse(final AdministrationAuthorityData administrationAuthorityData,
			final AdministrationAuthorityListResource administrationAuthorityListResource) {

		if (!administrationAuthorityData.getErrors().isEmpty()) {
			administrationAuthorityListResource.setErrors(administrationAuthorityData.getErrors());
			return;
		}
	}

	/**
	 * Validate administration authorities.
	 *
	 * @param administrationAuthorityPage the administration authority page
	 * @return the administration authority page
	 */
	private AdministrationAuthorityPage validateAdministrationAuthorities(final AdministrationAuthorityPage administrationAuthorityPage) {

		AdministrationAuthorityPage admAuthorityPage = administrationAuthorityPage;

		if (admAuthorityPage == null || admAuthorityPage.getAdministrationAuthorities() == null) {
			admAuthorityPage = new AdministrationAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<AdministrationAuthority>());
		}

		return admAuthorityPage;
	}
}
