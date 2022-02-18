/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.stream.Collectors.toList;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.service.impl.ContestBindingsValidator;
import ch.post.it.evoting.configuration.core.contest.util.AttributesUtil;

/**
 * A class for validating contest fields
 */
@Component
public class ContestDataValidator {

	/**
	 * The Constant TITLE_MAX_LENGTH.
	 */
	private static final int TITLE_MAX_LENGTH = 100;

	/**
	 * The Constant ALIAS_MAX_LENGTH.
	 */
	private static final int ALIAS_MAX_LENGTH = 50;

	/**
	 * The Constant TEMPLATE.
	 */
	private static final int TEMPLATE_MAX_LENGTH = 50;

	/**
	 * The Constant DESCRIPTION_MAX_LENGTH.
	 */
	private static final int DESCRIPTION_MAX_LENGTH = 500;

	/**
	 * The Constant EXPLANATION_TEXT_MAX_LENGTH.
	 */
	private static final int EXPLANATION_TEXT_MAX_LENGTH = 500;

	/**
	 * The Constant EXTRA_DATA_TYPE_NAME_MAX_LENGTH
	 */
	private static final int EXTRA_DATA_TYPE_NAME_MAX_LENGTH = 50;

	/**
	 * The Constant EXTRA_DATA_TYPE_KEY_MAX_LENGTH
	 */
	private static final int EXTRA_DATA_TYPE_VALUE_KEY_MAX_LENGTH = 50;

	/**
	 * The Constant EXTRA_DATA_TYPE_NAME_MAX_LENGTH
	 */
	private static final int EXTRA_DATA_TYPE_VALUE_NAME_MAX_LENGTH = 100;
	/**
	 * The Constant HTML_TAGS_REGEX.
	 */
	private static final String HTML_TAGS_REGEX = "<[^>]*>";
	/**
	 * The Constant EMPTY_STRING.
	 */
	private static final String EMPTY_STRING = "";
	/**
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;
	/**
	 * The contest fieldStrictness validator
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;
	@Autowired
	private ContestAttributesValidator contestAttributesValidator;
	@Autowired
	private ContestTranslationsValidator contestTranslationsValidator;
	@Autowired
	private ContestQuestionsValidator contestQuestionsValidator;
	/**
	 * The contest bindings validator.
	 */
	@Autowired
	private ContestBindingsValidator contestBindingsValidator;
	@Autowired
	private ContestService contestService;

	/**
	 * Validate contest.
	 *
	 * @param createUpdateContestRESTRequest the create update contest rest request
	 * @param errors                         the errors
	 */
	public void validate(final CreateUpdateContestRESTRequest createUpdateContestRESTRequest, final Errors errors) {

		validateBasicFields(createUpdateContestRESTRequest, errors);

		validateExtraDataTypes(createUpdateContestRESTRequest.getExtraDataTypes(), errors);

		List<AttributeRESTData> attributesRequestData = createUpdateContestRESTRequest.getAttributes();

		if (attributesRequestData == null) {
			attributesRequestData = Collections.emptyList();
		}

		final List<AttributeRESTData> allAttributes = AttributesUtil.getRESTAttributesAndTheirChildren(attributesRequestData);

		validateAttributes(allAttributes, createUpdateContestRESTRequest.getExtraDataTypes(), errors);

		validateQuestions(allAttributes, createUpdateContestRESTRequest.getQuestions(), errors);

		doBoundBallotIdsValidation(createUpdateContestRESTRequest.getElectionEventId(), createUpdateContestRESTRequest.getBoundBallotIds(), errors);

		contestTranslationsValidator.validate(createUpdateContestRESTRequest, errors);
	}

	/**
	 * Validates contest basic fields
	 *
	 * @param createUpdateContestRESTRequest the contest REST request object
	 * @param errors                         the errors object holder
	 */
	private void validateBasicFields(final CreateUpdateContestRESTRequest createUpdateContestRESTRequest, final Errors errors) {

		validateTitle(createUpdateContestRESTRequest.getTitle(), errors);

		validateAlias(createUpdateContestRESTRequest.getAlias(), errors);

		validateDescription(createUpdateContestRESTRequest.getDescription(), errors);

		validateTemplate(createUpdateContestRESTRequest.getTemplate(), errors);

		validateExplanationText(createUpdateContestRESTRequest.getExplanationText(), errors);

		validateFullBlank(createUpdateContestRESTRequest.getFullBlank(), errors);
	}

	/**
	 * Validate attributes.
	 *
	 * @param attributes     the attributes list.
	 * @param extraDataTypes the contest extraDataTypes
	 * @param errors         the errors holder object.
	 */
	private void validateAttributes(final List<AttributeRESTData> attributes, final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes,
			final Errors errors) {

		contestAttributesValidator.validate(extraDataTypes, attributes, errors);
	}

	/**
	 * Validates the questions. The attributes list is used for checking that the question choices correspond to existing attributes.
	 *
	 * @param attributesRequestData the attributesRequestData.
	 * @param questions             the questions.
	 * @param errors                the errors.
	 */
	private void validateQuestions(final List<AttributeRESTData> attributesRequestData, final List<QuestionRESTData> questions, final Errors errors) {

		final List<String> allowedChoices = attributesRequestData.stream().map(AttributeRESTData::getAlias).collect(toList());

		contestQuestionsValidator.validate(questions, allowedChoices, errors);
	}

	/**
	 * Validate title.
	 *
	 * @param title  the title
	 * @param errors the errors
	 */
	private void validateTitle(final String title, final Errors errors) {

		if (StringUtils.isEmpty(title)) {
			LogUtil.error("Title is null.");
			errors.rejectValue("title", "contest.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("title", "contest.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() == 0) {
			LogUtil.error("Title is empty.");
			errors.rejectValue("title", "contest.title.empty");
		} else if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "contest.title.tooLong");
		}

		final String titleWithoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWithoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "contest.title.htmlTags");
		}
	}

	/**
	 * Validate alias.
	 *
	 * @param alias  the alias
	 * @param errors the errors
	 */
	private void validateAlias(final String alias, final Errors errors) {

		if (StringUtils.isEmpty(alias)) {
			LogUtil.error("Alias is null.");
			errors.rejectValue("alias", "contest.alias.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("alias", "contest.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Alias is too long.");
			errors.rejectValue("alias", "contest.alias.tooLong");
		}

		final String withoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("alias", "contest.alias.htmlTags");
		}
	}

	/**
	 * Validate description.
	 *
	 * @param description the description
	 * @param errors      the errors
	 */
	private void validateDescription(final String description, final Errors errors) {

		if (StringUtils.isEmpty(description)) {
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "contest.description.tooLong");
		}

		final String withoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "contest.description.htmlTags");
		}
	}

	/**
	 * Validate description.
	 *
	 * @param template the description
	 * @param errors   the errors
	 */
	private void validateTemplate(final String template, final Errors errors) {

		if (StringUtils.isEmpty(template)) {
			LogUtil.error("Contest template is null.");
			errors.rejectValue("template", "contest.template.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(template)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("template", "contest.template.contains.illegal.character");
			return;
		}

		final String trimTemplate = template.trim();

		if (trimTemplate.length() > TEMPLATE_MAX_LENGTH) {
			LogUtil.error("Template is too long.");
			errors.rejectValue("template", "contest.template.tooLong");
		}

		final String withoutHtmlTags = trimTemplate.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimTemplate.length()) {
			LogUtil.error("No html tags allowed: " + trimTemplate);
			errors.rejectValue("template", "contest.template.htmlTags");
		}
	}

	/**
	 * Validate explanation text.
	 *
	 * @param explanationText the explanation text
	 * @param errors          the errors
	 */
	private void validateExplanationText(final String explanationText, final Errors errors) {

		if (StringUtils.isEmpty(explanationText)) {
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(explanationText)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("explanationText", "contest.explanationText.contains.illegal.character");
			return;
		}

		final String trimExplanationText = explanationText.trim();

		if (trimExplanationText.length() > EXPLANATION_TEXT_MAX_LENGTH) {
			LogUtil.error("Explanation  is too long.");
			errors.rejectValue("explanationText", "contest.explanationText.tooLong");
		}

		final String withoutHtmlTags = trimExplanationText.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimExplanationText.length()) {
			LogUtil.error("No html tags allowed: " + trimExplanationText);
			errors.rejectValue("explanationText", "contest.explanationText.htmlTags");
		}
	}

	/**
	 * Validate full blank.
	 *
	 * @param fullBlank the full blank
	 * @param errors    the errors
	 */
	private void validateFullBlank(final String fullBlank, final Errors errors) {

		if (StringUtils.isEmpty(fullBlank)) {
			LogUtil.error("FullBlank is null.");
			errors.rejectValue("fullBlank", "contest.fullBlank.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(fullBlank)) {
			LogUtil.error("FullBlank field contains illegal character.");
			errors.rejectValue("fullBlank", "contest.fullBlank.contains.illegal.character");
			return;
		}

		final String trimFullBlank = fullBlank.trim();

		if (trimFullBlank.length() > 0 && !"true".equals(trimFullBlank) && !"false".equals(trimFullBlank)) {
			LogUtil.error("Full blank is invalid.");
			errors.rejectValue("FullBlank", "contest.fullBlank.invalid");
		}
	}

	/**
	 * Validate extra data types object
	 *
	 * @param extraDataTypes the extra data types
	 */
	private void validateExtraDataTypes(final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes, final Errors errors) {

		if (extraDataTypes != null && !extraDataTypes.isEmpty()) {

			for (final Map.Entry<String, List<ExtraDataTypeValueRESTData>> extraDataType : extraDataTypes.entrySet()) {

				if (validateExtraDataTypeName(extraDataType.getKey(), errors)) {

					validateExtraDataTypeValues(extraDataType.getValue(), errors);
				}
			}

		} else {
			LogUtil.error("Contest extra data types are null");
			errors.rejectValue("extraDataTypes", "contest.extraDataTypes.null");
		}
	}

	/**
	 * Validate type
	 *
	 * @param extraDataTypeName the type name
	 * @param errors            the errors
	 */
	private boolean validateExtraDataTypeName(final String extraDataTypeName, final Errors errors) {

		if (StringUtils.isEmpty(extraDataTypeName)) {
			LogUtil.error("Extra data type name is null.");
			errors.rejectValue("extraDataTypeName", "contest.extraDataTypeName.null");
			return false;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataTypeName)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("extraDataTypeName", "contest.extraDataTypeName.contains.illegal.character");
			return false;
		}

		final String trimExtraDataTypeName = extraDataTypeName.trim();

		if (trimExtraDataTypeName.length() > EXTRA_DATA_TYPE_NAME_MAX_LENGTH) {
			LogUtil.error(String.format("Extra data type name: %s is too long.", trimExtraDataTypeName));
			errors.rejectValue("extraDataTypeName", "contest.extraDataTypeName.tooLong");
			return false;
		}

		final String withoutHtmlTags = trimExtraDataTypeName.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimExtraDataTypeName.length()) {
			LogUtil.error("No html tags allowed: " + trimExtraDataTypeName);
			errors.rejectValue("extraDataTypeName", "contest.extraDataTypeName.contains.htmlTags");
			return false;
		}

		return true;
	}

	/**
	 * Validate the values associated to an extra data type
	 *
	 * @param extraDataTypeValues the extra data type values
	 * @param errors              the errors
	 */
	private void validateExtraDataTypeValues(final List<ExtraDataTypeValueRESTData> extraDataTypeValues, final Errors errors) {

		extraDataTypeValues.stream().forEach(extraDataTypeValue -> {

			String extraDataTypeValueName = extraDataTypeValue.getName();
			String extraDataTypeValueKey = extraDataTypeValue.getKey();

			if (StringUtils.isEmpty(extraDataTypeValueName)) {
				LogUtil.error("Extra data type value name is empty.");
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.name.empty");
				return;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataTypeValueName)) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.name.contains.illegal.character");
				return;
			}

			extraDataTypeValueName = extraDataTypeValueName.trim();

			if (extraDataTypeValueName.length() > EXTRA_DATA_TYPE_VALUE_NAME_MAX_LENGTH) {
				LogUtil.error("extraDataTypeValue name is too long.");
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.name.tooLong");
			}

			final String nameWithoutHtmlTags = extraDataTypeValueName.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
			if (nameWithoutHtmlTags.length() != extraDataTypeValueName.length()) {
				LogUtil.error("No html tags allowed: " + extraDataTypeValueName);
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.name.contains.htmlTags");
			}

			if (StringUtils.isEmpty(extraDataTypeValueKey)) {
				LogUtil.error("Extra data type value key is empty.");
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.key.empty");
				return;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataTypeValueKey)) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.key.contains.illegal.character");
				return;
			}

			extraDataTypeValueKey = extraDataTypeValueKey.trim();

			if (extraDataTypeValueKey.length() > EXTRA_DATA_TYPE_VALUE_KEY_MAX_LENGTH) {
				LogUtil.error("extraDataTypeValue key is too long.");
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.key.tooLong");
			}

			final String keyWithoutHtmlTags = extraDataTypeValueKey.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
			if (keyWithoutHtmlTags.length() != extraDataTypeValueKey.length()) {
				LogUtil.error("No html tags allowed: " + extraDataTypeValueKey);
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.key.contains.htmlTags");
			}

		});
		validateExtraDataTypeValueKeyUniqueness(extraDataTypeValues, errors);
	}

	private void validateExtraDataTypeValueKeyUniqueness(final List<ExtraDataTypeValueRESTData> extraDataTypeValues, final Errors errors) {

		final Set<String> uniqueKeys = new HashSet<>();

		if (extraDataTypeValues == null || extraDataTypeValues.isEmpty()) {
			return;
		}

		for (final ExtraDataTypeValueRESTData extraDataTypeValue : extraDataTypeValues) {
			final String extraDataTypeValueKey = extraDataTypeValue.getKey();

			final boolean isUnique = uniqueKeys.add(extraDataTypeValueKey);

			if (!isUnique) {
				LogUtil.error("Extra data type value key is not unique: " + extraDataTypeValueKey);
				errors.rejectValue("extraDataTypeValue", "contest.extraDataTypeValue.key.notUnique");
			}
		}

	}

	/**
	 * Do bound ballot ids validation.
	 *
	 * @param electionEventId the election event id
	 * @param boundBallotIds  the bound ballot ids
	 * @param errors          the errors
	 */
	private void doBoundBallotIdsValidation(final String electionEventId, final List<String> boundBallotIds, final Errors errors) {

		for (final String boundBallotId : boundBallotIds) {
			final BallotData ballotData = ballotService.getBallotById(boundBallotId);

			if (ballotData.getErrors().isEmpty()) {
				final Ballot ballot = ballotData.getBallots().get(0);
				if (!electionEventId.equals(ballot.getElectionEvent().getId())) {
					LogUtil.error("Error getting ballot. Id: " + boundBallotId);
					errors.rejectValue("id", "contest.bind.ballot.error.in.election.id");
					break;
				}
			} else {
				LogUtil.error("Error getting ballot. Id: " + boundBallotId);
				errors.rejectValue("id", "contest.bind.ballot.error.in.finding");
				break;
			}
		}
	}

	public void validateConsideringLocks(final CreateUpdateContestRESTRequest createUpdateContestRESTRequest, final String id, final Errors errors) {
		if (id == null) {
			return;
		}

		final ContestData contestData = contestService.getContestById(id);

		if (contestData.getErrors().isEmpty()) {

			checkIfLocked(contestData, errors);

			final List<String> boundBallotIds = createUpdateContestRESTRequest.getBoundBallotIds();
			contestBindingsValidator.validateThatBindingBallotsAreNotLocked(boundBallotIds, errors);
		}

		validate(createUpdateContestRESTRequest, errors);

	}

	private void checkIfLocked(final ContestData contestData, final Errors errors) {

		final Contest contest = contestData.getContests().get(0);

		if (contest.getStatus().equals(Status.LOCKED)) {
			LogUtil.error(

					"Cannot update because contest is locked. ID: " + contest.getId());
			errors.rejectValue("id", "contest.cannot.update.locked");
		}
	}
}
