/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static io.jsonwebtoken.lang.Collections.isEmpty;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;

/**
 * Validator for questions translations
 */
@Component
public class ContestTranslationsQuestionsValidator {

	/**
	 * The Constant BLANK_TEXT_MAX_LENGTH.
	 */
	private static final int BLANK_TEXT_MAX_LENGTH = 2000;

	/**
	 * The Constant HTML_TAGS_REGEX.
	 */
	private static final String HTML_TAGS_REGEX = "<[^>]*>";

	/**
	 * The Constant EMPTY_STRING.
	 */
	private static final String EMPTY_STRING = "";

	/**
	 * The field strictness validator
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Performs several validations in the questions translations and stores the validation errors into the errors object.
	 *
	 * @param requestQuestions      the questions contained in the request
	 * @param translationsQuestions the questions translations
	 * @param errors                the errors holder object
	 */
	public void validate(final List<QuestionRESTData> requestQuestions, final List<QuestionRESTData> translationsQuestions, final Errors errors) {

		if (validateQuestionsExistenceAndSize(requestQuestions, translationsQuestions, errors)) {
			translationsQuestions.forEach(question -> {
				validateBlankText(question.getBlankText(), errors);
			});
		}
	}

	/**
	 * Validates blankText parameter.
	 *
	 * @param blankText the blankText parameter.
	 * @param errors    the errors holder object.
	 */
	private void validateBlankText(final String blankText, final Errors errors) {

		if (blankText == null) {
			LogUtil.error("Question translation blank text is null.");
			errors.rejectValue("questionTranslationBlankText", "contest.translations.questions.blankText.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(blankText)) {
			LogUtil.error("Question translation blank text contains illegal character.");
			errors.rejectValue("questionTranslationBlankText", "contest.translations.questions.blankText.contains.illegal.character");
			return;
		}

		final String trimBlankText = blankText.trim();

		if (trimBlankText.length() > BLANK_TEXT_MAX_LENGTH) {
			LogUtil.error("Question translation blank text is too long.");
			errors.rejectValue("questionTranslationBlankText", "contest.translations.questions.blankText.tooLong");
		}

		final String withoutHtmlTags = trimBlankText.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimBlankText.length()) {
			LogUtil.error("No html tags allowed in question translation blankText field: " + trimBlankText);
			errors.rejectValue("questionTranslationBlankText", "contest.translations.questions.blankText.htmlTags");
		}

	}

	/**
	 * Check that translations exist and correspond to the number of attributes
	 *
	 * @param requestQuestions              the attributes to validate
	 * @param translationsResourceQuestions the translations to validate
	 * @param errors                        the errors holder object
	 * @return the validation result
	 */
	private boolean validateQuestionsExistenceAndSize(final List<QuestionRESTData> requestQuestions,
			final List<QuestionRESTData> translationsResourceQuestions, final Errors errors) {

		if (isEmpty(requestQuestions) || isEmpty(translationsResourceQuestions)) {
			return false;
		}

		if (requestQuestions.size() != translationsResourceQuestions.size()) {
			LogUtil.error("Contest questions translations number do not match with request questions number");
			errors.rejectValue("translationsQuestions", "contest.translation.questions.invalid.count");
			return false;
		}

		final List<String> questionsTranslationsAliases = translationsResourceQuestions.stream().map(QuestionRESTData::getAlias)
				.collect(Collectors.toList());

		final List<String> questionsRequestAliases = requestQuestions.stream().map(QuestionRESTData::getAlias).collect(Collectors.toList());

		if (!questionsRequestAliases.containsAll(questionsTranslationsAliases)) {
			LogUtil.error("Contest questions translations do not match with the questions contained in the request");
			errors.rejectValue("translationsQuestions", "contest.translation.questions.invalid");
			return false;
		}

		return true;

	}

}
