/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static io.jsonwebtoken.lang.Collections.isEmpty;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

@Component
public class ContestAttributesValidator {

	private static final String ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME = "attributeExtraDataType";

	/**
	 * The Constant ATTRIBUTE_ALIAS_MAX_LENGTH.
	 */
	private static final int ATTRIBUTE_ALIAS_MAX_LENGTH = 50;

	/**
	 * The Constant ATTRIBUTE_EXTRA_DATA_TYPE_MAX_LENGTH.
	 */
	private static final int ATTRIBUTE_EXTRA_DATA_TYPE_MAX_LENGTH = 50;

	/**
	 * The Constant ATTRIBUTE_EXTRA_DATA_VALUES_MAX_LENGTH.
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
	 * The contest fieldStrictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate contest attributes.
	 *
	 * @param extraDataTypes the extra data type set.
	 * @param attributes     the attributes to validate.
	 * @param errors         the errors.
	 */
	void validate(final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes, final List<AttributeRESTData> attributes, final Errors errors) {

		final Set<String> extraDataTypeNames = extraDataTypes.keySet();

		for (final AttributeRESTData attributeData : attributes) {

			validateAttributeAlias(attributeData.getAlias(), errors);

			validateAttributeExtraDataType(extraDataTypeNames, attributeData.getExtraDataType(), errors);

			if (!errors.hasFieldErrors(ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME)) {
				validateAttributeExtraDataValues(attributeData.getAttributeExtraDataValues(), attributeData.getExtraDataType(), extraDataTypes,
						errors);
			}
		}

		validateAttributesAliasesUniqueness(attributes, errors);
	}

	private void validateAttributesAliasesUniqueness(final List<AttributeRESTData> attributes, final Errors errors) {

		final Set<String> uniqueAliases = new HashSet<>();

		if (attributes == null || attributes.isEmpty()) {
			return;
		}

		for (final AttributeRESTData attributeData : attributes) {
			final String attributeAlias = attributeData.getAlias();

			final boolean isUnique = uniqueAliases.add(attributeAlias);

			if (!isUnique) {
				LogUtil.error("Attribute alias is not unique: " + attributeAlias);
				errors.rejectValue("attributeAlias", "contest.attributeAlias.notUnique");
			}
		}

	}

	/**
	 * Validate attribute alias.
	 *
	 * @param attributeAlias the alias.
	 * @param errors         the errors.
	 */
	private void validateAttributeAlias(final String attributeAlias, final Errors errors) {

		if (StringUtils.isEmpty(attributeAlias)) {
			LogUtil.error("Attribute alias is null.");
			errors.rejectValue("attributeAlias", "contest.attributeAlias.null");
			return;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(attributeAlias)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("attributeAlias", "contest.attributeAlias.contains.illegal.character");
			return;
		}

		final String trimAttributeAlias = attributeAlias.trim();

		if (trimAttributeAlias.length() > ATTRIBUTE_ALIAS_MAX_LENGTH) {
			LogUtil.error("Attribute alias is too long.");
			errors.rejectValue("attributeAlias", "contest.attributeAlias.tooLong");
		}

		final String withoutHtmlTags = trimAttributeAlias.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimAttributeAlias.length()) {
			LogUtil.error("No html tags allowed: " + trimAttributeAlias);
			errors.rejectValue("attributeAlias", "contest.attributeAlias.htmlTags");
		}
	}

	/**
	 * Validate attribute extra data type.
	 *
	 * @param contestExtraDataTypes  the available extraDataTypes in this contest.
	 * @param attributeExtraDataType the attribute extra data type.
	 * @param errors                 the object for storing the errors.
	 */
	private void validateAttributeExtraDataType(final Set<String> contestExtraDataTypes, final String attributeExtraDataType, final Errors errors) {

		if (StringUtils.isEmpty(attributeExtraDataType)) {
			LogUtil.error("Attribute extra data type is null.");
			errors.rejectValue(ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME, "contest.attributeExtraDataType.null");
			return;
		}

		final String trimAttributeExtraDataType = attributeExtraDataType.trim();

		if (trimAttributeExtraDataType.length() > ATTRIBUTE_EXTRA_DATA_TYPE_MAX_LENGTH) {
			LogUtil.error("Attribute extra data type is too long.");
			errors.rejectValue(ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME, "contest.attributeExtraDataType.tooLong");
			return;
		}

		final String withoutHtmlTags = trimAttributeExtraDataType.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
		if (withoutHtmlTags.length() != trimAttributeExtraDataType.length()) {
			LogUtil.error("No html tags allowed: " + trimAttributeExtraDataType);
			errors.rejectValue(ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME, "contest.attributeExtraDataType.contains.htmlTags");
			return;
		}

		if (!contestExtraDataTypes.contains(trimAttributeExtraDataType)) {
			LogUtil.error("Attribute extra data type is not valid");
			errors.rejectValue(ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME, "contest.attributeExtraDataType.notValid");
		}

	}

	/**
	 * Validates attributeExtraDataValues parameters.
	 *
	 * @param attributeExtraDataValues the attributeExtraDataValues.
	 * @param errors                   the errors holder object.
	 */
	private void validateAttributeExtraDataValues(final List<AttributeExtraDataValueRESTData> attributeExtraDataValues,
			final String attributeExtraDataType, final Map<String, List<ExtraDataTypeValueRESTData>> contestExtraDataTypes, final Errors errors) {

		if (attributeExtraDataValues == null) {
			LogUtil.error("Attribute extraDataValues are null.");
			errors.rejectValue("attributeExtraDataValues", "contest.attributeExtraDataValues.null");

		} else {

			// Get the number of extraDataType values defined in the contest for
			// the attribute extraDataType.
			final List<ExtraDataTypeValueRESTData> contestExtraDataTypeValuesForAttrType = contestExtraDataTypes.get(attributeExtraDataType);

			if (isEmpty(contestExtraDataTypeValuesForAttrType)) {
				LogUtil.error("Attribute extra data type not present in contest extraDataTypes : " + attributeExtraDataType);
				LogUtil.error(String.format("Attribute extra data type : %s ", attributeExtraDataType));
				errors.rejectValue(ATTRIBUTE_EXTRA_DATA_TYPE_FIELD_NAME, "contest.attributeExtraDataType.notFound");

				return;
			}

			if (contestExtraDataTypeValuesForAttrType.size() != attributeExtraDataValues.size()) {
				LogUtil.error("Attribute extra data values number does not match with contest extra data types number for extraDataType: "
						+ attributeExtraDataType);
				LogUtil.error(String.format("contest ExtraDataTypes : %d, attributeExtraDataValues: %d", contestExtraDataTypeValuesForAttrType.size(),
						attributeExtraDataValues.size()));
				errors.rejectValue("attributeExtraDataValues", "contest.attributeExtraDataValues.not.match.contestExtraDataTypes");

				return;
			}

			attributeExtraDataValues.stream().map(AttributeExtraDataValueRESTData::getText).forEach(extraDataValue -> {

				if (StringUtils.isEmpty(extraDataValue)) {
					return;
				}

				if (fieldStrictnessValidator.fieldContainsIllegalCharacter(extraDataValue)) {
					LogUtil.error("Field contains illegal character.");
					errors.rejectValue("attributeExtraDataValue", "contest.attributeExtraDataValue.contains.illegal.character");
					return;
				}

				extraDataValue = extraDataValue.trim();

				if (extraDataValue.length() > ATTRIBUTE_EXTRA_DATA_VALUES_MAX_LENGTH) {
					LogUtil.error("Attribute extra data value text is too long.");
					errors.rejectValue("attributeExtraDataValue", "contest.attributeExtraDataValue.tooLong");
				}

				final String withoutHtmlTags = extraDataValue.replaceAll(HTML_TAGS_REGEX, EMPTY_STRING);
				if (withoutHtmlTags.length() != extraDataValue.length()) {
					LogUtil.error("No html tags allowed in attribute extra data value text: " + extraDataValue);
					errors.rejectValue("attributeExtraDataValue", "contest.attributeExtraDataValue.contains.htmlTags");
				}
			});
		}
	}
}
