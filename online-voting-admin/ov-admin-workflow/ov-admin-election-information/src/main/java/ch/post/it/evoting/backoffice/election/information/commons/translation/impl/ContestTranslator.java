/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translator;
import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.contest.ContestTranslationKey;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;

@Component
public class ContestTranslator implements Translator {

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * Translates a translatable object.
	 *
	 * @param <T>          a type of the object we are going to translate. In this class it should be {@code Contest}
	 * @param translatable the translatable
	 * @param locale       the locale
	 * @return the translatable translated
	 */
	@Override
	public <T extends Translatable> Translatable translate(final T translatable, final Locale locale) {

		if (!(translatable instanceof Contest)) {
			throw new TranslationException("Cannot translate an instance of " + translatable.getClass());
		}

		final Contest contest = (Contest) translatable;

		final Contest translatedContest = new Contest();
		translatedContest.setId(contest.getId());
		translatedContest.setAlias(contest.getAlias());
		translatedContest.setElectionEvent(contest.getElectionEvent());
		translatedContest.setContestsBallots(contest.getContestsBallots());
		translatedContest.setFullBlank(contest.getFullBlank());
		translatedContest.setStatus(contest.getStatus());
		translatedContest.setTemplate(contest.getTemplate());
		translatedContest.setLanguageTag(locale.toLanguageTag());

		final String defaultLanguageTag = localeService.getCurrentTranslationLocale().toLanguageTag();

		if (locale.toLanguageTag().equals(defaultLanguageTag)) {
			copyContestBasicFields(contest, translatedContest);
			copyContestExtraDataTypes(contest, translatedContest);
		} else {

			final List<ContestTranslation> translations = contest.getContestTranslations().stream()
					.filter(contestTranslation -> locale.toLanguageTag().equals(contestTranslation.getLocaleTag()) && contest.getId()
							.equals(contestTranslation.getObjectId())).collect(Collectors.toList());

			if (translations.isEmpty()) {
				return null;
			}

			translateContestBasicFields(translatedContest, translations);
			translateContestExtraDataTypes(contest, translatedContest);

		}

		return translatedContest;
	}

	/**
	 * Can translate.
	 *
	 * @param translatable the translatable
	 * @return true, if successful
	 */
	@Override
	public boolean canTranslate(final Translatable translatable) {

		return translatable != null && Contest.class.equals(translatable.getClass());
	}

	private void copyContestBasicFields(final Contest contest, final Contest translatedContest) {

		translatedContest.setTitle(contest.getTitle());
		translatedContest.setDescription(contest.getDescription());
		translatedContest.setExplanationText(contest.getExplanationText());

	}

	private void translateContestBasicFields(final Contest translatedContest, final List<ContestTranslation> translations) {

		final String title = findTranslation(translations, ContestTranslationKey.TITLE);
		final String description = findTranslation(translations, ContestTranslationKey.DESCRIPTION);
		final String howToVote = findTranslation(translations, ContestTranslationKey.EXPLANATION_TEXT);

		translatedContest.setTitle(title);
		translatedContest.setDescription(description);
		translatedContest.setExplanationText(howToVote);

	}

	private String findTranslation(final List<ContestTranslation> translations, final ContestTranslationKey key) {
		for (final ContestTranslation contestTranslation : translations) {
			if (key.getTranslationKey().equals(contestTranslation.getTranslationKey())) {
				return contestTranslation.getTranslationValue();
			}
		}
		return null;
	}

	private void copyContestExtraDataTypes(final Contest contest, final Contest translatedContest) {

		for (final ExtraDataTypeValue extraDataTypeValue : contest.getExtraDataTypeValues()) {
			final ExtraDataTypeValue translatedExtraDataTypeValue = new ExtraDataTypeValue();
			translatedExtraDataTypeValue.setId(extraDataTypeValue.getId());
			translatedExtraDataTypeValue.setContest(extraDataTypeValue.getContest());
			translatedExtraDataTypeValue.setType(extraDataTypeValue.getType());
			translatedExtraDataTypeValue.setKey(extraDataTypeValue.getKey());
			translatedExtraDataTypeValue.setOrder(extraDataTypeValue.getOrder());
			translatedExtraDataTypeValue.setLanguageTag(extraDataTypeValue.getLanguageTag());
			translatedExtraDataTypeValue.setValue(extraDataTypeValue.getValue());
			translatedContest.getExtraDataTypeValues().add(translatedExtraDataTypeValue);
		}

	}

	private void translateContestExtraDataTypes(final Contest contest, final Contest translatedContest) {

		for (final ExtraDataTypeValue extraDataTypeValue : contest.getExtraDataTypeValues()) {
			final ExtraDataTypeValue translatedExtraDataTypeValue = new ExtraDataTypeValue();
			translatedExtraDataTypeValue.setId(extraDataTypeValue.getId());
			translatedExtraDataTypeValue.setContest(extraDataTypeValue.getContest());
			translatedExtraDataTypeValue.setType(extraDataTypeValue.getType());
			translatedExtraDataTypeValue.setKey(extraDataTypeValue.getKey());
			translatedExtraDataTypeValue.setOrder(extraDataTypeValue.getOrder());

			final Optional<ContestTranslation> extraDataTypeValueTranslation = contest.getContestTranslations().stream()
					.filter(contestTranslation -> translatedContest.getLanguageTag().equals(contestTranslation.getLocaleTag())
							&& ContestTranslationKey.EXTRA_DATA_TYPE_VALUE.getTranslationKey().equals(contestTranslation.getTranslationKey())
							&& extraDataTypeValue.getId().equals(contestTranslation.getObjectId())).findAny();

			if (extraDataTypeValueTranslation.isPresent()) {
				translatedExtraDataTypeValue.setValue(extraDataTypeValueTranslation.get().getTranslationValue());
			} else {
				translatedExtraDataTypeValue.setValue(null);
			}
			translatedContest.getExtraDataTypeValues().add(translatedExtraDataTypeValue);
		}

	}

}
