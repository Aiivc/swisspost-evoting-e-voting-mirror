/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.DefaultDataService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest.MODE_TYPE;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly.ElectionEventListResourceAssembly;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly.ElectionEventListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;

/**
 * The Class ElectionProxyImpl.
 */
@Service
public class ElectionEventProxyImpl implements ElectionEventProxy {

	/**
	 * The Constant ELECTION_EVENT.
	 */
	private static final String ELECTION_EVENT = "ElectionEvent";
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
	 * The create election event request validator.
	 */
	@Autowired
	private ElectionEventDataValidator electionEventDataValidator;
	/**
	 * The election event overview validator.
	 */
	@Autowired
	private ElectionEventOverviewValidator electionEventOverviewValidator;
	/**
	 * The get election event validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The default data service.
	 */
	@Autowired
	private DefaultDataService defaultDataService;
	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Gets the election events with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the election events with pagination
	 */
	@Override
	public ElectionEventListResourceWithPagination getElectionEventsWithPagination(final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		ElectionEventPage electionEventsPage = electionEventService
				.getElectionEvents(paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(), paginationInfo.getOrderFieldNamesStrArray(),
						paginationInfo.getOrderDirectionsStrArray());

		electionEventsPage = validateElectionEvents(electionEventsPage);

		return new ElectionEventListResourceWithPaginationAssembly(electionEventsPage, paginationInfo, localeService.getCurrentUserLocale())
				.toResource();
	}

	/**
	 * Creates the election event.
	 *
	 * @param requestData the request data
	 * @return the creates the election event response
	 */
	@Override
	@Transactional
	public CreateElectionEventResponse createElectionEvent(final CreateUpdateElectionEventRequest requestData) {

		final CustomAbstractBindingResult customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();

		electionEventDataValidator.validate(requestData, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			createElectionEventResponse.setMessage("Invalid create election event request.");

			ErrorResults.buildResponseErrors(createElectionEventResponse.getErrors(), ELECTION_EVENT, customAbstractBindingResult.getFieldErrors());

			LogUtil.error("Invalid create election event request.");
		} else {
			createElectionEventResponse = electionEventService.createElectionEvent(requestData, localeService.getCurrentUserLocale().toLanguageTag());

			final GeneralSettingsData generalSettingsData = generalSettingsService.getGeneralSettings();

			if (createElectionEventResponse.getErrors().isEmpty() && !requestData.isSkipDefaultDataCreationSet()) {

				if (generalSettingsData.getGeneralSettings().isUseDefaultData()) {
					defaultDataService.createDefaultDataForElectionEvent(createElectionEventResponse.getId());
				}
			}
		}
		return createElectionEventResponse;
	}

	/**
	 * Creates the election event.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the creates the election event response
	 */
	@Override
	@Transactional
	public ElectionEventListResource updateElectionEvents(final CreateUpdateElectionEventRequest requestData, final String fieldName,
			final String fieldValue) {

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();

		requestData.setMode(MODE_TYPE.UPDATE);

		final ElectionEventSelectableField electionEventSelectableField = ElectionEventSelectableField.getByFieldName(fieldName);

		if (electionEventSelectableField == null) {
			electionEventListResource.getErrors().add(ResponseError.createError(ELECTION_EVENT, fieldName, "election.event.id.field.not.supported"));

			LogUtil.error("election.event.id.field.not.supported");
		} else if ("id".equals(electionEventSelectableField.getFieldName())) {
			electionEventListResource = validateAndSendUpdateRequest(requestData, electionEventListResource, fieldValue);
		}

		return electionEventListResource;
	}

	/**
	 * Gets the election events.
	 *
	 * @param fieldName  the field name
	 * @param fieldValue the field value
	 * @return the election event
	 */
	@Override
	public ElectionEventListResource getElectionEvents(final String fieldName, final String fieldValue) {

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();

		final ElectionEventSelectableField electionEventSelectableField = ElectionEventSelectableField.getByFieldName(fieldName);

		if (electionEventSelectableField == null) {
			final ResponseError error = new ResponseError();
			error.setResource(ELECTION_EVENT);
			error.setField(fieldName);
			error.setCode("election.event.id.field.not.supported");
			electionEventListResource.getErrors().add(error);

			LogUtil.error("election.event.id.field.not.supported");

		} else if ("id".equals(electionEventSelectableField.getFieldName())) {
			final ElectionEventData electionEventData = electionEventService.getElectionEventById(fieldValue);

			final ElectionEventListResourceAssembly electionEventResourceAssembly = new ElectionEventListResourceAssembly(
					localeService.getCurrentUserLocale());

			electionEventListResource = electionEventResourceAssembly.toResource(electionEventData);
		}

		return electionEventListResource;
	}

	/**
	 * Gets the election event overview.
	 *
	 * @param electionEventId the election event id
	 * @return the election event overview
	 */
	@Override
	public ElectionEventOverview getElectionEventOverview(final String electionEventId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		final ElectionEventOverview electionEventOverview = electionEventService.getElectionEventOverview(electionEventId);

		electionEventOverviewValidator.validate(electionEventOverview, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			electionEventOverview.setMessage("Invalid election event counters request.");

			LogUtil.error("Invalid election event counters request.");

			ErrorResults
					.buildResponseErrors(electionEventOverview.getErrors(), "ElectionEventCounters", customAbstractBindingResult.getFieldErrors());
		}

		return electionEventOverview;
	}

	/**
	 * Validate election events.
	 *
	 * @param electionEventsPage the election events page
	 * @return the election event page
	 */
	private ElectionEventPage validateElectionEvents(final ElectionEventPage electionEventsPage) {

		ElectionEventPage elecEventsPage = electionEventsPage;

		if (elecEventsPage == null || elecEventsPage.getElectionEvents() == null) {
			elecEventsPage = new ElectionEventPage(0, 0, 0L, 0, 0, new ArrayList<ElectionEvent>());
		}

		return elecEventsPage;
	}

	/**
	 * Validate and send update request.
	 *
	 * @param requestData               the request data
	 * @param electionEventListResource the election event list resource
	 * @param electionEventId           the election event id
	 * @return the election event list resource
	 */
	private ElectionEventListResource validateAndSendUpdateRequest(final CreateUpdateElectionEventRequest requestData,
			final ElectionEventListResource electionEventListResource, final String electionEventId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		electionEventDataValidator.validateConsideringLocks(requestData, electionEventId, customAbstractBindingResult);

		ElectionEventListResource electEventListResource = electionEventListResource;

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(electEventListResource.getErrors(), ELECTION_EVENT, customAbstractBindingResult.getFieldErrors());

			LogUtil.error("Invalid election event counters request.");
		} else {

			final ElectionEventData electionEventData = electionEventService
					.updateElectionEventById(requestData, electionEventId, localeService.getCurrentUserLocale().toLanguageTag());

			final ElectionEventListResourceAssembly electionEventResourceAssembly = new ElectionEventListResourceAssembly(
					localeService.getCurrentUserLocale());

			electEventListResource = electionEventResourceAssembly.toResource(electionEventData);
		}
		return electEventListResource;
	}
}
