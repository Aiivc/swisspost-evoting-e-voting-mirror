/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.contest.ContestTranslationKey;
import ch.post.it.evoting.backoffice.election.information.contest.SystemExtraDataTypes;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestTranslationRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.service.ContestTranslationBuilder;

/**
 * The Class PrefectTranslationBuilderImpl.
 */
@Component
public class ContestTranslationBuilderImpl implements ContestTranslationBuilder {

	/**
	 * Builds the translation.
	 *
	 * @param contestId                   the contest id
	 * @param updateContestRequest        the update contest request
	 * @param contestTranslationResources the contest translation resources
	 * @return the sets the
	 */
	@Override
	public Set<ContestTranslation> buildTranslation(final String contestId, final UpdateContestRequest updateContestRequest,
			final List<ContestTranslationRESTResource> contestTranslationResources) {

		final Set<ContestTranslation> contestTranslations = new HashSet<>();

		for (final ContestTranslationRESTResource contestTranslationResource : contestTranslationResources) {

			buildBasicFieldsTranslations(contestId, contestTranslationResource, contestTranslations);

			buildExtraDataTypeTranslations(updateContestRequest, contestTranslationResource, contestTranslations);

			buildQuestionsTranslations(updateContestRequest, contestTranslationResource, contestTranslations);

			buildAttributesDataTranslations(updateContestRequest, contestTranslationResource, contestTranslations);
		}

		return contestTranslations;
	}

	private void buildExtraDataTypeTranslations(final UpdateContestRequest updateContestRequest, final ContestTranslationRESTResource contestTranslationResource,
			final Set<ContestTranslation> contestTranslations) {

		final Set<ExtraDataTypeValue> extraDataTypeValues = updateContestRequest.getExtraDataTypeValues();
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypeValuesTranslations = contestTranslationResource.getExtraDataTypes();

		for (final ExtraDataTypeValue extraDataTypeValue : extraDataTypeValues) {

			final ContestTranslation ExtraDataTypeValueDataTranslation = new ContestTranslation();
			ExtraDataTypeValueDataTranslation.setId(PrimaryKeyGenerator.generate());
			ExtraDataTypeValueDataTranslation.setObjectId(extraDataTypeValue.getId());
			ExtraDataTypeValueDataTranslation.setTranslationKey(ContestTranslationKey.EXTRA_DATA_TYPE_VALUE.getTranslationKey());
			final String translationValue = extraDataTypeValuesTranslations.get(extraDataTypeValue.getType()).get(extraDataTypeValue.getOrder()).getName();
			ExtraDataTypeValueDataTranslation.setTranslationValue(translationValue);
			ExtraDataTypeValueDataTranslation.setLocaleTag(contestTranslationResource.getLocale());
			contestTranslations.add(ExtraDataTypeValueDataTranslation);
		}
	}

	private void buildQuestionsTranslations(final UpdateContestRequest updateContestRequest, final ContestTranslationRESTResource contestTranslationResource,
			final Set<ContestTranslation> contestTranslations) {

		final Set<Question> questions = updateContestRequest.getQuestions();

		final List<QuestionRESTData> questionsTranslations = contestTranslationResource.getQuestions();

		final String locale = contestTranslationResource.getLocale();

		for (final Question question : questions) {

			for (final QuestionRESTData questionRESTData : questionsTranslations) {

				if (question.getAttribute().getAlias().equals(questionRESTData.getAlias())) {
					final ContestTranslation blankAttributeDataTranslation = new ContestTranslation();
					blankAttributeDataTranslation.setId(PrimaryKeyGenerator.generate());
					blankAttributeDataTranslation.setObjectId(question.getBlankAttribute().getId());
					blankAttributeDataTranslation.setTranslationKey(SystemExtraDataTypes.BLANK.name());
					blankAttributeDataTranslation.setTranslationValue(questionRESTData.getBlankText());
					blankAttributeDataTranslation.setLocaleTag(locale);
					contestTranslations.add(blankAttributeDataTranslation);
					break;
				}
			}
		}
	}

	/**
	 * Builds the basic fields translations.
	 *
	 * @param contestId                  the contest id
	 * @param contestTranslationResource the prefect translation resource
	 * @param contestTranslations        the contest translations
	 */
	private void buildBasicFieldsTranslations(final String contestId, final ContestTranslationRESTResource contestTranslationResource,
			final Set<ContestTranslation> contestTranslations) {

		final ContestTranslation contestTitleTranslation = new ContestTranslation();
		contestTitleTranslation.setId(PrimaryKeyGenerator.generate());
		contestTitleTranslation.setObjectId(contestId);
		contestTitleTranslation.setTranslationKey(ContestTranslationKey.TITLE.getTranslationKey());
		contestTitleTranslation.setTranslationValue(contestTranslationResource.getTitle());
		contestTitleTranslation.setLocaleTag(contestTranslationResource.getLocale());
		contestTranslations.add(contestTitleTranslation);

		final ContestTranslation contestDescriptionTranslation = new ContestTranslation();
		contestDescriptionTranslation.setId(PrimaryKeyGenerator.generate());
		contestDescriptionTranslation.setObjectId(contestId);
		contestDescriptionTranslation.setTranslationKey(ContestTranslationKey.DESCRIPTION.getTranslationKey());
		contestDescriptionTranslation.setTranslationValue(contestTranslationResource.getDescription());
		contestDescriptionTranslation.setLocaleTag(contestTranslationResource.getLocale());
		contestTranslations.add(contestDescriptionTranslation);

		final ContestTranslation contestExplanationTextTranslation = new ContestTranslation();
		contestExplanationTextTranslation.setId(PrimaryKeyGenerator.generate());
		contestExplanationTextTranslation.setObjectId(contestId);
		contestExplanationTextTranslation.setTranslationKey(ContestTranslationKey.EXPLANATION_TEXT.getTranslationKey());
		contestExplanationTextTranslation.setTranslationValue(contestTranslationResource.getExplanationText());
		contestExplanationTextTranslation.setLocaleTag(contestTranslationResource.getLocale());
		contestTranslations.add(contestExplanationTextTranslation);
	}

	private void buildAttributesDataTranslations(final UpdateContestRequest updateContestRequest,
			final ContestTranslationRESTResource contestTranslationResource, final Set<ContestTranslation> contestTranslations) {

		final Set<Attribute> attributes = updateContestRequest.getAttributes();

		final List<AttributeRESTData> attributesTranslations = contestTranslationResource.getAttributes();

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypesTranslations = contestTranslationResource.getExtraDataTypes();

		final String locale = contestTranslationResource.getLocale();

		buildAttributesDataTranslations(attributes, attributesTranslations, extraDataTypesTranslations, locale, contestTranslations);

	}

	private void buildAttributesDataTranslations(final Set<Attribute> attributes, final List<AttributeRESTData> attributesTranslations,
			final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypesTranslations, final String locale,
			final Set<ContestTranslation> contestTranslations) {

		for (final Attribute attribute : attributes) {

			final AttributeRESTData attributeTranslation = attributesTranslations.get(attribute.getOrder());

			buildAttributeDataTranslations(attribute, attributeTranslation, locale, contestTranslations);

			buildAttributesDataTranslations(attribute.getStructureRelations(), attributeTranslation.getChildren(), extraDataTypesTranslations, locale,
					contestTranslations);
		}
	}

	private void buildAttributeDataTranslations(final Attribute attribute, final AttributeRESTData attributeTranslation, final String locale,
			final Set<ContestTranslation> contestTranslations) {

		for (final AttributeData attributeDataValue : attribute.getAttributeData()) {
			final ContestTranslation attributeDataTranslation = new ContestTranslation();
			attributeDataTranslation.setId(PrimaryKeyGenerator.generate());
			attributeDataTranslation.setObjectId(attribute.getId());
			final String translationKey = attributeDataValue.getExtraDataTypeValue().getValue();
			final String translationValue = attributeTranslation.getAttributeExtraDataValues().get(attributeDataValue.getExtraDataTypeValue().getOrder())
					.getText();
			attributeDataTranslation.setTranslationKey(translationKey);
			attributeDataTranslation.setTranslationValue(translationValue);
			attributeDataTranslation.setLocaleTag(locale);
			contestTranslations.add(attributeDataTranslation);
		}

	}

}
