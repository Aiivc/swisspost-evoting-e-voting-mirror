/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static io.jsonwebtoken.lang.Collections.isEmpty;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

@Component
public class ContestTranslationsAttributesValidator {

	/**
	 * The Constant ATTRIBUTE_ALIAS_MAX_LENGTH
	 */
	private static final int ATTRIBUTE_ALIAS_MAX_LENGTH = 50;

	/**
	 * The Constant ATTRIBUTE_EXTRA_DATA_VALUES_MAX_LENGTH
	 */
	private static final int ATTRIBUTE_EXTRA_DATA_VALUES_MAX_LENGTH = 2000;

	/**
	 * The Constant HTML_TAGS_REGEX.
	 */
	private static final String HTML_TAGS_REGEX = "<[^>]*>";

	/**
	 * The Constant EMPTY_STRING.
	 */
	private static final String EMPTY_STRING = "";

	/**
	 * The contest fieldStrictness validator
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate contest attributes.
	 *
	 * @param extraDataTypes        the extra data type set.
	 * @param requestAttributes     the request attributes.
	 * @param translationAttributes the translation attributes.
	 * @param errors                the errors.
	 */
	void validateAttributes(final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes, final List<AttributeRESTData> requestAttributes,
			final List<AttributeRESTData> translationAttributes, final Errors errors) {

		if (validateAttributesExistenceAndSize(requestAttributes, translationAttributes, errors)) {

			final Set<String> attributesAlias = requestAttributes.stream().map(AttributeRESTData::getAlias).collect(Collectors.toSet());

			for (final AttributeRESTData translationAttribute : translationAttributes) {

				validateAttributeAlias(translationAttribute.getAlias(), attributesAlias, errors);

				final Optional<AttributeRESTData> attributeForTranslation = requestAttributes.stream()
						.filter(x -> x.getAlias().equals(translationAttribute.getAlias())).findFirst();

				if (attributeForTranslation.isPresent()) {
					validateAttributeExtraDataValues(attributeForTranslation.get().getExtraDataType(), extraDataTypes,
							translationAttribute.getAttributeExtraDataValues(), errors);
				} else {
					LogUtil.error(String.format("Translation attribute with alias : %s does not have its corresponding attribute ",
							translationAttribute.getAlias()));
					errors.rejectValue("translationAttributeAlias", "contest.translation.attributeAlias.null");
				}

			}
		}
	}

	/**
	 * Validate attribute alias.
	 *
	 * @param attributeAlias the alias
	 * @param errors         the errors
	 */
	private void validateAttributeAlias(final String attributeAlias, final Set<String> attributesAlias, final Errors errors) {

		if (attributeAlias == null) {
			LogUtil.error("Translation attribute alias is null.");
			errors.rejectValue("translationAttributeAlias", "contest.translation.attributeAlias.null");

			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(attributeAlias)) {
			LogUtil.error("Translation alias contains illegal character.");
			errors.rejectValue("translationAttributeAlias", "contest.translation.attributeAlias.contains.illegal.character");
			return;
		}

		final String trimAttributeAlias = attributeAlias.trim();

		if (trimAttributeAlias.length() > ATTRIBUTE_ALIAS_MAX_LENGTH) {
			LogUtil.error("Translation attribute alias is too long.");
			errors.rejectValue("translationAttributeAlias", "contest.translation.attributeAlias.tooLong");
		}

		final String withoutHtmlTags = trimAttributeAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimAttributeAlias.length()) {
			LogUtil.error("No html tags allowed in translation attribute alias: " + trimAttributeAlias);
			errors.rejectValue("translationAttributeAlias", "contest.translation.attributeAlias.htmlTags");
		}

		if (!attributesAlias.contains(trimAttributeAlias)) {
			LogUtil.error("Translation attribute alias does not match with any attribute alias");
			errors.rejectValue("translationAttributeAlias", "contest.translation.attributeAlias.tooLong");
		}

	}

	private void validateAttributeExtraDataValues(final String attributeForTranslationExtraDataType,
			final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes, final List<AttributeExtraDataValueRESTData> attributeExtraDataValues,
			final Errors errors) {

		// Get the number of extraDataType values defined in the contest for
		// the attribute extraDataType.
		final List<ExtraDataTypeValueRESTData> contestExtraDataTypeValuesForAttrType = extraDataTypes.get(attributeForTranslationExtraDataType);

		if (isEmpty(contestExtraDataTypeValuesForAttrType)) {
			LogUtil.error(
					"Translation for attribute extra data type not present in contest extraDataTypes : " + attributeForTranslationExtraDataType);
			errors.rejectValue("translationsAttributeExtraDataType", "contest.translations.attributeExtraDataType.notFound");

			return;
		}

		if (contestExtraDataTypeValuesForAttrType.size() != attributeExtraDataValues.size()) {
			LogUtil.error("Translation attribute extra data values number does not match with contest extra data types number for extraDataType: "
					+ attributeForTranslationExtraDataType);
			LogUtil.error(String.format("contest ExtraDataTypes : %d, attributeExtraDataValues: %d", contestExtraDataTypeValuesForAttrType.size(),
					attributeExtraDataValues.size()));
			errors.rejectValue("translationsAttributeExtraDataValues",
					"contest.translations.attributeExtraDataValues.not.match.contestExtraDataTypes");

			return;
		}

		final List<String> texts = attributeExtraDataValues.stream().map(AttributeExtraDataValueRESTData::getText).collect(Collectors.toList());

		for (String extraDataValue : texts) {

			if (extraDataValue == null) {
				LogUtil.error("Translation attribute alias is null.");
				errors.rejectValue("translationAttributeExtraDataValue", "contest.translation.attributeExtraDataValue.null");
				return;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataValue)) {
				LogUtil.error("Translation attribute extra data value contains illegal character.");
				errors.rejectValue("translationAttributeExtraDataValue", "contest.translation.attributeExtraDataValue.contains.illegal.character");
				return;
			}

			extraDataValue = extraDataValue.trim();

			if (extraDataValue.length() > ATTRIBUTE_EXTRA_DATA_VALUES_MAX_LENGTH) {
				LogUtil.error("Translation attribute extra data value is too long.");
				errors.rejectValue("translationAttributeExtraDataValue", "contest.translation.attributeExtraDataValue.tooLong");
			}

			final String withoutHtmlTags = extraDataValue.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
			if (withoutHtmlTags.length() != extraDataValue.length()) {
				LogUtil.error("No html tags allowed: " + extraDataValue);
				errors.rejectValue("translationAttributeExtraDataValue", "contest.translation.attributeExtraDataValue.htmlTags");
			}

		}
	}

	/**
	 * Check that translations exist and correspond to the number of attributes
	 *
	 * @param requestAttributes             the attributes to validate
	 * @param translationResourceAttributes the translations to validate
	 * @param errors                        the errors holder object
	 * @return the validation result
	 */
	private boolean validateAttributesExistenceAndSize(final List<AttributeRESTData> requestAttributes,
			final List<AttributeRESTData> translationResourceAttributes, final Errors errors) {

		if (isEmpty(requestAttributes) || isEmpty(translationResourceAttributes)) {
			return false;
		}

		if (requestAttributes.size() != translationResourceAttributes.size()) {
			LogUtil.error("Contest attributes translations number do not match with request attributes number");
			errors.rejectValue("translationAttributes", "contest.translation.attributes.invalid.count");
			return false;
		}

		return true;
	}
}
