/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestResponse;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.exception.ContestException;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.assembly.ContestListResourceAssembly;
import ch.post.it.evoting.configuration.core.contest.rest.resource.assembly.ContestListResourceWithPaginationAssembly;
import ch.post.it.evoting.configuration.core.contest.service.ContestProxy;
import ch.post.it.evoting.configuration.core.contest.service.ContestRequestBuilder;
import ch.post.it.evoting.configuration.core.contest.util.AttributesUtil;
import ch.post.it.evoting.configuration.core.contest.validator.ContestDataValidator;

/**
 * The Class ContestProxyImpl.
 */
@Service
public class ContestProxyImpl implements ContestProxy {

	/**
	 * The Constant CONTEST.
	 */
	private static final String CONTEST = "Contest";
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
	 * The contest service.
	 */
	@Autowired
	private ContestService contestService;
	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;
	/**
	 * The contest validator.
	 */
	@Autowired
	private ContestDataValidator contestDataValidator;
	/**
	 * The contest list resource assembly.
	 */
	@Autowired
	private ContestListResourceAssembly contestListResourceAssembly;
	/**
	 * The contest request builder
	 */
	@Autowired
	private ContestRequestBuilder contestRequestBuilder;

	/**
	 * Gets the contests with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the contests with pagination
	 */
	@Override
	@Transactional
	public ContestListRESTResourceWithPagination getContestsWithPagination(final String electionEventId, final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetLimitAndSortings(paginationInfo, ErrorResults.createAbstractBindingResult());

		ContestPage contestPage = contestService
				.getContestsForElectionEvent(electionEventId, paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(),
						paginationInfo.getOrderFieldNamesStrArray(), paginationInfo.getOrderDirectionsStrArray());

		contestPage = validateContests(contestPage);

		return new ContestListResourceWithPaginationAssembly(contestPage, paginationInfo, localeService.getCurrentUserLocale()).toResource();
	}

	@Override
	@Transactional
	public ContestListRESTResource getContests(String fieldName, String fieldValue, String electionEventId) {
		ContestListRESTResource contestListResource = new ContestListRESTResource();

		if (!electionEventExists(electionEventId, contestListResource)) {
			return contestListResource;
		}

		ContestSelectableField contestSelectableField = ContestSelectableField.getByFieldName(fieldName);

		if (contestSelectableField == null) {
			contestListResource.getErrors().add(ResponseError.createError(CONTEST, fieldName, "contest.field.not.supported"));
			LogUtil.error("contest.field.not.supported");
		} else if ("id".equals(contestSelectableField.getFieldName())) {
			ContestData contestData = contestService.getContestById(fieldValue);

			contestListResource = validateGetContestResponse(contestData, contestListResource, electionEventId);
		}

		return contestListResource;
	}

	private ContestListRESTResource validateGetContestResponse(final ContestData contestData, ContestListRESTResource contestListResource,
			final String electionEventIdForPrefect) {

		if (!contestData.getErrors().isEmpty()) {
			contestListResource.setErrors(contestData.getErrors());
			return contestListResource;
		}

		String returnedElectionEventId = contestData.getContests().get(0).getElectionEvent().getId();
		ContestListRESTResource cListResourceAssembly = contestListResource;

		if (isElectionEventIdMatchTheRequested(electionEventIdForPrefect, returnedElectionEventId)) {
			cListResourceAssembly = contestListResourceAssembly.toResource(contestData, cListResourceAssembly);
		} else {
			cListResourceAssembly.getErrors().add(ResponseError.createError(CONTEST, "electionEventId", "contest.election.event.id.error"));
			LogUtil.error("contest.election.event.id.error");
		}
		return cListResourceAssembly;
	}

	@Override
	@Transactional
	public CreateContestResponse createContest(CreateUpdateContestRESTRequest requestData) {

		CreateContestResponse createContestResponse = new CreateContestResponse();

		try {
			AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

			contestDataValidator.validate(requestData, customAbstractBindingResult);

			if (customAbstractBindingResult.hasFieldErrors()) {
				createContestResponse.setMessage("Invalid create contest request.");
				ErrorResults.buildResponseErrors(createContestResponse.getErrors(), requestData.getTemplate(),
						customAbstractBindingResult.getFieldErrors());

				LogUtil.error("Invalid create contest request.");

			} else {

				CreateContestRequest createContestRequest = contestRequestBuilder.buildCreate(requestData);
				createContestResponse = contestService.createContest(createContestRequest);
			}
		} catch (ContestException contestException) {
			createContestResponse.setMessage(contestException.getMessage());
			createContestResponse.getErrors().add(ResponseError.createError(CONTEST, "N/A", "contest.create.error"));
			LogUtil.error(contestException, "contest.create.error");
		}

		return createContestResponse;
	}

	/**
	 * Validate contests.
	 *
	 * @param contestPage the contest page
	 * @return the contest page
	 */
	private ContestPage validateContests(ContestPage contestPage) {

		ContestPage cPage = contestPage;

		if (cPage == null || cPage.getContests() == null) {
			cPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
		}

		return cPage;
	}

	private ContestListRESTResource convertUpdateResponse(final ContestData contestData, final ContestListRESTResource contestListResource,
			final String electionEventIdForContest) {

		validateUpdateResponse(contestData, contestListResource, electionEventIdForContest);

		if (!contestListResource.getErrors().isEmpty()) {
			return contestListResource;
		}

		return contestListResourceAssembly.toResource(contestData, contestListResource);
	}

	private void validateUpdateResponse(final ContestData contestData, final ContestListRESTResource contestListResource,
			final String electionEventIdForContest) {

		if (!contestData.getErrors().isEmpty()) {
			contestListResource.setErrors(contestData.getErrors());
			return;
		}

		String returnedElectionEventId = contestData.getContests().get(0).getElectionEvent().getId();

		String returnedElectionEventTitle = contestData.getContests().get(0).getElectionEvent().getTitle();

		if (!isElectionEventIdMatchTheRequested(electionEventIdForContest, returnedElectionEventId)) {
			contestListResource.getErrors().add(ResponseError.createError(CONTEST, "electionEventId", "contest.election.event.id.error"));
			LogUtil.error("contest.election.event.id.error");
		}

		if (!isElectionEventTitleCorrect(contestData, returnedElectionEventTitle)) {
			contestListResource.getErrors().add(ResponseError.createError(CONTEST, "electionEventTitle", "contest.election.event.title.error"));
			LogUtil.error("contest.election.event.title.error");
		}
	}

	/**
	 * Checks if is election event title correct.
	 *
	 * @param contestData                the contest data
	 * @param returnedElectionEventTitle the returned election event title
	 * @return true, if is election event title correct
	 */
	private boolean isElectionEventTitleCorrect(final ContestData contestData, final String returnedElectionEventTitle) {
		boolean correct = false;
		if (contestData.getElectionEventTitle() != null && contestData.getElectionEventTitle().equals(returnedElectionEventTitle)) {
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

	private boolean electionEventExists(final String electionEventId, final ContestListRESTResource contestListResource) {
		boolean exists = true;

		ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			contestListResource.setErrors(electionEventData.getErrors());
			LogUtil.error("Invalid election event" + electionEventId);
			exists = false;
		}
		return exists;
	}

	@Override
	@Transactional
	public ContestListRESTResource updateContests(CreateUpdateContestRESTRequest requestData, String fieldName, String fieldValue,
			String electionEventId) {
		ContestListRESTResource contestListResource = new ContestListRESTResource();

		requestData.setMode(UPDATE);
		ContestSelectableField contestSelectableField = ContestSelectableField.getByFieldName(fieldName);

		if (contestSelectableField == null) {
			contestListResource.getErrors().add(ResponseError.createError(CONTEST, fieldName, "contest." + fieldName + ".field.not.supported"));
			LogUtil.error("contest." + fieldName + ".field.not.supported");
		} else if ("id".equals(contestSelectableField.getFieldName())) {
			requestData.setContestId(fieldValue);
			contestListResource = validateAndSendUpdateRequest(requestData, contestListResource, fieldValue, electionEventId);
		}

		return contestListResource;
	}

	private ContestListRESTResource validateAndSendUpdateRequest(final CreateUpdateContestRESTRequest requestData,
			final ContestListRESTResource contestListResource, final String contestId, final String electionEventId) {

		AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		if (!electionEventExists(electionEventId, contestListResource)) {
			return contestListResource;
		}

		requestData.setElectionEventId(electionEventId);
		contestDataValidator.validateConsideringLocks(requestData, contestId, customAbstractBindingResult);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(contestListResource.getErrors(), CONTEST, customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating Contest failed...");
		} else {

			ContestData contestData = contestService.getContestToUpdate(requestData.getElectionEventId(), contestId);

			if (contestData.getErrors().isEmpty()) {

				Contest existingContest = contestData.getContests().get(0);

				UpdateContestRequest updateContestRequest = contestRequestBuilder.buildUpdate(requestData, contestId);

				Set<Attribute> attributesToRemove = getOrphanAttributes(existingContest, updateContestRequest);

				Set<ExtraDataTypeValue> extraDataTypeValues = getOrphanExtraDataTypes(existingContest, updateContestRequest);
				contestService.buildAndSaveContest(updateContestRequest, existingContest);

				contestService.deleteOrphanAttributes(attributesToRemove);

				contestService.deleteOrphanExtraDataTypes(extraDataTypeValues);
			}

			convertUpdateResponse(contestData, contestListResource, electionEventId);
		}
		return contestListResource;
	}

	@Override
	@Transactional
	public ContestListRESTResource updateContestTranslations(CreateUpdateContestRESTRequest requestData, String fieldName, String fieldValue,
			String electionEventId) {
		ContestListRESTResource contestListResource = new ContestListRESTResource();

		requestData.setMode(UPDATE);
		ContestSelectableField contestSelectableField = ContestSelectableField.getByFieldName(fieldName);

		if (contestSelectableField == null) {
			contestListResource.getErrors().add(ResponseError.createError(CONTEST, fieldName, "contest." + fieldName + ".field.not.supported"));
			LogUtil.error("contest." + fieldName + ".field.not.supported");
		} else if ("id".equals(contestSelectableField.getFieldName())) {
			requestData.setContestId(fieldValue);
			contestListResource = validateAndSendUpdateTranslations(requestData, contestListResource, fieldValue, electionEventId);
		}

		return contestListResource;
	}

	private ContestListRESTResource validateAndSendUpdateTranslations(final CreateUpdateContestRESTRequest requestData,
			final ContestListRESTResource contestListResource, final String contestId, final String electionEventId) {

		if (!electionEventExists(electionEventId, contestListResource)) {
			return contestListResource;
		}
		AbstractBindingResult customAbstractBindingResult = getValidationConsideringLocks(requestData, contestId, electionEventId);

		if (customAbstractBindingResult.hasFieldErrors()) {
			ErrorResults.buildResponseErrors(contestListResource.getErrors(), CONTEST, customAbstractBindingResult.getFieldErrors());
			LogUtil.error("Updating Contest failed...");
		} else {
			UpdateContestRequest updateVotationRequest = contestRequestBuilder.buildUpdateTranslations(requestData, contestId);

			ContestData contestData = contestService.updateContestTranslationsById(updateVotationRequest, contestId);

			convertUpdateResponse(contestData, contestListResource, electionEventId);
		}
		return contestListResource;
	}

	private Set<Attribute> getOrphanAttributes(final Contest existingContest, final UpdateContestRequest updateContestRequest) {

		Set<Attribute> updatedAttributes = new HashSet<>();

		Set<Question> questions = updateContestRequest.getQuestions();

		for (Question question : questions) {
			updatedAttributes.add(question.getWriteInAttribute());
			updatedAttributes.add(question.getAttribute());
			updatedAttributes.add(question.getBlankAttribute());
		}

		Set<Attribute> attributesToUpdate = AttributesUtil.getAttributesAndTheirChildren(updateContestRequest.getAttributes());

		updatedAttributes.addAll(attributesToUpdate);

		Set<Attribute> contestAttributes = existingContest.getAttributes();

		Set<Attribute> orphanAttributes = new HashSet<>(contestAttributes);
		orphanAttributes.removeAll(updatedAttributes);

		return orphanAttributes;
	}

	private Set<ExtraDataTypeValue> getOrphanExtraDataTypes(final Contest existingContest, final UpdateContestRequest updateContestRequest) {

		Set<ExtraDataTypeValue> existingExtraDataTypeValues = existingContest.getExtraDataTypeValues();

		Set<ExtraDataTypeValue> orphanExtraDataTypes = new HashSet<>(existingExtraDataTypeValues);
		orphanExtraDataTypes.removeAll(updateContestRequest.getExtraDataTypeValues());

		return orphanExtraDataTypes;
	}

	private AbstractBindingResult getValidationConsideringLocks(CreateUpdateContestRESTRequest requestData, String contestId,
			String electionEventId) {
		AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();
		requestData.setElectionEventId(electionEventId);
		contestDataValidator.validateConsideringLocks(requestData, contestId, customAbstractBindingResult);
		return customAbstractBindingResult;
	}
}
