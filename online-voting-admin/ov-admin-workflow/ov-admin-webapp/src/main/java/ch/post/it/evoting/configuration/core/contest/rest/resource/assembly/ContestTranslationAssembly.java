/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource.assembly;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.translation.impl.AttributeTranslator;
import ch.post.it.evoting.backoffice.election.information.commons.translation.impl.ContestTranslator;
import ch.post.it.evoting.backoffice.election.information.commons.translation.impl.QuestionTranslator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestTranslationRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;

@Component
public class ContestTranslationAssembly {

	/**
	 * The Constant EMPTY.
	 */
	private static final String EMPTY = "";

	private static final Comparator<Attribute> ATTRIBUTE_COMPARATOR = (typeValue1, typeValue2) -> typeValue1.getOrder() - typeValue2.getOrder();

	@Autowired
	private AttributeTranslator attributeTranslator;

	@Autowired
	private QuestionTranslator questionTranslator;

	@Autowired
	private ContestTranslator contestTranslator;

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * The election event translation service.
	 */
	@Autowired
	private ElectionEventTranslationService electionEventTranslationService;

	/**
	 * Contest translations to resource.
	 *
	 * @param contest         the contest
	 * @param contestResource the contest resource
	 */
	public void contestTranslationsToResource(final Contest contest, final ContestRESTResource contestResource) {

		final List<Locale> locales = electionEventTranslationService.getTranslationLocales(contest.getElectionEvent().getId());

		for (final Locale locale : locales) {

			if (locale.equals(localeService.getCurrentTranslationLocale())) {
				continue;
			}

			final Contest translatedContest = (Contest) contestTranslator.translate(contest, locale);

			if (translatedContest == null) {
				buildEmptyTranslationsForContest(contest, contestResource, locale);
				continue;
			}

			translateAttributes(contest.getAttributes(), locale, translatedContest.getAttributes());

			for (final Question question : contest.getQuestions()) {
				final Question translatedQuestion = questionTranslator.translate(question, locale);
				if (translatedQuestion != null) {
					translatedContest.getQuestions().add(translatedQuestion);
				}
			}
			buildContestTranslations(translatedContest, contestResource, locale);
		}

	}

	private void translateAttributes(final Set<Attribute> attributes, final Locale locale, final Set<Attribute> translatedAttributes) {
		for (final Attribute attribute : attributes) {
			final Attribute translatedAttribute = attributeTranslator.translate(attribute, locale);
			if (translatedAttribute != null) {
				translateAttributes(attribute.getStructureRelations(), locale, translatedAttribute.getStructureRelations());
				translatedAttributes.add(translatedAttribute);
			}
		}
	}

	/**
	 * Builds the empty translations for contest.
	 *
	 * @param contest         the contest
	 * @param contestResource the contest resource
	 * @param locale          the locale
	 */
	private void buildEmptyTranslationsForContest(final Contest contest, final ContestRESTResource contestResource, final Locale locale) {

		final ContestTranslationRESTResource contestTranslationResource = new ContestTranslationRESTResource();
		contestTranslationResource.setLocale(locale.toLanguageTag());
		contestTranslationResource.setId(contest.getId());
		contestTranslationResource.setTitle(EMPTY);
		contestTranslationResource.setDescription(EMPTY);
		contestTranslationResource.setExplanationText(EMPTY);

		buildEmptyExtraDataTypes(contestResource, contestTranslationResource);

		for (final AttributeRESTData attribute : contestResource.getAttributes()) {

			final AttributeRESTData emptyAttribute = buildEmptyAttribute(attribute);

			contestTranslationResource.getAttributes().add(emptyAttribute);

		}

		for (final QuestionRESTData question : contestResource.getQuestions()) {

			final QuestionRESTData emptyQuestion = buildEmptyQuestion(question);

			contestTranslationResource.getQuestions().add(emptyQuestion);
		}

		contestResource.getTranslations().add(contestTranslationResource);
	}

	private void buildEmptyExtraDataTypes(final ContestRESTResource contestResource,
			final ContestTranslationRESTResource contestTranslationResource) {

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = contestResource.getExtraDataTypes();

		for (final Map.Entry<String, List<ExtraDataTypeValueRESTData>> entry : extraDataTypes.entrySet()) {
			for (final ExtraDataTypeValueRESTData extraDataTypeValue : entry.getValue()) {
				final ExtraDataTypeValueRESTData emptyExtraDataTypeValueRESTData = new ExtraDataTypeValueRESTData();
				emptyExtraDataTypeValueRESTData.setId(extraDataTypeValue.getId());
				emptyExtraDataTypeValueRESTData.setName(EMPTY);
				emptyExtraDataTypeValueRESTData.setKey(extraDataTypeValue.getKey());
				emptyExtraDataTypeValueRESTData.setOrder(extraDataTypeValue.getOrder());

				if (!contestTranslationResource.getExtraDataTypes().containsKey(entry.getKey())) {
					contestTranslationResource.getExtraDataTypes().put(entry.getKey(), new ArrayList<>());
				}

				contestTranslationResource.getExtraDataTypes().get(entry.getKey()).add(emptyExtraDataTypeValueRESTData);
			}
		}
	}

	private AttributeRESTData buildEmptyAttribute(final AttributeRESTData attribute) {

		final AttributeRESTData emptyAttribute = new AttributeRESTData();

		emptyAttribute.setId(attribute.getId());
		emptyAttribute.setAlias(attribute.getAlias());

		for (final AttributeExtraDataValueRESTData attributeData : attribute.getAttributeExtraDataValues()) {

			final AttributeExtraDataValueRESTData emptyAttributeData = new AttributeExtraDataValueRESTData();
			emptyAttributeData.setId(attributeData.getId());
			emptyAttributeData.setText(EMPTY);

			emptyAttribute.getAttributeExtraDataValues().add(emptyAttributeData);
		}
		for (final AttributeRESTData childAttribute : attribute.getChildren()) {

			emptyAttribute.getChildren().add(buildEmptyAttribute(childAttribute));

		}

		return emptyAttribute;
	}

	private QuestionRESTData buildEmptyQuestion(final QuestionRESTData question) {
		final QuestionRESTData emptyQuestion = new QuestionRESTData();
		emptyQuestion.setId(question.getId());
		emptyQuestion.setAlias(question.getAlias());
		emptyQuestion.setBlankText(EMPTY);
		return emptyQuestion;
	}

	/**
	 * Builds the contest translations.
	 *
	 * @param translatedContest the translatedContest
	 * @param contestResource   the contest resource
	 * @param locale            the locale
	 */
	private void buildContestTranslations(final Contest translatedContest, final ContestRESTResource contestResource, final Locale locale) {

		final ContestTranslationRESTResource contestTranslationResource = new ContestTranslationRESTResource();
		contestTranslationResource.setLocale(locale.toLanguageTag());
		contestTranslationResource.setId(translatedContest.getId());
		contestTranslationResource.setTitle(translatedContest.getTitle() == null ? EMPTY : translatedContest.getTitle());
		contestTranslationResource.setDescription(translatedContest.getDescription() == null ? EMPTY : translatedContest.getDescription());
		contestTranslationResource
				.setExplanationText(translatedContest.getExplanationText() == null ? EMPTY : translatedContest.getExplanationText());

		buildTranslatedExtraDataTypes(translatedContest.getExtraDataTypeValues(), contestTranslationResource);

		final List<Attribute> attributesList = new ArrayList<>(translatedContest.getAttributes());
		attributesList.sort(ATTRIBUTE_COMPARATOR);

		for (final Attribute attribute : attributesList) {

			final AttributeRESTData translatedAttribute = buildTranslatedAttribute(attribute);

			contestTranslationResource.getAttributes().add(translatedAttribute);

		}

		for (final Question question : translatedContest.getQuestions()) {

			final QuestionRESTData translatedQuestion = buildTranslatedQuestion(question);

			contestTranslationResource.getQuestions().add(translatedQuestion);
		}

		contestResource.getTranslations().add(contestTranslationResource);
	}

	private void buildTranslatedExtraDataTypes(final Set<ExtraDataTypeValue> extraDataTypeValues,
			final ContestTranslationRESTResource contestTranslationResource) {

		final Map<String, List<ExtraDataTypeValueRESTData>> contestExtraDataTypes = contestTranslationResource.getExtraDataTypes();

		for (final ExtraDataTypeValue extraDataTypeValue : extraDataTypeValues) {

			final ExtraDataTypeValueRESTData emptyExtraDataTypeValueRESTData = new ExtraDataTypeValueRESTData();
			emptyExtraDataTypeValueRESTData.setId(extraDataTypeValue.getId());
			emptyExtraDataTypeValueRESTData.setName(extraDataTypeValue.getValue() == null ? EMPTY : extraDataTypeValue.getValue());
			emptyExtraDataTypeValueRESTData.setKey(extraDataTypeValue.getKey());
			emptyExtraDataTypeValueRESTData.setOrder(extraDataTypeValue.getOrder());

			if (!contestTranslationResource.getExtraDataTypes().containsKey(extraDataTypeValue.getType())) {
				contestExtraDataTypes.put(extraDataTypeValue.getType(), new ArrayList<>());
			}

			contestExtraDataTypes.get(extraDataTypeValue.getType()).add(emptyExtraDataTypeValueRESTData);
		}

		// Sort by order all extraDataTypeValues associated to an extraDataType
		contestExtraDataTypes.keySet().forEach(
				extraDataType -> contestExtraDataTypes.get(extraDataType).sort(Comparator.comparingInt(ExtraDataTypeValueRESTData::getOrder)));

	}

	private AttributeRESTData buildTranslatedAttribute(final Attribute attribute) {
		final AttributeRESTData translatedAttribute = new AttributeRESTData();

		translatedAttribute.setId(attribute.getId());
		translatedAttribute.setAlias(attribute.getAlias());

		final Set<AttributeData> attributesData = attribute.getAttributeData();

		for (final AttributeData attributeData : attributesData) {
			final AttributeExtraDataValueRESTData translatedAttributeData = new AttributeExtraDataValueRESTData();
			translatedAttributeData.setId(attributeData.getId());
			translatedAttributeData.setText(attributeData.getValue() == null ? EMPTY : attributeData.getValue());
			translatedAttribute.getAttributeExtraDataValues().add(translatedAttributeData);
		}

		final List<Attribute> childrenCurrentNodeList = new ArrayList<>(attribute.getStructureRelations());
		childrenCurrentNodeList.sort(ATTRIBUTE_COMPARATOR);

		for (final Attribute childAttribute : childrenCurrentNodeList) {

			translatedAttribute.getChildren().add(buildTranslatedAttribute(childAttribute));

		}

		return translatedAttribute;
	}

	private QuestionRESTData buildTranslatedQuestion(final Question question) {
		final QuestionRESTData translatedQuestion = new QuestionRESTData();
		translatedQuestion.setId(question.getId());
		translatedQuestion.setAlias(question.getAttribute().getAlias());
		final String blankText = question.getBlankAttribute().getAttributeData().iterator().next().getValue();
		translatedQuestion.setBlankText(blankText == null ? EMPTY : blankText);
		return translatedQuestion;
	}

}
