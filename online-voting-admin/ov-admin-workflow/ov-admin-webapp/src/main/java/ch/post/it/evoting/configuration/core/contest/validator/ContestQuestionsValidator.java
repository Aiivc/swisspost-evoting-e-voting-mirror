/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.AbstractNumberValidator;
import org.apache.commons.validator.routines.IntegerValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;

@Component
public class ContestQuestionsValidator {

	/**
	 * The constant MAXIMUM_CHOICES.
	 */
	private static final int MAXIMUM_CHOICES = 99;

	/**
	 * The constant MAX_CHOICES_DEFAULT.
	 */
	private static final int MAX_CHOICES_DEFAULT = 1;
	/**
	 * The Constant ALIAS_MAX_LENGTH.
	 */
	private static final int ALIAS_MAX_LENGTH = 50;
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
	 * The integer validator.
	 */
	private final IntegerValidator integerValidator = new IntegerValidator(true, AbstractNumberValidator.STANDARD_FORMAT);
	/**
	 * The field strictness validator
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Performs several validations in the questions parameters and stores the validation errors into the errors object.
	 *
	 * @param questionRequestData the set of questions to be created.
	 * @param errors              the errors holder object.
	 */
	void validate(final List<QuestionRESTData> questionRequestData, final List<String> allowedChoices, final Errors errors) {

		questionRequestData.forEach(question -> {

			validateAlias(question.getAlias(), errors);

			validateBlankText(question.getBlankText(), errors);

			final int maxChoices = validateMaxChoices(question.getMax(), errors);

			validateMinChoices(question.getMin(), maxChoices, errors);

			validateAccumulation(question.getAccumulation(), maxChoices, errors);

			validateWriteIn(question.getWriteIn(), errors);

			validateChoices(question.getChoices(), allowedChoices, errors);

			validateFusions(question.getFusions(), allowedChoices, errors);
		});

		validateQuestionsAliasesUniqueness(questionRequestData, errors);
	}

	private void validateQuestionsAliasesUniqueness(final List<QuestionRESTData> questions, final Errors errors) {

		final Set<String> uniqueAliases = new HashSet<>();

		for (final QuestionRESTData questionData : questions) {
			final String questionAlias = questionData.getAlias();

			final boolean isUnique = uniqueAliases.add(questionAlias);

			if (!isUnique) {
				LogUtil.error("Question alias is not unique: " + questionAlias);
				errors.rejectValue("questionAlias", "contest.questions.alias.notUnique");
			}
		}

	}

	/**
	 * Validates the alias parameter.
	 *
	 * @param alias  the alias.
	 * @param errors the errors holder object.
	 */
	private void validateAlias(final String alias, final Errors errors) {

		if (StringUtils.isEmpty(alias)) {
			LogUtil.error("Question alias is null or empty.");
			errors.rejectValue("questionAlias", "contest.questions.alias.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
			LogUtil.error("Question alias contains illegal character.");
			errors.rejectValue("questionAlias", "contest.questions.alias.contains.illegal.character");
			return;
		}

		final String trimAlias = alias.trim();

		if (trimAlias.length() > ALIAS_MAX_LENGTH) {
			LogUtil.error("Question alias is too long.");
			errors.rejectValue("questionAlias", "contest.questions.alias.tooLong");
		}

		final String withoutHtmlTags = trimAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAlias);
			errors.rejectValue("questionAlias", "contest.questions.alias.htmlTags");
		}
	}

	/**
	 * Validates blankText parameter.
	 *
	 * @param blankText the blankText parameter.
	 * @param errors    the errors holder object.
	 */
	private void validateBlankText(final String blankText, final Errors errors) {

		if (StringUtils.isEmpty(blankText)) {
			LogUtil.error("Question Blank text is null.");
			errors.rejectValue("questionBlankText", "contest.questions.blankText.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(blankText)) {
			LogUtil.error("Question blank text contains illegal character.");
			errors.rejectValue("questionBlankText", "contest.questions.blankText.contains.illegal.character");
			return;
		}

		final String trimBlankText = blankText.trim();

		if (trimBlankText.length() > BLANK_TEXT_MAX_LENGTH) {
			LogUtil.error("Question Blank text is too long.");
			errors.rejectValue("questionBlankText", "contest.questions.blankText.tooLong");
		}

		final String withoutHtmlTags = trimBlankText.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimBlankText.length()) {
			LogUtil.error("No html tags allowed in blankText field: " + trimBlankText);
			errors.rejectValue("questionBlankText", "contest.questions.blankText.htmlTags");
		}

	}

	/**
	 * Validates maxChoices parameter.
	 *
	 * @param max    the maxChoices parameter.
	 * @param errors the errors holder object.
	 * @return the validated maxChoices number.
	 */
	private int validateMaxChoices(final String max, final Errors errors) {

		if (max == null) {
			LogUtil.error("Requested max parameter is null");
			errors.rejectValue("max", "contest.questions.max.null");
		} else {

			final String trimMax = max.trim();

			if (trimMax.length() == 0) {
				LogUtil.error("Requested max parameter is empty.");
				errors.rejectValue("max", "contest.questions.max.empty");

			} else if (integerValidator.validate(trimMax) == null) {
				LogUtil.error("Requested max parameter is not a number.");
				errors.rejectValue("max", "contest.questions.max.notNumberOrNumberOutOfLimits");

			} else {
				final int maxChoicesNumber = Integer.parseInt(trimMax);
				if (maxChoicesNumber <= 0) {
					LogUtil.error("Requested max parameter is not positive.");
					errors.rejectValue("max", "contest.questions.max.notPositive");

				} else if (maxChoicesNumber > MAXIMUM_CHOICES) {
					LogUtil.error("Requested maxChoices parameter is too big.");
					errors.rejectValue("max", "contest.questions.max.tooBig");
				}

				return maxChoicesNumber;
			}
		}

		return MAX_CHOICES_DEFAULT;
	}

	/**
	 * Validates minChoices parameter.
	 *
	 * @param min    the min parameter.
	 * @param max    the maxChoices validated parameter.
	 * @param errors the errors holder object.
	 */
	private void validateMinChoices(final String min, final int max, final Errors errors) {

		if (min == null) {
			LogUtil.error("Requested min parameter is null.");
			errors.rejectValue("min", "contest.questions.min.null");
			return;
		}

		final String trimMin = min.trim();

		if (trimMin.length() == 0) {
			LogUtil.error("Requested min parameter is empty.");
			errors.rejectValue("min", "contest.questions.min.empty");

		} else if (integerValidator.validate(trimMin) == null) {
			LogUtil.error("Requested min parameter is not a number.");
			errors.rejectValue("min", "contest.questions.min.notNumberOrNumberOutOfLimits");

		} else {

			final int minChoicesNumber = Integer.parseInt(trimMin);

			if (minChoicesNumber < 0) {
				LogUtil.error("Requested min parameter has a negative value.");
				errors.rejectValue("min", "contest.questions.min.negativeValue");
			}
			if (minChoicesNumber > max) {
				LogUtil.error("Requested min parameter is bigger than max.");
				errors.rejectValue("min", "contest.questions.min.tooBig");
			}
		}
	}

	/**
	 * Validates accumulation parameter.
	 *
	 * @param accumulationString the accumulation parameter.
	 * @param maxChoices         the maxChoices validated parameter.
	 * @param errors             the errors holder object.
	 */
	private void validateAccumulation(final String accumulationString, final int maxChoices, final Errors errors) {

		if (accumulationString == null) {
			LogUtil.error("Accumulation parameter is null.");
			errors.rejectValue("accumulation", "contest.questions.accumulation.null");
			return;
		}

		final String trimAccumulationString = accumulationString.trim();

		if (trimAccumulationString.length() == 0) {
			LogUtil.error("Requested Accumulation parameter is empty.");
			errors.rejectValue("accumulation", "contest.questions.accumulation.empty");

		} else if (integerValidator.validate(trimAccumulationString) == null) {
			LogUtil.error("Requested accumulation parameter is not a number.");
			errors.rejectValue("accumulation", "contest.questions.accumulation.notNumberOrNumberOutOfLimits");

		} else {

			final int accumulation = Integer.parseInt(trimAccumulationString);

			if (accumulation <= 0) {
				LogUtil.error("Requested accumulation parameter is not positive.");
				errors.rejectValue("accumulation", "contest.questions.accumulation.notPositive");
			}
			if (accumulation > maxChoices) {
				LogUtil.error("Requested accumulation parameter is too big.");
				errors.rejectValue("accumulation", "contest.questions.accumulation.tooBig");
			}
		}
	}

	/**
	 * Validate writeIn parameter.
	 *
	 * @param writeIn the writeIn parameter.
	 * @param errors  the errors holder object.
	 */
	private void validateWriteIn(final String writeIn, final Errors errors) {

		if (StringUtils.isEmpty(writeIn)) {
			LogUtil.error("Requested writeIn parameter is null.");
			errors.rejectValue("writeIn", "contest.questions.writeIn.null");
			return;
		}

		final String trimWriteIn = writeIn.trim();

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(trimWriteIn)) {
			LogUtil.error("WriteIn parameter contains illegal character.");
			errors.rejectValue("writeIn", "contest.questions.writeIn.contains.illegal.character");
			return;
		}

		if (trimWriteIn.length() > 0 && !"true".equals(trimWriteIn) && !"false".equals(trimWriteIn)) {

			LogUtil.error("WriteIn parameter is invalid.");
			errors.rejectValue("writeIn", "contest.questions.writeIn.invalid");
		}
	}

	/**
	 * Validates choices
	 *
	 * @param choices the choices set to validate
	 * @param errors  the errors holder object
	 */
	private void validateChoices(final List<String> choices, final List<String> allowedChoices, final Errors errors) {

		for (String choice : choices) {

			if (StringUtils.isEmpty(choice)) {
				LogUtil.error("Choice field is null.");
				errors.rejectValue("choice", "contest.questions.choice.null");
				return;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(choice)) {
				LogUtil.error("Choice field contains illegal character.");
				errors.rejectValue("choice", "contest.questions.choice.contains.illegal.character");
				return;
			}

			choice = choice.trim();
			// each choice is an attribute alias
			if (choice.length() > ALIAS_MAX_LENGTH) {
				LogUtil.error("Choice is too long.");
				errors.rejectValue("choice", "contest.questions.choice.tooLong");
			}

			if (!allowedChoices.contains(choice)) {
				LogUtil.error("Choice is not allowed.");
				errors.rejectValue("choice", "contest.questions.choice.notAllowed");
			}

		}
	}

	private void validateFusions(final List<List<String>> fusions, final List<String> allowedChoices, final Errors errors) {
		final Set<String> aliases = new HashSet<>();

		for (final List<String> fusion : fusions) {
			for (final String alias : fusion) {
				if (fieldStrictnessValidator.fieldContainsIllegalCharacter(alias)) {
					LogUtil.error("Fusions field contains illegal character.");
					errors.rejectValue("alias", "contest.questions.alias.contains.illegal.character");
					return;
				}
				if (!aliases.add(alias)) {
					LogUtil.error("Fusions contain duplicated alias: " + alias);
					errors.rejectValue("fusions", "contest.questions.fusions.duplicatedAlias");
				}
				if (!allowedChoices.contains(alias)) {
					LogUtil.error("Fusions contain unknown alias: " + alias);
					errors.rejectValue("fusions", "contest.questions.fusions.notAllowedAlias");
				}
			}
		}
	}
}
