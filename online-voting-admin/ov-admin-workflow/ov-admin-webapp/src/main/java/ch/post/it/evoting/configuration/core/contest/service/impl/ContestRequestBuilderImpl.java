/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.service.ContestRequestBuilder;
import ch.post.it.evoting.configuration.core.contest.service.ContestTranslationBuilder;
import ch.post.it.evoting.configuration.core.contest.transformer.AttributesTransformer;
import ch.post.it.evoting.configuration.core.contest.transformer.ExtraDataTypesTransformer;
import ch.post.it.evoting.configuration.core.contest.transformer.QuestionsTransformer;

/**
 * The Class ContestRequestBuilderImpl.
 */
@Component
public class ContestRequestBuilderImpl implements ContestRequestBuilder {

	public static final int FIRST = 0;

	@Autowired
	private ContestService contestService;

	@Autowired
	private AttributesTransformer attributesTransformer;

	@Autowired
	private QuestionsTransformer questionsTransformer;

	@Autowired
	private ExtraDataTypesTransformer extraDataTypesTransformer;

	@Autowired
	private ContestTranslationBuilder contestTranslationBuilder;

	/**
	 * Builds the <code>CreateContestRequest</code> instance populated with its related db entities.
	 *
	 * @param requestData the request data.
	 * @return the creates the contest request
	 */
	@Override
	public CreateContestRequest buildCreate(final CreateUpdateContestRESTRequest requestData) {

		final CreateContestRequest createContestRequest = new CreateContestRequest();

		createContestRequest.setTitle(requestData.getTitle());
		createContestRequest.setAlias(requestData.getAlias());
		createContestRequest.setDescription(requestData.getDescription());
		createContestRequest.setExplanationText(requestData.getExplanationText());
		createContestRequest.setElectionEventId(requestData.getElectionEventId());
		createContestRequest.setTemplate(requestData.getTemplate());
		createContestRequest.setFullBlank(requestData.getFullBlank());

		final Set<ExtraDataTypeValue> extraDataTypeValues = extraDataTypesTransformer
				.fromExtraDataTypesToExtraDataTypeValues(requestData.getExtraDataTypes());

		final Set<Attribute> attributes = attributesTransformer.fromAttributesDataToAttributes(requestData.getAttributes(), extraDataTypeValues);

		final Set<Question> questions = questionsTransformer.fromQuestionDataToQuestion(requestData.getQuestions(), attributes, requestData.getFullBlank());

		createContestRequest.setAttributes(attributes);
		createContestRequest.setQuestions(questions);
		createContestRequest.setExtraDataTypeValues(extraDataTypeValues);

		return createContestRequest;
	}

	/**
	 * Builds the update.
	 *
	 * @param requestData the request data
	 * @param contestId   the contest id
	 * @return the update contest request
	 */
	@Override
	@Transactional
	public UpdateContestRequest buildUpdate(final CreateUpdateContestRESTRequest requestData, final String contestId) {

		final UpdateContestRequest updateContestRequest = new UpdateContestRequest();

		buildBasicFields(requestData, updateContestRequest);

		final Set<ExtraDataTypeValue> extraDataTypeValues = extraDataTypesTransformer
				.fromExtraDataTypesToExtraDataTypeValues(requestData.getExtraDataTypes());

		updateContestRequest.setExtraDataTypeValues(extraDataTypeValues);

		final Set<Attribute> attributes = attributesTransformer.fromAttributesDataToAttributes(requestData.getAttributes(), extraDataTypeValues);

		updateContestRequest.setAttributes(attributes);

		final Set<Question> questions = questionsTransformer.fromQuestionDataToQuestion(requestData.getQuestions(), attributes, requestData.getFullBlank());

		updateContestRequest.setQuestions(questions);

		final Set<ContestTranslation> contestTranslations = contestTranslationBuilder
				.buildTranslation(contestId, updateContestRequest, requestData.getTranslations());

		updateContestRequest.setContestTranslations(contestTranslations);

		updateContestRequest.setBoundBallotIds(requestData.getBoundBallotIds());

		return updateContestRequest;
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param requestData          the request data
	 * @param updateContestRequest the update contest request
	 */
	private void buildBasicFields(final CreateUpdateContestRESTRequest requestData, final UpdateContestRequest updateContestRequest) {

		updateContestRequest.setTitle(requestData.getTitle());
		updateContestRequest.setAlias(requestData.getAlias());
		updateContestRequest.setDescription(requestData.getDescription());
		updateContestRequest.setExplanationText(requestData.getExplanationText());
		updateContestRequest.setElectionEventId(requestData.getElectionEventId());
		updateContestRequest.setTemplate(requestData.getTemplate());
		updateContestRequest.setFullBlank(requestData.getFullBlank());
		updateContestRequest.setMode(requestData.getMode());
	}

	@Override
	public UpdateContestRequest buildUpdateTranslations(final CreateUpdateContestRESTRequest requestData, final String contestId) {

		final ContestData contestById = contestService.getContestById(contestId);
		final Contest contest = contestById.getContests().get(FIRST);

		final UpdateContestRequest updateContestRequest = new UpdateContestRequest();
		buildBasicFields(requestData, updateContestRequest);

		updateContestRequest.setExtraDataTypeValues(contest.getExtraDataTypeValues());

		updateContestRequest.setAttributes(contest.getAttributes());

		updateContestRequest.setQuestions(contest.getQuestions());

		final Set<ContestTranslation> contestTranslations = contestTranslationBuilder
				.buildTranslation(contestId, updateContestRequest, requestData.getTranslations());

		updateContestRequest.setContestTranslations(contestTranslations);

		updateContestRequest.setBoundBallotIds(requestData.getBoundBallotIds());

		return updateContestRequest;

	}

}
