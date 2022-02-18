/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.assembly.VotingCardSetListResourceAssembly;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.assembly.VotingCardSetListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetProxy;

/**
 * The Class VotingCardSetProxyImpl.
 */
@Service
public class VotingCardSetProxyImpl implements VotingCardSetProxy {

	/**
	 * The Constant VOTING_CARD_SET.
	 */
	private static final String VOTING_CARD_SET = "VotingCardSet";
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
	 * The voting card set service.
	 */
	@Autowired
	private VotingCardSetService votingCardSetService;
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
	 * The voting card set data validator.
	 */
	@Autowired
	private VotingCardSetDataValidator votingCardSetDataValidator;

	/**
	 * Gets the voting card sets with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the voting card sets with pagination
	 */
	@Override
	public VotingCardSetListResourceWithPagination getVotingCardSetsWithPagination(final String electionEventId,
			final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		VotingCardSetPage votingCardSetPage = votingCardSetService
				.getVotingCardSets(electionEventId, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		votingCardSetPage = validateVotingCardSets(votingCardSetPage);

		return new VotingCardSetListResourceWithPaginationAssembly(votingCardSetPage, paginationInfo, localeService.getCurrentUserLocale())
				.toResource();
	}

	/**
	 * Creates the voting card set.
	 *
	 * @param requestData the request data
	 * @return the creates the voting card set response
	 */
	@Override
	public CreateVotingCardSetResponse createVotingCardSet(final CreateUpdateVotingCardSetRequest requestData) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		CreateVotingCardSetResponse createVotingCardSetResponse = new CreateVotingCardSetResponse();

		votingCardSetDataValidator.validate(requestData, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			createVotingCardSetResponse.setMessage("Invalid create voting card set request.");
			ErrorResults.buildResponseErrors(createVotingCardSetResponse.getErrors(), "votingCardSet", customAbstractBindingResult.getFieldErrors());

			LogUtil.error("Invalid create voting card set request.");
		} else {
			createVotingCardSetResponse = votingCardSetService.createVotingCardSet(requestData);
		}

		return createVotingCardSetResponse;
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the voting card sets
	 */
	@Override
	public VotingCardSetListResource getVotingCardSets(final String fieldName, final String fieldValue, final String electionEventId) {

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();

		if (!electionEventExists(electionEventId, votingCardSetListResource)) {
			return votingCardSetListResource;
		}

		final VotingCardSetSelectableField votingCardSetSelectableField = VotingCardSetSelectableField.getByFieldName(fieldName);

		if (votingCardSetSelectableField == null) {
			final ResponseError error = new ResponseError();
			error.setResource(VOTING_CARD_SET);
			error.setField(fieldName);
			error.setCode("votingCardSet.field.not.supported");
			votingCardSetListResource.getErrors().add(error);
			LogUtil.error("votingCardSet.field.not.supported");
		} else if ("id".equals(votingCardSetSelectableField.getFieldName())) {
			final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(fieldValue);
			votingCardSetListResource = validateGetVotingCardSetsResponse(votingCardSetData, votingCardSetListResource, electionEventId);
		}

		return votingCardSetListResource;
	}

	/**
	 * Update voting card sets.
	 *
	 * @param requestData     the request data
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the voting card set list resource
	 */
	@Override
	@Transactional
	public VotingCardSetListResource updateVotingCardSets(final CreateUpdateVotingCardSetRequest requestData, final String fieldName,
			final String fieldValue, final String electionEventId) {

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();

		requestData.setMode(UPDATE);
		final VotingCardSetSelectableField votingCardSetSelectableField = VotingCardSetSelectableField.getByFieldName(fieldName);

		if (votingCardSetSelectableField == null) {
			votingCardSetListResource.getErrors()
					.add(ResponseError.createError(VOTING_CARD_SET, fieldName, "votingCardSet." + fieldName + ".field.not.supported"));
			LogUtil.error("votingCardSet." + fieldName + ".field.not.supported");
		} else if ("id".equals(votingCardSetSelectableField.getFieldName())) {
			votingCardSetListResource = validateAndSendUpdateRequest(requestData, votingCardSetListResource, fieldValue, electionEventId);
		}

		return votingCardSetListResource;
	}

	/**
	 * Validate get voting card sets response.
	 *
	 * @param votingCardSetData         the voting card set data
	 * @param votingCardSetListResource the voting card set list resource
	 * @param electionEventId           the election event id
	 * @return the voting card set list resource
	 */
	private VotingCardSetListResource validateGetVotingCardSetsResponse(final VotingCardSetData votingCardSetData,
			final VotingCardSetListResource votingCardSetListResource, final String electionEventId) {

		if (!votingCardSetData.getErrors().isEmpty()) {
			final List<ResponseError> errors = votingCardSetListResource.getErrors();

			for (final ResponseError responseError : votingCardSetData.getErrors()) {
				errors.add(responseError);
			}
			return votingCardSetListResource;
		}

		VotingCardSetListResource vCardSetListResource = votingCardSetListResource;
		final String returnedElectionEventId = votingCardSetData.getVotingCardSets().get(0).getElectionEvent().getId();

		if (isElectionEventIdMatchTheRequested(electionEventId, returnedElectionEventId)) {
			final VotingCardSetListResourceAssembly VotingCardSetListResourceAssembly = new VotingCardSetListResourceAssembly(
					localeService.getCurrentUserLocale(), vCardSetListResource);
			vCardSetListResource = VotingCardSetListResourceAssembly.toResource(votingCardSetData);
		} else {
			vCardSetListResource.getErrors()
					.add(ResponseError.createError(VOTING_CARD_SET, "electionEventId", "votingCardSet.election.event.id.error"));
			LogUtil.error("votingCardSet.election.event.id.error");
		}
		return vCardSetListResource;
	}

	/**
	 * Validate voting card sets.
	 *
	 * @param votingCardSetPage the voting card set page
	 * @return the voting card set page
	 */
	private VotingCardSetPage validateVotingCardSets(final VotingCardSetPage votingCardSetPage) {

		VotingCardSetPage vCardSetPage = votingCardSetPage;
		if (vCardSetPage == null || vCardSetPage.getVotingCardSets() == null) {
			vCardSetPage = new VotingCardSetPage(0, 0L, 0, 0, 0, new ArrayList<VotingCardSet>(), "N/A", "N/A");
		}

		return vCardSetPage;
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
	 * Validate and send update request.
	 *
	 * @param requestData               the request data
	 * @param votingCardSetListResource the voting card set list resource
	 * @param votingCardSetId           the voting card set id
	 * @param electionEventId           the election event id
	 * @return the voting card set list resource
	 */
	private VotingCardSetListResource validateAndSendUpdateRequest(final CreateUpdateVotingCardSetRequest requestData,
			final VotingCardSetListResource votingCardSetListResource, final String votingCardSetId, final String electionEventId) {

		final AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		if (!electionEventExists(electionEventId, votingCardSetListResource)) {
			return votingCardSetListResource;
		}

		requestData.setElectionEventId(electionEventId);

		votingCardSetDataValidator.validateConsideringLocks(requestData, votingCardSetId, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(votingCardSetListResource.getErrors(), VOTING_CARD_SET, customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating voting card set failed...");
		} else {
			final VotingCardSetData votingCardSetData = votingCardSetService.updateVotingCardSetById(requestData, votingCardSetId);

			convertUpdateResponse(votingCardSetData, votingCardSetListResource, electionEventId);
		}

		return votingCardSetListResource;
	}

	/**
	 * Convert update response.
	 *
	 * @param votingCardSetData         the voting card set data
	 * @param votingCardSetListResource the voting card set list resource
	 * @param electionEventId           the election event id
	 * @return the voting card set list resource
	 */
	private VotingCardSetListResource convertUpdateResponse(final VotingCardSetData votingCardSetData,
			final VotingCardSetListResource votingCardSetListResource, final String electionEventId) {

		validateUpdateResponse(votingCardSetData, votingCardSetListResource, electionEventId);

		if (!votingCardSetListResource.getErrors().isEmpty()) {
			return votingCardSetListResource;
		}

		final VotingCardSetListResourceAssembly votingCardSetListResourceAssembly = new VotingCardSetListResourceAssembly(
				localeService.getCurrentUserLocale(), votingCardSetListResource);

		return votingCardSetListResourceAssembly.toResource(votingCardSetData);
	}

	/**
	 * Validate update response.
	 *
	 * @param votingCardSetData         the voting card set data
	 * @param votingCardSetListResource the voting card set list resource
	 * @param electionEventId           the election event id
	 */
	private void validateUpdateResponse(final VotingCardSetData votingCardSetData, final VotingCardSetListResource votingCardSetListResource,
			final String electionEventId) {

		if (!votingCardSetData.getErrors().isEmpty()) {
			votingCardSetListResource.setErrors(votingCardSetData.getErrors());
			return;
		}

		final String returnedElectionEventId = votingCardSetData.getVotingCardSets().get(0).getElectionEvent().getId();

		final String returnedElectionEventTitle = votingCardSetData.getVotingCardSets().get(0).getElectionEvent().getTitle();

		if (!isElectionEventIdMatchTheRequested(electionEventId, returnedElectionEventId)) {
			votingCardSetListResource.getErrors()
					.add(ResponseError.createError(VOTING_CARD_SET, "electionEventId", "votingCardSet.election.event.id.error"));
			LogUtil.error("votingCardSet.election.event.id.error");
		}

		if (!isElectionEventTitleCorrect(votingCardSetData, returnedElectionEventTitle)) {
			votingCardSetListResource.getErrors()
					.add(ResponseError.createError(VOTING_CARD_SET, "electionEventTitle", "votingCardSet.election.event.title.error"));
			LogUtil.error("votingCardSet.election.event.title.error");
		}
	}

	/**
	 * Checks if is election event title correct.
	 *
	 * @param votingCardSetData          the voting card set data
	 * @param returnedElectionEventTitle the returned election event title
	 * @return true, if is election event title correct
	 */
	private boolean isElectionEventTitleCorrect(final VotingCardSetData votingCardSetData, final String returnedElectionEventTitle) {

		boolean correct = false;

		if (votingCardSetData.getElectionEventTitle() != null && votingCardSetData.getElectionEventTitle().equals(returnedElectionEventTitle)) {
			correct = true;
		}

		return correct;
	}

	/**
	 * Election event exists.
	 *
	 * @param electionEventId           the election event id
	 * @param votingCardSetListResource the voting card set list resource
	 * @return true, if successful
	 */
	private boolean electionEventExists(final String electionEventId, final VotingCardSetListResource votingCardSetListResource) {
		boolean exists = true;

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			votingCardSetListResource.setErrors(electionEventData.getErrors());
			LogUtil.error("Invalid election event" + electionEventId);
			exists = false;
		}
		return exists;
	}
}
