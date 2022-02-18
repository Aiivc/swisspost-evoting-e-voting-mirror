/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static org.apache.commons.collections4.MapUtils.isEmpty;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestTranslationRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.util.AttributesUtil;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;

@Component
public class ContestTranslationsValidator {

	/**
	 * The Constant UPDATE.
	 */
	private static final String UPDATE = "update";
	/**
	 * The Constant TITLE_MAX_LENGTH.
	 */
	private static final int TITLE_MAX_LENGTH = 100;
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
	private final ThreadLocal<List<Locale>> supportedLocaleThreadLocal = new ThreadLocal<>();
	private final ThreadLocal<String> electionEventIdThreadLocal = new ThreadLocal<>();
	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * The election event translation service.
	 */
	@Autowired
	private ElectionEventTranslationService electionEventTranslationService;

	@Autowired
	private ContestTranslationsAttributesValidator contestTranslationsAttributesValidator;

	@Autowired
	private ContestTranslationsQuestionsValidator contestTranslationsQuestionsValidator;

	/**
	 * Check mode and locales and proceed validating the translations if existing.
	 *
	 * @param createUpdateContestRESTRequest the createUpdateContestRESTRequest.
	 * @param errors                         the errors holder object.
	 */
	public void validate(final CreateUpdateContestRESTRequest createUpdateContestRESTRequest, final Errors errors) {

		if (!createUpdateContestRESTRequest.getMode().equals(UPDATE)) {
			return;
		}

		if (createUpdateContestRESTRequest.getTranslations().isEmpty()) {
			return;
		}
		List<Locale> supportedLocales = supportedLocaleThreadLocal.get();
		final String electionEventId = electionEventIdThreadLocal.get();
		if (supportedLocales == null || electionEventId == null || !createUpdateContestRESTRequest.getElectionEventId().equals(electionEventId)) {
			supportedLocales = electionEventTranslationService.getTranslationLocales(createUpdateContestRESTRequest.getElectionEventId());
			supportedLocaleThreadLocal.set(supportedLocales);
			electionEventIdThreadLocal.set(electionEventId);
		}

		validateTranslations(createUpdateContestRESTRequest, supportedLocales, errors);
	}

	/**
	 * Validate translations.
	 *
	 * @param createUpdateContestRESTRequest the create update prefect rest request
	 * @param supportedLocales               the supported locales
	 * @param errors                         the errors holder object
	 */
	private void validateTranslations(final CreateUpdateContestRESTRequest createUpdateContestRESTRequest, final List<Locale> supportedLocales,
			final Errors errors) {

		for (final ContestTranslationRESTResource contestTranslationResource : createUpdateContestRESTRequest.getTranslations()) {

			validateLocale(contestTranslationResource, supportedLocales, errors);

			validateBasicFields(contestTranslationResource, errors);

			validateExtraDataTypes(createUpdateContestRESTRequest.getExtraDataTypes(), contestTranslationResource.getExtraDataTypes(), errors);

			List<AttributeRESTData> attributesRequestData = createUpdateContestRESTRequest.getAttributes();
			final List<AttributeRESTData> attributesTranslationResource = contestTranslationResource.getAttributes();

			if (attributesRequestData == null) {
				attributesRequestData = Collections.emptyList();
			}

			final List<AttributeRESTData> allRequestAttributes = AttributesUtil.getRESTAttributesAndTheirChildren(attributesRequestData);

			final List<AttributeRESTData> allTranslationsAttributes = AttributesUtil.getRESTAttributesAndTheirChildren(attributesTranslationResource);

			validateAttributes(contestTranslationResource.getExtraDataTypes(), allRequestAttributes, allTranslationsAttributes, errors);

			validateQuestions(contestTranslationResource.getQuestions(), createUpdateContestRESTRequest.getQuestions(), errors);

		}
	}

	/**
	 * Validate contest translation attributes
	 *
	 * @param translationAttributes the attributes.
	 * @param extraDataTypes        the extraDataTypes.
	 * @param errors                the errors.
	 */
	private void validateAttributes(final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes,
			final List<AttributeRESTData> requestAttributes, final List<AttributeRESTData> translationAttributes, final Errors errors) {

		contestTranslationsAttributesValidator.validateAttributes(extraDataTypes, requestAttributes, translationAttributes, errors);
	}

	/**
	 * Validate questions translations.
	 *
	 * @param translationsQuestions the translations for questions.
	 * @param requestQuestions      the questions.
	 */
	private void validateQuestions(final List<QuestionRESTData> translationsQuestions, final List<QuestionRESTData> requestQuestions,
			final Errors errors) {

		contestTranslationsQuestionsValidator.validate(requestQuestions, translationsQuestions, errors);
	}

	/**
	 * Validate locale.
	 *
	 * @param contestTranslationResource the prefect translation resource
	 * @param supportedLocales           the supported locales
	 * @param errors                     the errors
	 */
	private void validateLocale(final ContestTranslationRESTResource contestTranslationResource, final List<Locale> supportedLocales,
			final Errors errors) {

		boolean localeFound = false;

		if (contestTranslationResource.getLocale() == null) {
			LogUtil.error("Contest Translation Locale is empty");
			errors.rejectValue("translationLocale", "contest.translation.locale.empty");
			return;
		}

		for (final Locale locale : supportedLocales) {
			if (locale.toLanguageTag().equals(contestTranslationResource.getLocale()) || locale.toString()
					.equals(contestTranslationResource.getLocale())) {
				localeFound = true;
			}
		}

		if (!localeFound) {
			LogUtil.error("Contest Translation Locale not supported");
			errors.rejectValue("translationLocale", "contest.translation.locale.not.supported");
		}

	}

	/**
	 * Validate basic fields.
	 *
	 * @param contestTranslationResource the prefect translation resource
	 * @param errors                     the errors
	 */
	public void validateBasicFields(final ContestTranslationRESTResource contestTranslationResource, final Errors errors) {

		validateTitle(contestTranslationResource.getTitle(), errors);

		validateDescription(contestTranslationResource.getDescription(), errors);

		validateExplanationText(contestTranslationResource.getExplanationText(), errors);

	}

	/**
	 * Validate title.
	 *
	 * @param title  the title
	 * @param errors the errors
	 */
	private void validateTitle(final String title, final Errors errors) {

		if (title == null) {
			LogUtil.error("Title is null.");
			errors.rejectValue("title", "contest.translation.title.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(title)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("title", "contest.translation.title.contains.illegal.character");
			return;
		}

		final String trimTitle = title.trim();

		if (trimTitle.length() > TITLE_MAX_LENGTH) {
			LogUtil.error("Title is too long.");
			errors.rejectValue("title", "contest.translation.title.tooLong");
		}

		final String titleWihtoutHtmlTags = trimTitle.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (titleWihtoutHtmlTags.length() != trimTitle.length()) {
			LogUtil.error("No html tags allowed: " + trimTitle);
			errors.rejectValue("title", "contest.translation.title.htmlTags");
		}
	}

	/**
	 * Validate description.
	 *
	 * @param description the description
	 * @param errors      the errors
	 */
	private void validateDescription(final String description, final Errors errors) {

		if (description == null) {
			LogUtil.error("Description is null.");
			errors.rejectValue("description", "contest.translation.description.null");
			return;
		}

		final String trimDescription = description.trim();

		if (trimDescription.length() > DESCRIPTION_MAX_LENGTH) {
			LogUtil.error("Description is too long.");
			errors.rejectValue("description", "contest.translation.description.tooLong");
		}

		final String wihtoutHtmlTags = trimDescription.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (wihtoutHtmlTags.length() != trimDescription.length()) {
			LogUtil.error("No html tags allowed: " + trimDescription);
			errors.rejectValue("description", "contest.translation.description.htmlTags");
		}
	}

	/**
	 * Validate explanation text.
	 *
	 * @param explanationText the explanation text
	 * @param errors          the errors
	 */
	private void validateExplanationText(final String explanationText, final Errors errors) {

		if (explanationText == null) {
			LogUtil.error("Explanation text is null.");
			errors.rejectValue("ExplanationText", "contest.translation.explanationText.null");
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
			errors.rejectValue("ExplanationText", "contest.translation.explanationText.tooLong");
		}

		final String withoutHtmlTags = trimExplanationText.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimExplanationText.length()) {
			LogUtil.error("No html tags allowed: " + trimExplanationText);
			errors.rejectValue("ExplanationText", "contest.translation.explanationText.htmlTags");
		}
	}

	/**
	 * Validate extra data types object
	 *
	 * @param requestExtraDataTypes      the request extra data types.
	 * @param translationsExtraDataTypes the translations extra data types.
	 * @param errors                     the errors holder object.
	 */
	private void validateExtraDataTypes(final Map<String, List<ExtraDataTypeValueRESTData>> requestExtraDataTypes,
			final Map<String, List<ExtraDataTypeValueRESTData>> translationsExtraDataTypes, final Errors errors) {

		if (validateExtraDataTypesExistenceAndSize(requestExtraDataTypes, translationsExtraDataTypes, errors)) {

			translationsExtraDataTypes.forEach((extraDataTypeName, extraDataTypeValues) -> {

				validateExtraDataTypeName(extraDataTypeName, errors);

				if (errors.getFieldErrors("extraDataTypeName").isEmpty()) {
					validateExtraDataTypeValues(extraDataTypeValues, errors);
				}
			});

		}
	}

	private boolean validateExtraDataTypesExistenceAndSize(final Map<String, List<ExtraDataTypeValueRESTData>> requestExtraDataTypes,
			final Map<String, List<ExtraDataTypeValueRESTData>> translationsExtraDataTypes, final Errors errors) {

		if (isEmpty(requestExtraDataTypes) || isEmpty(translationsExtraDataTypes)) {
			return false;
		}

		final Set<String> requestExtraDataTypesKeys = requestExtraDataTypes.keySet();
		final Set<String> translationsExtraDataTypesKeys = translationsExtraDataTypes.keySet();

		final boolean sameSize = requestExtraDataTypesKeys.size() == translationsExtraDataTypesKeys.size();
		final boolean sameKeys = requestExtraDataTypesKeys.containsAll(translationsExtraDataTypesKeys);

		if (!sameSize || !sameKeys) {
			LogUtil.error("Translations extra data types not valid because they do not match with contest extra data types.");
			errors.rejectValue("translationsExtraDataTypes", "contest.translation.extraDataTypes.invalid");
			return false;
		}

		for (final String key : requestExtraDataTypesKeys) {

			if (requestExtraDataTypes.get(key).size() != translationsExtraDataTypes.get(key).size()) {
				LogUtil.error("Translations extraDataTypes number do not match with contest extra data types number ");
				errors.rejectValue("translationsExtraDataTypes", "contest.translation.extraDataTypes.invalid.count");
				return false;
			}
		}

		return true;
	}

	/**
	 * Validate type
	 *
	 * @param extraDataTypeName the type name
	 * @param errors            the errors
	 */
	private void validateExtraDataTypeName(final String extraDataTypeName, final Errors errors) {

		if (extraDataTypeName == null) {
			LogUtil.error("Extra data type name is null.");
			errors.rejectValue("extraDataTypeName", "contest.translation.extraDataTypeName.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataTypeName)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("explanationText", "contest.translation.extraDataTypeName.contains.illegal.character");
			return;
		}

		final String trimExtraDataTypeName = extraDataTypeName.trim();

		if (trimExtraDataTypeName.length() > EXTRA_DATA_TYPE_NAME_MAX_LENGTH) {
			LogUtil.error(String.format("Extra data type name: %s is too long.", trimExtraDataTypeName));
			errors.rejectValue("extraDataTypeName", "contest.translation.extraDataTypeName.tooLong");
		}

		final String withoutHtmlTags = trimExtraDataTypeName.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimExtraDataTypeName.length()) {
			LogUtil.error("No html tags allowed: " + trimExtraDataTypeName);
			errors.rejectValue("extraDataTypeName", "contest.translation.extraDataTypeName.htmlTags");
		}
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

			if (extraDataTypeValueName == null) {
				LogUtil.error("Extra data type value name is null.");
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.name.null");
				return;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataTypeValueName)) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.name.contains.illegal.character");
				return;
			}

			extraDataTypeValueName = extraDataTypeValueName.trim();

			if (extraDataTypeValueName.length() > EXTRA_DATA_TYPE_VALUE_NAME_MAX_LENGTH) {
				LogUtil.error("ExtraDataTypeValue name is too long.");
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.name.tooLong");
			}

			final String nameWithoutHtmlTags = extraDataTypeValueName.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
			if (nameWithoutHtmlTags.length() != extraDataTypeValueName.length()) {
				LogUtil.error("No html tags allowed: " + extraDataTypeValueName);
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.name.htmlTags");
			}

			if (StringUtils.isEmpty(extraDataTypeValueKey)) {
				LogUtil.error("Extra data type value name is empty.");
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.key.empty");
				return;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataTypeValueKey)) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.key.contains.illegal.character");
				return;
			}

			extraDataTypeValueKey = extraDataTypeValueKey.trim();

			if (extraDataTypeValueKey.length() > EXTRA_DATA_TYPE_VALUE_KEY_MAX_LENGTH) {
				LogUtil.error("extraDataTypeValue key is too long.");
				errors.rejectValue("extraDataTypeValueName", "contest.translation.extraDataTypeValue.key.tooLong");
			}

			final String keyWithoutHtmlTags = extraDataTypeValueKey.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
			if (keyWithoutHtmlTags.length() != extraDataTypeValueKey.length()) {
				LogUtil.error("No html tags allowed: " + extraDataTypeValueKey);
				errors.rejectValue("extraDataTypeValue", "contest.translation.extraDataTypeValue.key.htmlTags");
			}

		});
	}

}
