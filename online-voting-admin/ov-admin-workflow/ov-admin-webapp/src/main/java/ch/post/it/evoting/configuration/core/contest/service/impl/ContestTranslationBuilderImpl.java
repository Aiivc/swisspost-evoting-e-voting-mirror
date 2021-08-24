/*
 * (c) Copyright 2021 Swiss Post Ltd.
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

		Set<ContestTranslation> contestTranslations = new HashSet<>();

		for (ContestTranslationRESTResource contestTranslationResource : contestTranslationResources) {

			buildBasicFieldsTranslations(contestId, contestTranslationResource, contestTranslations);

			buildExtraDataTypeTranslations(updateContestRequest, contestTranslationResource, contestTranslations);

			buildQuestionsTranslations(updateContestRequest, contestTranslationResource, contestTranslations);

			buildAttributesDataTranslations(updateContestRequest, contestTranslationResource, contestTranslations);
		}

		return contestTranslations;
	}

	private void buildExtraDataTypeTranslations(UpdateContestRequest updateContestRequest, ContestTranslationRESTResource contestTranslationResource,
			Set<ContestTranslation> contestTranslations) {

		Set<ExtraDataTypeValue> extraDataTypeValues = updateContestRequest.getExtraDataTypeValues();
		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypeValuesTranslations = contestTranslationResource.getExtraDataTypes();

		for (ExtraDataTypeValue extraDataTypeValue : extraDataTypeValues) {

			ContestTranslation ExtraDataTypeValueDataTranslation = new ContestTranslation();
			ExtraDataTypeValueDataTranslation.setId(PrimaryKeyGenerator.generate());
			ExtraDataTypeValueDataTranslation.setObjectId(extraDataTypeValue.getId());
			ExtraDataTypeValueDataTranslation.setTranslationKey(ContestTranslationKey.EXTRA_DATA_TYPE_VALUE.getTranslationKey());
			String translationValue = extraDataTypeValuesTranslations.get(extraDataTypeValue.getType()).get(extraDataTypeValue.getOrder()).getName();
			ExtraDataTypeValueDataTranslation.setTranslationValue(translationValue);
			ExtraDataTypeValueDataTranslation.setLocaleTag(contestTranslationResource.getLocale());
			contestTranslations.add(ExtraDataTypeValueDataTranslation);
		}
	}

	private void buildQuestionsTranslations(UpdateContestRequest updateContestRequest, ContestTranslationRESTResource contestTranslationResource,
			Set<ContestTranslation> contestTranslations) {

		Set<Question> questions = updateContestRequest.getQuestions();

		List<QuestionRESTData> questionsTranslations = contestTranslationResource.getQuestions();

		String locale = contestTranslationResource.getLocale();

		for (Question question : questions) {

			for (QuestionRESTData questionRESTData : questionsTranslations) {

				if (question.getAttribute().getAlias().equals(questionRESTData.getAlias())) {
					ContestTranslation blankAttributeDataTranslation = new ContestTranslation();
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

		ContestTranslation contestTitleTranslation = new ContestTranslation();
		contestTitleTranslation.setId(PrimaryKeyGenerator.generate());
		contestTitleTranslation.setObjectId(contestId);
		contestTitleTranslation.setTranslationKey(ContestTranslationKey.TITLE.getTranslationKey());
		contestTitleTranslation.setTranslationValue(contestTranslationResource.getTitle());
		contestTitleTranslation.setLocaleTag(contestTranslationResource.getLocale());
		contestTranslations.add(contestTitleTranslation);

		ContestTranslation contestDescriptionTranslation = new ContestTranslation();
		contestDescriptionTranslation.setId(PrimaryKeyGenerator.generate());
		contestDescriptionTranslation.setObjectId(contestId);
		contestDescriptionTranslation.setTranslationKey(ContestTranslationKey.DESCRIPTION.getTranslationKey());
		contestDescriptionTranslation.setTranslationValue(contestTranslationResource.getDescription());
		contestDescriptionTranslation.setLocaleTag(contestTranslationResource.getLocale());
		contestTranslations.add(contestDescriptionTranslation);

		ContestTranslation contestExplanationTextTranslation = new ContestTranslation();
		contestExplanationTextTranslation.setId(PrimaryKeyGenerator.generate());
		contestExplanationTextTranslation.setObjectId(contestId);
		contestExplanationTextTranslation.setTranslationKey(ContestTranslationKey.EXPLANATION_TEXT.getTranslationKey());
		contestExplanationTextTranslation.setTranslationValue(contestTranslationResource.getExplanationText());
		contestExplanationTextTranslation.setLocaleTag(contestTranslationResource.getLocale());
		contestTranslations.add(contestExplanationTextTranslation);
	}

	private void buildAttributesDataTranslations(final UpdateContestRequest updateContestRequest,
			final ContestTranslationRESTResource contestTranslationResource, final Set<ContestTranslation> contestTranslations) {

		Set<Attribute> attributes = updateContestRequest.getAttributes();

		List<AttributeRESTData> attributesTranslations = contestTranslationResource.getAttributes();

		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypesTranslations = contestTranslationResource.getExtraDataTypes();

		String locale = contestTranslationResource.getLocale();

		buildAttributesDataTranslations(attributes, attributesTranslations, extraDataTypesTranslations, locale, contestTranslations);

	}

	private void buildAttributesDataTranslations(final Set<Attribute> attributes, final List<AttributeRESTData> attributesTranslations,
			Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypesTranslations, String locale,
			final Set<ContestTranslation> contestTranslations) {

		for (Attribute attribute : attributes) {

			AttributeRESTData attributeTranslation = attributesTranslations.get(attribute.getOrder());

			buildAttributeDataTranslations(attribute, attributeTranslation, locale, contestTranslations);

			buildAttributesDataTranslations(attribute.getStructureRelations(), attributeTranslation.getChildren(), extraDataTypesTranslations, locale,
					contestTranslations);
		}
	}

	private void buildAttributeDataTranslations(final Attribute attribute, final AttributeRESTData attributeTranslation, String locale,
			final Set<ContestTranslation> contestTranslations) {

		for (AttributeData attributeDataValue : attribute.getAttributeData()) {
			ContestTranslation attributeDataTranslation = new ContestTranslation();
			attributeDataTranslation.setId(PrimaryKeyGenerator.generate());
			attributeDataTranslation.setObjectId(attribute.getId());
			String translationKey = attributeDataValue.getExtraDataTypeValue().getValue();
			String translationValue = attributeTranslation.getAttributeExtraDataValues().get(attributeDataValue.getExtraDataTypeValue().getOrder())
					.getText();
			attributeDataTranslation.setTranslationKey(translationKey);
			attributeDataTranslation.setTranslationValue(translationValue);
			attributeDataTranslation.setLocaleTag(locale);
			contestTranslations.add(attributeDataTranslation);
		}

	}

}
