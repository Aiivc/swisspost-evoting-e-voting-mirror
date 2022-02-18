/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.contest.SystemExtraDataTypes;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;

@Component
public class AttributeTranslator {

	private static final Comparator<AttributeData> ATTRIBUTE_DATA_COMPARATOR = (dataValue1, dataValue2) ->
			(dataValue1.getExtraDataTypeValue() == null ? -1 : dataValue1.getExtraDataTypeValue().getOrder()) - (
					dataValue2.getExtraDataTypeValue() == null ? -1 : dataValue2.getExtraDataTypeValue().getOrder());

	/**
	 * Translates attribute data.
	 */
	public Attribute translate(final Attribute attribute, final Locale locale) {

		final Attribute translatedAttribute = new Attribute();
		translatedAttribute.setId(attribute.getId());
		translatedAttribute.setAlias(attribute.getAlias());
		translatedAttribute.setContest(attribute.getContest());
		translatedAttribute.setOrder(attribute.getOrder());
		translatedAttribute.setLanguageTag(locale.toLanguageTag());

		final List<ContestTranslation> translations = attribute.getContest().getContestTranslations().stream()
				.filter(contestTranslation -> locale.toLanguageTag().equals(contestTranslation.getLocaleTag()) && attribute.getId()
						.equals(contestTranslation.getObjectId())).collect(Collectors.toList());

		if (translations.isEmpty()) {
			return null;
		}

		translateAttributeFields(translatedAttribute, attribute, translations);
		return translatedAttribute;
	}

	private void translateAttributeFields(final Attribute translatedAttribute, final Attribute attribute, final List<ContestTranslation> translations) {

		final List<AttributeData> attributeDataList = new ArrayList<>(attribute.getAttributeData());
		attributeDataList.sort(ATTRIBUTE_DATA_COMPARATOR);

		for (final AttributeData attributeData : attributeDataList) {

			final AttributeData translatedAttributeData = new AttributeData();
			translatedAttributeData.setId(attributeData.getId());

			final ExtraDataTypeValue extraDataTypeValue = attributeData.getExtraDataTypeValue();

			final String key;
			if (extraDataTypeValue != null) {
				key = extraDataTypeValue.getValue();
			} else {
				key = SystemExtraDataTypes.BLANK.name();
			}

			translatedAttributeData.setExtraDataTypeValue(extraDataTypeValue);
			translatedAttributeData.setValue(findTranslationValue(translations, key));

			translatedAttribute.getAttributeData().add(translatedAttributeData);
		}

	}

	private String findTranslationValue(final List<ContestTranslation> attributeTranslations, final String key) {
		for (final ContestTranslation translation : attributeTranslations) {
			if (translation.getTranslationKey().equals(key)) {
				return translation.getTranslationValue();
			}
		}
		return null;
	}

}
