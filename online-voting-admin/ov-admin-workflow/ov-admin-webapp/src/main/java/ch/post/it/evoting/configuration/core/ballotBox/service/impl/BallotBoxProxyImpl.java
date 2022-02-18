/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly.BallotBoxListResourceAssembly;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly.BallotBoxListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxProxy;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class BallotBoxProxyImpl.
 */
@Service
public class BallotBoxProxyImpl implements BallotBoxProxy {

	/**
	 * The Constant BALLOTBOX.
	 */
	private static final String BALLOTBOX = "BallotBox";
	/**
	 * The Constant UPDATE.
	 */
	private static final String UPDATE = "update";
	private final ThreadLocal<ElectionEventData> electionEventDataThreadLocal = new ThreadLocal<>();
	private final ThreadLocal<String> electionEventIdThreadLocal = new ThreadLocal<>();
	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The ballot box data validator.
	 */
	@Autowired
	private BallotBoxDataValidator ballotBoxDataValidator;
	/**
	 * The ballot service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;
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
	 * Gets the ballot boxes with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the ballot boxes with pagination
	 */
	@Override
	public BallotBoxListResourceWithPagination getBallotBoxesWithPagination(final String electionEventId, final Status status,
			final BallotBoxType type, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		BallotBoxPage ballotBoxPage = ballotBoxService
				.getBallotBoxes(electionEventId, status, type, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		ballotBoxPage = validateBallotBoxes(ballotBoxPage);

		return new BallotBoxListResourceWithPaginationAssembly(ballotBoxPage, paginationInfo, localeService.getCurrentUserLocale()).toResource();
	}

	/**
	 * Creates the ballot box.
	 *
	 * @param requestData the request data
	 * @return the creates the ballot box response
	 */
	@Override
	@Transactional
	public CreateBallotBoxResponse createBallotBox(final CreateUpdateBallotBoxRequest requestData) {

		CreateBallotBoxResponse createBallotBoxResponse = new CreateBallotBoxResponse();

		final String electionEventId = requestData.getElectionEventId();
		final ElectionEventData electionEventData = getElectionEventData(electionEventId);

		electionEventData.getElectionEvents().get(0).getGracePeriod();

		if (!electionEventData.getErrors().isEmpty()) {
			createBallotBoxResponse.getErrors().add(ResponseError.createError("BallotBox", "N/A", "system.ballotBox.could.not.create"));
			LogUtil.error("Invalid election event with id: " + electionEventId);
			return createBallotBoxResponse;
		}
		final CustomAbstractBindingResult customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		ballotBoxDataValidator.validate(requestData, customAbstractBindingResult, electionEventData);

		if (customAbstractBindingResult.hasFieldErrors()) {
			createBallotBoxResponse.setMessage("Invalid create ballot box request.");
			ErrorResults.buildResponseErrors(createBallotBoxResponse.getErrors(), "ballotBox", customAbstractBindingResult.getFieldErrors());

			LogUtil.error("Invalid create ballot box request.");
		} else {
			createBallotBoxResponse = ballotBoxService.createBallotBox(requestData, localeService.getCurrentUserLocale().toLanguageTag());
		}

		return createBallotBoxResponse;
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballot boxes
	 */
	@Override
	@Transactional
	public BallotBoxListResource getBallotBoxes(final String fieldName, final String fieldValue, final String electionEventId) {

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();

		if (!electionEventExists(electionEventId, ballotBoxListResource)) {
			return ballotBoxListResource;
		}

		final BallotBoxSelectableField ballotBoxSelectableField = BallotBoxSelectableField.getByFieldName(fieldName);

		if (ballotBoxSelectableField == null) {
			final ResponseError error = new ResponseError();
			error.setResource(BALLOTBOX);
			error.setField(fieldName);
			error.setCode("ballotBox.field.not.supported");
			ballotBoxListResource.getErrors().add(error);
			LogUtil.error("ballotBox.field.not.supported");
		} else if ("id".equals(ballotBoxSelectableField.getFieldName())) {
			final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(fieldValue);

			ballotBoxListResource = validateGetBallotBoxesResponse(ballotBoxData, ballotBoxListResource, electionEventId);
		}

		return ballotBoxListResource;
	}

	/**
	 * Update ballot boxes.
	 *
	 * @param requestData     the request data
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballot box list resource
	 */
	@Override
	@Transactional
	public BallotBoxListResource updateBallotBoxes(final CreateUpdateBallotBoxRequest requestData, final String fieldName, final String fieldValue,
			final String electionEventId) {

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();

		requestData.setMode(UPDATE);
		final BallotBoxSelectableField ballotBoxSelectableField = BallotBoxSelectableField.getByFieldName(fieldName);

		if (ballotBoxSelectableField == null) {
			ballotBoxListResource.getErrors().add(ResponseError.createError(BALLOTBOX, fieldName, "ballotBox." + fieldName + ".field.not.supported"));
			LogUtil.error("ballotBox." + fieldName + ".field.not.supported");
		} else if ("id".equals(ballotBoxSelectableField.getFieldName())) {
			ballotBoxListResource = validateAndSendUpdateRequest(requestData, ballotBoxListResource, fieldValue, electionEventId);
		}

		return ballotBoxListResource;
	}

	private ElectionEventData getElectionEventData(final String electionEventId) {
		ElectionEventData electionEventData = electionEventDataThreadLocal.get();
		if (electionEventData == null || electionEventIdThreadLocal.get() == null || !electionEventId.equals(electionEventIdThreadLocal.get())) {
			electionEventData = electionEventService.getElectionEventById(electionEventId);
			electionEventDataThreadLocal.set(electionEventData);
			electionEventIdThreadLocal.set(electionEventId);
		}
		return electionEventData;
	}

	/**
	 * Validate ballot boxes.
	 *
	 * @param ballotBoxPage the ballot box page
	 * @return the ballot box page
	 */
	private BallotBoxPage validateBallotBoxes(final BallotBoxPage ballotBoxPage) {

		BallotBoxPage bBoxPage = ballotBoxPage;

		if (bBoxPage == null || bBoxPage.getBallotBoxes() == null) {
			bBoxPage = new BallotBoxPage(0, 0L, 0, 0, 0, new ArrayList<BallotBox>(), "N/A", "N/A");
		}

		return bBoxPage;
	}

	/**
	 * Validate get ballot boxes response.
	 *
	 * @param ballotBoxData         the ballot box data
	 * @param ballotBoxListResource the ballot box list resource
	 * @param electionEventIdBox    the election event id for ballot box
	 * @return the ballot box list resource
	 */
	private BallotBoxListResource validateGetBallotBoxesResponse(final BallotBoxData ballotBoxData, final BallotBoxListResource ballotBoxListResource,
			final String electionEventIdBox) {

		if (!ballotBoxData.getErrors().isEmpty()) {
			final List<ResponseError> errors = ballotBoxListResource.getErrors();

			for (final ResponseError responseError : ballotBoxData.getErrors()) {
				errors.add(responseError);
			}
			return ballotBoxListResource;
		}

		final String returnedElectionEventId = ballotBoxData.getBallotBoxes().get(0).getElectionEvent().getId();
		BallotBoxListResource bListResource = ballotBoxListResource;

		if (isElectionEventIdMatchTheRequested(electionEventIdBox, returnedElectionEventId)) {
			final BallotBoxListResourceAssembly ballotBoxListResourceAssembly = new BallotBoxListResourceAssembly(localeService.getCurrentUserLocale(),
					ballotBoxListResource);
			bListResource = ballotBoxListResourceAssembly.toResource(ballotBoxData);
		} else {
			bListResource.getErrors().add(ResponseError.createError(BALLOTBOX, "electionEventId", "ballotBox.election.event.id.error"));
			LogUtil.error("ballotBox.election.event.id.error");
		}
		return bListResource;
	}

	/**
	 * Validate and send update request.
	 *
	 * @param requestData           the request data
	 * @param ballotBoxListResource the ballot box list resource
	 * @param ballotBoxId           the ballot box id
	 * @param electionEventId       the election event id
	 * @return the ballot box list resource
	 */
	private BallotBoxListResource validateAndSendUpdateRequest(final CreateUpdateBallotBoxRequest requestData,
			final BallotBoxListResource ballotBoxListResource, final String ballotBoxId, final String electionEventId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		final ElectionEventData electionEventData = getElectionEventData(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			ballotBoxListResource.setErrors(electionEventData.getErrors());
			LogUtil.error("Invalid election event with id: " + electionEventId);
			return ballotBoxListResource;
		}
		requestData.setElectionEventId(electionEventId);

		ballotBoxDataValidator.validateConsideringLocks(requestData, ballotBoxId, customAbstractBindingResult, electionEventData);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(ballotBoxListResource.getErrors(), BALLOTBOX, customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating BallotBox failed...");
		} else {
			final BallotBoxData ballotBoxData = ballotBoxService
					.updateBallotBoxById(requestData, ballotBoxId, localeService.getCurrentUserLocale().toLanguageTag());

			convertUpdateResponse(ballotBoxData, ballotBoxListResource, electionEventId);
		}

		return ballotBoxListResource;
	}

	/**
	 * Convert update response.
	 *
	 * @param ballotBoxData         the ballot box data
	 * @param ballotBoxListResource the ballot box list resource
	 * @param electionEventId       the election event id
	 * @return the ballot box list resource
	 */
	private BallotBoxListResource convertUpdateResponse(final BallotBoxData ballotBoxData, final BallotBoxListResource ballotBoxListResource,
			final String electionEventId) {

		validateUpdateResponse(ballotBoxData, ballotBoxListResource, electionEventId);

		if (!ballotBoxListResource.getErrors().isEmpty()) {
			return ballotBoxListResource;
		}

		final BallotBoxListResourceAssembly ballotBoxListResourceAssembly = new BallotBoxListResourceAssembly(localeService.getCurrentUserLocale(),
				ballotBoxListResource);

		return ballotBoxListResourceAssembly.toResource(ballotBoxData);
	}

	/**
	 * Validate update response.
	 *
	 * @param ballotBoxData         the ballot box data
	 * @param ballotBoxListResource the ballot box list resource
	 * @param electionEventId       the election event id
	 */
	private void validateUpdateResponse(final BallotBoxData ballotBoxData, final BallotBoxListResource ballotBoxListResource,
			final String electionEventId) {

		if (!ballotBoxData.getErrors().isEmpty()) {
			ballotBoxListResource.setErrors(ballotBoxData.getErrors());
			return;
		}

		final String returnedElectionEventId = ballotBoxData.getBallotBoxes().get(0).getElectionEvent().getId();

		final String returnedElectionEventTitle = ballotBoxData.getBallotBoxes().get(0).getElectionEvent().getTitle();

		if (!isElectionEventIdMatchTheRequested(electionEventId, returnedElectionEventId)) {
			ballotBoxListResource.getErrors().add(ResponseError.createError(BALLOTBOX, "electionEventId", "ballotBox.election.event.id.error"));
			LogUtil.error("ballotBox.election.event.id.error");
		}

		if (!isElectionEventTitleCorrect(ballotBoxData, returnedElectionEventTitle)) {
			ballotBoxListResource.getErrors().add(ResponseError.createError(BALLOTBOX, "electionEventTitle", "ballotBox.election.event.title.error"));
			LogUtil.error("ballotBox.election.event.title.error");
		}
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
	 * Checks if is election event title correct.
	 *
	 * @param ballotBoxData              the ballot box data
	 * @param returnedElectionEventTitle the returned election event title
	 * @return true, if is election event title correct
	 */
	private boolean isElectionEventTitleCorrect(final BallotBoxData ballotBoxData, final String returnedElectionEventTitle) {

		boolean correct = false;

		if (ballotBoxData.getElectionEventTitle() != null && ballotBoxData.getElectionEventTitle().equals(returnedElectionEventTitle)) {
			correct = true;
		}

		return correct;
	}

	/**
	 * Election event exists.
	 *
	 * @param electionEventId       the election event id
	 * @param ballotBoxListResource the ballot box list resource
	 * @return true, if successful
	 */
	private boolean electionEventExists(final String electionEventId, final BallotBoxListResource ballotBoxListResource) {
		boolean exists = true;

		final ElectionEventData electionEventData = getElectionEventData(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			ballotBoxListResource.setErrors(electionEventData.getErrors());
			LogUtil.error("Invalid election event with id: " + electionEventId);
			exists = false;
		}
		return exists;
	}
}
