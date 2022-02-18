/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly.BallotListResourceAssembly;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly.BallotListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.ballot.service.BallotProxy;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class BallotProxyImpl.
 */
@Service
public class BallotProxyImpl implements BallotProxy {

	/**
	 * The Constant BALLOT.
	 */
	private static final String BALLOT = "Ballot";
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
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;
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
	 * The ballot data validator.
	 */
	@Autowired
	private BallotDataValidator ballotDataValidator;

	/**
	 * Gets the ballots with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the ballots with pagination
	 */
	@Override
	public BallotListResourceWithPagination getBallotsWithPagination(final String electionEventId, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		BallotPage ballotPage = ballotService.getBallots(electionEventId, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
				paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		ballotPage = validateBallots(ballotPage);

		return new BallotListResourceWithPaginationAssembly(ballotPage, paginationInfo, localeService.getCurrentUserLocale()).toResource();
	}

	/**
	 * Creates the ballot.
	 *
	 * @param requestData the request data
	 * @return the creates the ballot response
	 */
	@Override
	@Transactional
	public CreateBallotResponse createBallot(final CreateUpdateBallotRequest requestData) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		CreateBallotResponse createBallotResponse = new CreateBallotResponse();

		ballotDataValidator.validate(requestData, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			LogUtil.error("Invalid create ballot request.");
			createBallotResponse.setMessage("Invalid create ballot request.");
			ErrorResults.buildResponseErrors(createBallotResponse.getErrors(), "ballot", customAbstractBindingResult.getFieldErrors());
		} else {
			createBallotResponse = ballotService.createBallot(requestData);
		}

		return createBallotResponse;
	}

	/**
	 * Update ballots.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the ballot list resource
	 */
	@Override
	@Transactional
	public BallotListResource updateBallots(final CreateUpdateBallotRequest requestData, final String fieldName, final String fieldValue) {

		BallotListResource ballotListResource = new BallotListResource();

		requestData.setMode(UPDATE);
		final BallotSelectableField ballotSelectableField = BallotSelectableField.getByFieldName(fieldName);

		if (ballotSelectableField == null) {
			ballotListResource.getErrors().add(ResponseError.createError(BALLOT, fieldName, "ballot." + fieldName + ".field.not.supported"));
			LogUtil.error("ballot." + fieldName + ".field.not.supported");
		} else if ("id".equals(ballotSelectableField.getFieldName())) {
			ballotListResource = validateAndSendUpdateRequest(requestData, ballotListResource, fieldValue, requestData.getElectionEventId());
		}

		return ballotListResource;
	}

	/**
	 * Gets the ballots.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballots
	 */
	@Override
	@Transactional
	public BallotListResource getBallots(final String fieldName, final String fieldValue, final String electionEventId) {

		BallotListResource ballotListResource = new BallotListResource();

		if (!electionEventExists(electionEventId, ballotListResource)) {
			return ballotListResource;
		}

		final BallotSelectableField ballotSelectableField = BallotSelectableField.getByFieldName(fieldName);

		if (ballotSelectableField == null) {
			final ResponseError error = new ResponseError();
			error.setResource(BALLOT);
			error.setField(fieldName);
			error.setCode("ballot.field.not.supported");

			LogUtil.error("ballot.field.not.supported");

			ballotListResource.getErrors().add(error);
		} else if ("id".equals(ballotSelectableField.getFieldName())) {
			final BallotData ballotData = ballotService.getBallotById(fieldValue);

			ballotListResource = validateGetBallotsResponse(ballotData, ballotListResource, electionEventId);
		}

		return ballotListResource;
	}

	/**
	 * Validate and send update request.
	 *
	 * @param requestData        the request data
	 * @param ballotListResource the ballot list resource
	 * @param ballotId           the ballot id
	 * @param electionEventId    the election event id
	 * @return the ballot list resource
	 */
	private BallotListResource validateAndSendUpdateRequest(final CreateUpdateBallotRequest requestData, final BallotListResource ballotListResource,
			final String ballotId, final String electionEventId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		if (!electionEventExists(electionEventId, ballotListResource)) {
			return ballotListResource;
		}

		requestData.setElectionEventId(electionEventId);
		ballotDataValidator.validateConsideringLocks(requestData, ballotId, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(ballotListResource.getErrors(), BALLOT, customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating Ballot has errors");
		} else {

			final BallotData ballotData = ballotService.updateBallotById(requestData, ballotId);

			convertUpdateResponse(ballotData, ballotListResource, electionEventId);

		}
		return ballotListResource;
	}

	/**
	 * Convert update response.
	 *
	 * @param ballotData               the ballot data
	 * @param ballotListResource       the ballot list resource
	 * @param electionEventIdForBallot the election event id for ballot
	 * @return the ballot list resource
	 */
	private BallotListResource convertUpdateResponse(final BallotData ballotData, final BallotListResource ballotListResource,
			final String electionEventIdForBallot) {

		validateUpdateResponse(ballotData, ballotListResource, electionEventIdForBallot);

		if (!ballotListResource.getErrors().isEmpty()) {
			return ballotListResource;
		}

		final BallotListResourceAssembly ballotListResourceAssembly = new BallotListResourceAssembly(localeService.getCurrentUserLocale(),
				ballotListResource);

		return ballotListResourceAssembly.toResource(ballotData);
	}

	/**
	 * Validate update response.
	 *
	 * @param ballotData               the ballot data
	 * @param ballotListResource       the ballot list resource
	 * @param electionEventIdForBallot the election event id for ballot
	 */
	private void validateUpdateResponse(final BallotData ballotData, final BallotListResource ballotListResource,
			final String electionEventIdForBallot) {

		if (!ballotData.getErrors().isEmpty()) {
			ballotListResource.setErrors(ballotData.getErrors());
			return;
		}

		final String returnedElectionEventId = ballotData.getBallots().get(0).getElectionEvent().getId();

		final String returnedElectionEventTitle = ballotData.getBallots().get(0).getElectionEvent().getTitle();

		if (!isElectionEventIdMatchTheRequested(electionEventIdForBallot, returnedElectionEventId)) {
			ballotListResource.getErrors().add(ResponseError.createError(BALLOT, "electionEventId", "ballot.election.event.id.error"));
			LogUtil.error("ballot.election.event.id.error");
		}

		if (!isElectionEventTitleCorrect(ballotData, returnedElectionEventTitle)) {
			ballotListResource.getErrors().add(ResponseError.createError(BALLOT, "electionEventTitle", "ballot.election.event.title.error"));
			LogUtil.error("ballot.election.event.title.error");
		}
	}

	/**
	 * Checks if is election event title correct.
	 *
	 * @param ballotData                 the ballot data
	 * @param returnedElectionEventTitle the returned election event title
	 * @return true, if is election event title correct
	 */
	private boolean isElectionEventTitleCorrect(final BallotData ballotData, final String returnedElectionEventTitle) {
		boolean correct = false;
		if (ballotData.getElectionEventTitle() != null && ballotData.getElectionEventTitle().equals(returnedElectionEventTitle)) {
			correct = true;
		}
		return correct;
	}

	/**
	 * Validate ballots.
	 *
	 * @param ballotPage the ballot page
	 * @return the ballot page
	 */
	private BallotPage validateBallots(final BallotPage ballotPage) {

		BallotPage bPage = ballotPage;

		if (bPage == null || ballotPage.getBallots() == null) {
			bPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");
		}

		return bPage;
	}

	/**
	 * Validate get ballots response.
	 *
	 * @param ballotData               the ballot data
	 * @param ballotListResource       the ballot list resource
	 * @param electionEventIdForBallot the election event id for ballot
	 * @return the ballot list resource
	 */
	private BallotListResource validateGetBallotsResponse(final BallotData ballotData, final BallotListResource ballotListResource,
			final String electionEventIdForBallot) {

		if (!ballotData.getErrors().isEmpty()) {
			final List<ResponseError> errors = ballotListResource.getErrors();

			for (final ResponseError responseError : ballotData.getErrors()) {
				errors.add(responseError);
			}
			return ballotListResource;
		}

		final String returnedElectionEventId = ballotData.getBallots().get(0).getElectionEvent().getId();
		BallotListResource bListResource = ballotListResource;

		if (isElectionEventIdMatchTheRequested(electionEventIdForBallot, returnedElectionEventId)) {
			final BallotListResourceAssembly ballotListResourceAssembly = new BallotListResourceAssembly(localeService.getCurrentUserLocale(),
					bListResource);
			bListResource = ballotListResourceAssembly.toResource(ballotData);
		} else {
			bListResource.getErrors().add(ResponseError.createError(BALLOT, "electionEventId", "ballot.election.event.id.error"));
			LogUtil.error("ballot.election.event.id.error");
		}
		return bListResource;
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
	 * @param electionEventId    the election event id
	 * @param ballotListResource the ballot list resource
	 * @return true, if successful
	 */
	private boolean electionEventExists(final String electionEventId, final BallotListResource ballotListResource) {
		boolean exists = true;

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			ballotListResource.setErrors(electionEventData.getErrors());
			LogUtil.error("Invalid election event" + electionEventId);
			exists = false;
		}
		return exists;
	}
}
