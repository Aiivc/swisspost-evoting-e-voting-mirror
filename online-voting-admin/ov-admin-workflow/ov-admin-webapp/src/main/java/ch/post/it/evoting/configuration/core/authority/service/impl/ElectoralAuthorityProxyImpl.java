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

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.rest.resource.assembly.ElectoralAuthorityListResourceAssembly;
import ch.post.it.evoting.configuration.core.authority.rest.resource.assembly.ElectoralAuthorityListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityProxy;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class ElectoralAuthorityProxyImpl.
 */
@Service
public class ElectoralAuthorityProxyImpl implements ElectoralAuthorityProxy {

	/**
	 * The Constant ELECTORAL_AUTHORITY.
	 */
	private static final String ELECTORAL_AUTHORITY = "ElectoralAuthority";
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
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;
	/**
	 * The electoral authority data validator.
	 */
	@Autowired
	private ElectoralAuthorityDataValidator electoralAuthorityDataValidator;

	/**
	 * Gets the electoral authorities with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the electoral authorities with pagination
	 * @see ElectoralAuthorityProxy#getElectoralAuthoritiesWithPagination(java.lang.String, PaginationInfo)
	 */
	@Override
	public ElectoralAuthorityListResourceWithPagination getElectoralAuthoritiesWithPagination(final String electionEventId,
			final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		ElectoralAuthorityPage electoralAuthorityPage = electoralAuthorityService
				.getElectoralAuthorities(electionEventId, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		electoralAuthorityPage = validateElectoralAuthorities(electoralAuthorityPage);

		return new ElectoralAuthorityListResourceWithPaginationAssembly(electoralAuthorityPage, paginationInfo, localeService.getCurrentUserLocale())
				.toResource();
	}

	/**
	 * Creates the electoral authority.
	 *
	 * @param requestData the request data
	 * @return the creates the electoral authority response
	 */
	@Override
	@Transactional
	public CreateElectoralAuthorityResponse createElectoralAuthority(final CreateUpdateElectoralAuthorityRequest requestData) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		CreateElectoralAuthorityResponse createElectoralAuthorityResponse = new CreateElectoralAuthorityResponse();

		electoralAuthorityDataValidator.validate(requestData, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			LogUtil.error("Invalid create electoral authority request.");
			createElectoralAuthorityResponse.setMessage("Invalid create electoral authority request.");
			ErrorResults.buildResponseErrors(createElectoralAuthorityResponse.getErrors(), "electoralAuthority",
					customAbstractBindingResult.getFieldErrors());
		} else {
			createElectoralAuthorityResponse = electoralAuthorityService.createElectoralAuthority(requestData);
		}

		return createElectoralAuthorityResponse;
	}

	/**
	 * Update electoral authorities.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the electoral authority list resource
	 */
	@Override
	@Transactional
	public ElectoralAuthorityListResource updateElectoralAuthorities(final CreateUpdateElectoralAuthorityRequest requestData, final String fieldName,
			final String fieldValue) {

		ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();

		requestData.setMode(UPDATE);
		final ElectoralAuthoritySelectableField electoralAuthoritySelectableField = ElectoralAuthoritySelectableField.getByFieldName(fieldName);

		if (electoralAuthoritySelectableField == null) {
			electoralAuthorityListResource.getErrors()
					.add(ResponseError.createError(ELECTORAL_AUTHORITY, fieldName, "electoralAuthority." + fieldName + ".field.not.supported"));
			LogUtil.error("electoralAuthority." + fieldName + ".field.not.supported");
		} else if ("id".equals(electoralAuthoritySelectableField.getFieldName())) {
			electoralAuthorityListResource = validateAndSendUpdateRequest(requestData, electoralAuthorityListResource, fieldValue,
					requestData.getElectionEventId());
		}

		return electoralAuthorityListResource;
	}

	/**
	 * Gets the electoral authorities.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the electoral authorities
	 * @see ElectoralAuthorityProxy#getElectoralAuthorities(java.lang.String, java.lang.String, java.lang.String)
	 */
	@Override
	@Transactional
	public ElectoralAuthorityListResource getElectoralAuthorities(final String fieldName, final String fieldValue, final String electionEventId) {

		ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();

		if (!electionEventExists(electionEventId, electoralAuthorityListResource)) {
			return electoralAuthorityListResource;
		}

		final ElectoralAuthoritySelectableField electoralAuthoritySelectableField = ElectoralAuthoritySelectableField.getByFieldName(fieldName);

		if (electoralAuthoritySelectableField == null) {
			final ResponseError error = new ResponseError();
			error.setResource(ELECTORAL_AUTHORITY);
			error.setField(fieldName);
			error.setCode("electoralAuthority.field.not.supported");

			LogUtil.error("electoralAuthority.field.not.supported");

			electoralAuthorityListResource.getErrors().add(error);
		} else if ("id".equals(electoralAuthoritySelectableField.getFieldName())) {
			final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(fieldValue);

			electoralAuthorityListResource = validateGetElectoralAuthorityResponse(electoralAuthorityData, electoralAuthorityListResource);
		}

		return electoralAuthorityListResource;
	}

	/**
	 * Validate and send update request.
	 *
	 * @param requestData                    the request data
	 * @param electoralAuthorityListResource the electoral authority list resource
	 * @param electoralAuthorityId           the electoral authority id
	 * @param electionEventId                the election event id
	 * @return the electoral authority list resource
	 */
	private ElectoralAuthorityListResource validateAndSendUpdateRequest(final CreateUpdateElectoralAuthorityRequest requestData,
			final ElectoralAuthorityListResource electoralAuthorityListResource, final String electoralAuthorityId, final String electionEventId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		if (!electionEventExists(electionEventId, electoralAuthorityListResource)) {
			return electoralAuthorityListResource;
		}

		requestData.setElectionEventId(electionEventId);

		electoralAuthorityDataValidator.validateConsideringLocks(requestData, electoralAuthorityId, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(electoralAuthorityListResource.getErrors(), ELECTORAL_AUTHORITY,
					customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating Electoral Authority has errors");
		} else {

			final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.updateElectoralAuthorityById(requestData, electoralAuthorityId);

			convertUpdateResponse(electoralAuthorityData, electoralAuthorityListResource, electionEventId);

		}
		return electoralAuthorityListResource;
	}

	/**
	 * Convert update response.
	 *
	 * @param electoralAuthorityData          the electoral authority data
	 * @param electoralAuthoritytListResource the electoral authorityt list resource
	 * @param electionEventId                 the election event id
	 * @return the electoral authority list resource
	 */
	private ElectoralAuthorityListResource convertUpdateResponse(final ElectoralAuthorityData electoralAuthorityData,
			final ElectoralAuthorityListResource electoralAuthoritytListResource, final String electionEventId) {

		validateUpdateResponse(electoralAuthorityData, electoralAuthoritytListResource, electionEventId);

		if (!electoralAuthoritytListResource.getErrors().isEmpty()) {
			return electoralAuthoritytListResource;
		}

		final ElectoralAuthorityListResourceAssembly electoralAuthorityListResourceAssembly = new ElectoralAuthorityListResourceAssembly(
				localeService.getCurrentUserLocale(), electoralAuthoritytListResource);

		return electoralAuthorityListResourceAssembly.toResource(electoralAuthorityData);
	}

	/**
	 * Validate update response.
	 *
	 * @param electoralAuthorityData         the electoral authority data
	 * @param electoralAuthorityListResource the electoral authority list resource
	 * @param electionEventId                the election event id
	 */
	private void validateUpdateResponse(final ElectoralAuthorityData electoralAuthorityData,
			final ElectoralAuthorityListResource electoralAuthorityListResource, final String electionEventId) {

		if (!electoralAuthorityData.getErrors().isEmpty()) {
			electoralAuthorityListResource.setErrors(electoralAuthorityData.getErrors());
			return;
		}

		final String returnedElectionEventId = electoralAuthorityData.getElectoralAuthorities().get(0).getElectionEvent().getId();

		final String returnedElectionEventTitle = electoralAuthorityData.getElectoralAuthorities().get(0).getElectionEvent().getTitle();

		if (!isElectionEventIdMatchTheRequested(electionEventId, returnedElectionEventId)) {
			electoralAuthorityListResource.getErrors()
					.add(ResponseError.createError(ELECTORAL_AUTHORITY, "electionEventId", "electoralAuthority.election.event.id.error"));
			LogUtil.error("ballot.election.event.id.error");
		}

		if (!isElectionEventTitleCorrect(electoralAuthorityData, returnedElectionEventTitle)) {
			electoralAuthorityListResource.getErrors()
					.add(ResponseError.createError(ELECTORAL_AUTHORITY, "electionEventTitle", "electoralAuthority.election.event.title.error"));
			LogUtil.error("electoralAuthority.election.event.title.error");
		}
	}

	/**
	 * Validate electoral authorities.
	 *
	 * @param electoralAuthorityPage the electoral authority page
	 * @return the electoral authority page
	 */
	private ElectoralAuthorityPage validateElectoralAuthorities(final ElectoralAuthorityPage electoralAuthorityPage) {

		ElectoralAuthorityPage electAuthorityPage = electoralAuthorityPage;

		if (electAuthorityPage == null || electAuthorityPage.getElectoralAuthorities() == null) {
			electAuthorityPage = new ElectoralAuthorityPage(0, 0L, 0, 0, 0, new ArrayList<ElectoralAuthority>(), "N/A", "N/A");
		}

		return electAuthorityPage;
	}

	/**
	 * Validate get electoral authority response.
	 *
	 * @param electoralAuthorityData         the electoral authority data
	 * @param electoralAuthorityListResource the electoral authority list resource
	 * @return the electoral authority list resource
	 */
	private ElectoralAuthorityListResource validateGetElectoralAuthorityResponse(final ElectoralAuthorityData electoralAuthorityData,
			final ElectoralAuthorityListResource electoralAuthorityListResource) {

		if (!electoralAuthorityData.getErrors().isEmpty()) {
			final List<ResponseError> errors = electoralAuthorityListResource.getErrors();

			for (final ResponseError responseError : electoralAuthorityData.getErrors()) {
				errors.add(responseError);
			}
			return electoralAuthorityListResource;
		} else {
			ElectoralAuthorityListResource electAuthorityListResource = electoralAuthorityListResource;

			final ElectoralAuthorityListResourceAssembly electoralAuthorityListResourceAssembly = new ElectoralAuthorityListResourceAssembly(
					localeService.getCurrentUserLocale(), electAuthorityListResource);
			electAuthorityListResource = electoralAuthorityListResourceAssembly.toResource(electoralAuthorityData);
			return electAuthorityListResource;
		}
	}

	/**
	 * Checks if is election event title correct.
	 *
	 * @param electoralAuthorityData     the electoral authority data
	 * @param returnedElectionEventTitle the returned election event title
	 * @return true, if is election event title correct
	 */
	private boolean isElectionEventTitleCorrect(final ElectoralAuthorityData electoralAuthorityData, final String returnedElectionEventTitle) {
		boolean correct = false;
		if (electoralAuthorityData.getElectionEventTitle() != null && electoralAuthorityData.getElectionEventTitle()
				.equals(returnedElectionEventTitle)) {
			correct = true;
		}
		return correct;
	}

	/**
	 * Checks if is election event id match the requested.
	 *
	 * @param requestedId the requested id
	 * @param returnedId  the returned id
	 * @return true, if is election event id match the requested
	 */
	private boolean isElectionEventIdMatchTheRequested(final String requestedId, final String returnedId) {
		boolean match = false;
		if (requestedId.equals(returnedId)) {
			match = true;
		}
		return match;
	}

	/**
	 * Election event exists.
	 *
	 * @param electionEventId                the election event id
	 * @param electoralAuthorityListResource the electoral authority list resource
	 * @return true, if successful
	 */
	private boolean electionEventExists(final String electionEventId, final ElectoralAuthorityListResource electoralAuthorityListResource) {
		boolean exists = true;

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			electoralAuthorityListResource.setErrors(electionEventData.getErrors());
			LogUtil.error("Invalid election event" + electionEventId);
			exists = false;
		}
		return exists;
	}
}
