/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestTranslationRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.transformer.AttributesTransformer;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.AttributeImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ExtraDataTypeValueImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ExtraDataValueImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.QuestionImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.TranslationImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.TranslationTextImport;

/**
 * The Class VotationDataImportTransformer.
 */
@Component
class ContestDataImportTransformer {

	AttributesTransformer attributesTransformer = new AttributesTransformer();

	/**
	 * From import to contest create request.
	 *
	 * @param contestImport   the contest import
	 * @param electionEventId the election event id
	 * @return the creates the update contest rest request
	 */
	public CreateUpdateContestRESTRequest fromImportToContestCreateRequest(final ContestImport contestImport, final String electionEventId) {

		// Create Votations
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = new CreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setTitle(contestImport.getTitle());
		createUpdateContestRESTRequest.setAlias(contestImport.getAlias());
		createUpdateContestRESTRequest.setDescription(contestImport.getDescription());
		createUpdateContestRESTRequest.setExplanationText(contestImport.getExplanationText());
		createUpdateContestRESTRequest.setTemplate(contestImport.getTemplate());
		createUpdateContestRESTRequest.setMode("create");
		createUpdateContestRESTRequest.setElectionEventId(electionEventId);
		createUpdateContestRESTRequest.setFullBlank(contestImport.getFullBlank());
		createUpdateContestRESTRequest.setAttributes(transformAtrtibuteImportToAttributeRequestData(contestImport.getAttributes()));
		createUpdateContestRESTRequest.setQuestions(transformQuestionImportToQuestionRequestData(contestImport.getQuestions()));
		createUpdateContestRESTRequest.setExtraDataTypes(transformExtraDataTypesImportToExtraDataTypeRequestData(contestImport.getExtraDataTypes()));

		return createUpdateContestRESTRequest;
	}

	private Map<String, List<ExtraDataTypeValueRESTData>> transformExtraDataTypesImportToExtraDataTypeRequestData(
			final Map<String, List<ExtraDataTypeValueImport>> extraDataTypes) {

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypesRequestData = new HashMap<>();

		for (final Map.Entry<String, List<ExtraDataTypeValueImport>> entry : extraDataTypes.entrySet()) {
			final List<ExtraDataTypeValueImport> extraDataTypeValues = entry.getValue();
			final List<ExtraDataTypeValueRESTData> extraDataTypeValuesRequestData = new ArrayList<>();
			for (final ExtraDataTypeValueImport extraDataTypeValueImport : extraDataTypeValues) {
				final ExtraDataTypeValueRESTData extraDataTypeValueRequestData = new ExtraDataTypeValueRESTData();
				extraDataTypeValueRequestData.setName(extraDataTypeValueImport.getName());
				extraDataTypeValueRequestData.setKey(extraDataTypeValueImport.getKey());
				extraDataTypeValuesRequestData.add(extraDataTypeValueRequestData);
			}
			extraDataTypesRequestData.put(entry.getKey(), extraDataTypeValuesRequestData);
		}

		return extraDataTypesRequestData;
	}

	private List<QuestionRESTData> transformQuestionImportToQuestionRequestData(final List<QuestionImport> questions) {

		final List<QuestionRESTData> questionsRequestData = new ArrayList<>();

		for (final QuestionImport questionImport : questions) {
			final QuestionRESTData questionRequestData = new QuestionRESTData();
			questionRequestData.setAlias(questionImport.getAlias());
			questionRequestData.setBlankText(questionImport.getBlankText());
			questionRequestData.setMax(questionImport.getMax());
			questionRequestData.setMin(questionImport.getMin());
			questionRequestData.setAccumulation(questionImport.getAccumulation());
			questionRequestData.setFusions(questionImport.getFusions());
			questionRequestData.setWriteIn(questionImport.getWriteIn());
			final List<String> choices = new ArrayList<>();
			for (final String choiceAlias : questionImport.getChoices()) {
				choices.add(choiceAlias);
			}
			questionRequestData.setChoices(choices);
			questionsRequestData.add(questionRequestData);
		}

		return questionsRequestData;
	}

	private List<AttributeRESTData> transformAtrtibuteImportToAttributeRequestData(final List<AttributeImport> attributes) {

		final List<AttributeRESTData> attributesRequestData = new ArrayList<>();
		if (attributes != null) {
			for (final AttributeImport attributeImport : attributes) {
				final AttributeRESTData attributeRequestData = new AttributeRESTData();
				attributeRequestData.setAlias(attributeImport.getAlias());
				attributeRequestData.setExtraDataType(attributeImport.getExtraDataType());
				final List<AttributeExtraDataValueRESTData> attributeExtraDataValues = new ArrayList<>();
				for (final ExtraDataValueImport extraDataValueImport : attributeImport.getExtraDataValues()) {
					final AttributeExtraDataValueRESTData attributeExtraDataValueRequest = new AttributeExtraDataValueRESTData();
					attributeExtraDataValueRequest.setText(extraDataValueImport.getText());
					attributeExtraDataValues.add(attributeExtraDataValueRequest);
				}
				attributeRequestData.setAttributeExtraDataValues(attributeExtraDataValues);
				final List<AttributeRESTData> children = transformAtrtibuteImportToAttributeRequestData(attributeImport.getChildren());
				attributeRequestData.setChildren(children);
				attributesRequestData.add(attributeRequestData);
			}
		}
		return attributesRequestData;
	}

	/**
	 * From import to contest update request.
	 *
	 * @param contestImport      the contest import
	 * @param electionEventId    the election event id
	 * @param translationImports the translation imports
	 * @return the creates the update contest rest request
	 */
	public CreateUpdateContestRESTRequest fromImportToContestUpdateRequest(final ContestImport contestImport, final String electionEventId,
			final List<TranslationImport> translationImports) {

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = new CreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setTitle(contestImport.getTitle());
		createUpdateContestRESTRequest.setAlias(contestImport.getAlias());
		createUpdateContestRESTRequest.setDescription(contestImport.getDescription());
		createUpdateContestRESTRequest.setExplanationText(contestImport.getExplanationText());
		createUpdateContestRESTRequest.setTemplate(contestImport.getTemplate());
		createUpdateContestRESTRequest.setMode("update");
		createUpdateContestRESTRequest.setElectionEventId(electionEventId);
		createUpdateContestRESTRequest.setFullBlank(contestImport.getFullBlank());
		createUpdateContestRESTRequest.setAttributes(transformAtrtibuteImportToAttributeRequestData(contestImport.getAttributes()));
		createUpdateContestRESTRequest.setQuestions(transformQuestionImportToQuestionRequestData(contestImport.getQuestions()));
		createUpdateContestRESTRequest.setExtraDataTypes(transformExtraDataTypesImportToExtraDataTypeRequestData(contestImport.getExtraDataTypes()));

		// Create Translations
		if (translationImports == null) {
			return createUpdateContestRESTRequest;
		}

		transformTranslation(contestImport, translationImports, createUpdateContestRESTRequest);

		return createUpdateContestRESTRequest;
	}

	/**
	 * Transform translation.
	 *
	 * @param contestImport                  the contest import
	 * @param translationImports             the translation imports
	 * @param createUpdateContestRESTRequest the create update contest rest request
	 */
	private void transformTranslation(final ContestImport contestImport, final List<TranslationImport> translationImports,
			final CreateUpdateContestRESTRequest createUpdateContestRESTRequest) {

		for (final TranslationImport translationImport : translationImports) {

			if (!translationImport.getEntityId().equals(contestImport.getEntityId())) {
				continue;
			}

			final ContestTranslationRESTResource contestTranslationResource = new ContestTranslationRESTResource();

			// Basic Fields Translations
			contestTranslationResource.setLocale(translationImport.getLocale());
			final TranslationTextImport translationTextImport = translationImport.getTexts();
			contestTranslationResource.setTitle(translationTextImport.getTitle());
			contestTranslationResource.setDescription(translationTextImport.getDescription());
			contestTranslationResource.setExplanationText(translationTextImport.getExplanationText());

			transformExtraDataTypeTranslation(contestImport.getExtraDataTypes(), translationTextImport.getExtraDataTypes(),
					contestTranslationResource);
			transformAttributeTranslation(contestImport.getAttributes(), translationTextImport.getAttributes(), contestTranslationResource);
			transformQuestionTranslation(contestImport.getQuestions(), translationTextImport.getQuestions(), contestTranslationResource);

			createUpdateContestRESTRequest.getTranslations().add(contestTranslationResource);
		}
	}

	private void transformExtraDataTypeTranslation(final Map<String, List<ExtraDataTypeValueImport>> extraDataTypes,
			final Map<String, List<ExtraDataTypeValueImport>> extraDataTypeTranslations, final ContestTranslationRESTResource contestTranslationResource) {
		if (extraDataTypes != null) {
			final Map<String, List<ExtraDataTypeValueRESTData>> importedExtraDataTypes = new HashMap<>();
			contestTranslationResource.setExtraDataTypes(importedExtraDataTypes);

			final Set<String> extraDataTypeKeys = extraDataTypes.keySet();

			for (final String key : extraDataTypeKeys) {

				final List<ExtraDataTypeValueImport> extraDataTypeValueTranslations = extraDataTypeTranslations.get(key);

				if (extraDataTypeValueTranslations != null) {

					final List<ExtraDataTypeValueRESTData> extraDataTypeValuesRequestData = new ArrayList<>();

					for (final ExtraDataTypeValueImport extraDataTypeValueImport : extraDataTypeValueTranslations) {
						final ExtraDataTypeValueRESTData extraDataTypeValueRequestData = new ExtraDataTypeValueRESTData();
						extraDataTypeValueRequestData.setName(extraDataTypeValueImport.getName());
						extraDataTypeValueRequestData.setKey(extraDataTypeValueImport.getKey());
						extraDataTypeValuesRequestData.add(extraDataTypeValueRequestData);
					}
					importedExtraDataTypes.put(key, extraDataTypeValuesRequestData);

				} else {

					LogUtil.warn("Import: Not found translation extraDataType: " + key);
				}
			}

		}
	}

	private void transformAttributeTranslation(final List<AttributeImport> attributes, final List<AttributeImport> attributesTranslation,
			final ContestTranslationRESTResource contestTranslationResource) {

		final List<AttributeRESTData> attributesRequestData = new ArrayList<>();
		contestTranslationResource.setAttributes(attributesRequestData);

		transformAttributeTranslationAndAddToParent(attributes, attributesTranslation, contestTranslationResource.getAttributes());

	}

	private void transformAttributeTranslationAndAddToParent(final List<AttributeImport> attributes, final List<AttributeImport> attributesTranslation,
			final List<AttributeRESTData> parentSet) {
		if (attributesTranslation != null) {

			for (int i = 0; i < attributesTranslation.size(); i++) {

				final AttributeRESTData attribute = new AttributeRESTData();
				attribute.setAlias(attributes.get(i).getAlias());

				final List<AttributeExtraDataValueRESTData> attributeExtraDataValues = new ArrayList<>();
				attribute.setAttributeExtraDataValues(attributeExtraDataValues);

				for (final ExtraDataValueImport extraDataValueImportTranslation : attributesTranslation.get(i).getExtraDataValues()) {
					final AttributeExtraDataValueRESTData attributeExtraDataValueRequest = new AttributeExtraDataValueRESTData();
					attributeExtraDataValueRequest.setText(extraDataValueImportTranslation.getText());
					attribute.getAttributeExtraDataValues().add(attributeExtraDataValueRequest);
				}

				final List<AttributeRESTData> childrenAttributeRequestData = new ArrayList<>();
				attribute.setChildren(childrenAttributeRequestData);

				transformAttributeTranslationAndAddToParent(attributes.get(i).getChildren(), attributesTranslation.get(i).getChildren(),
						attribute.getChildren());

				parentSet.add(attribute);

			}
		}
	}

	/**
	 * Transform question translation.
	 *
	 * @param questions                  the contest import
	 * @param questionTranslations       the translation text import
	 * @param contestTranslationResource the contest translation resource
	 */
	private void transformQuestionTranslation(final List<QuestionImport> questions, final List<QuestionImport> questionTranslations,
			final ContestTranslationRESTResource contestTranslationResource) {

		if (questionTranslations != null) {
			final List<QuestionRESTData> questionsRequestData = new ArrayList<>();
			contestTranslationResource.addQuestions(questionsRequestData);

			for (int i = 0; i < questionTranslations.size(); i++) {

				final QuestionRESTData question = new QuestionRESTData();
				question.setBlankText(questionTranslations.get(i).getBlankText());
				question.setAlias(questions.get(i).getAlias());
				contestTranslationResource.getQuestions().add(question);
			}
		}
	}

}
