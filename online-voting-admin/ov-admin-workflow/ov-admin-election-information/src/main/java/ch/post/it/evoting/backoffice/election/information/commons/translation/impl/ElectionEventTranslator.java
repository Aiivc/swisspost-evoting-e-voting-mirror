/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translator;
import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventTranslation;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventTranslationRepository;

/**
 * The Class ElectionEventTranslator.
 */
@Component
class ElectionEventTranslator implements Translator {

	/**
	 * The election event translation repository.
	 */
	@Autowired
	private ElectionEventTranslationRepository electionEventTranslationRepository;

	/**
	 * Translates a translatable object.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locale       the locale
	 * @return the string
	 * @see Translator#translate(java.lang.Object, java.lang.String, java.util.Locale)
	 */
	@Override
	public <T extends Translatable> Translatable translate(final T translatable, final Locale locale) {

		if (!(translatable instanceof ElectionEvent)) {
			throw new TranslationException("Cannot translate an instance of " + translatable.getClass());
		}

		final ElectionEvent electionEvent = (ElectionEvent) translatable;

		final List<ElectionEventTranslation> electionEventTranslations = electionEventTranslationRepository
				.findByElectionEventAndLocaleIgnoreCase(electionEvent, locale.toLanguageTag());

		if (electionEventTranslations == null || electionEventTranslations.isEmpty()) {
			throw new TranslationException("Translation not found for Election Event " + electionEvent.getId());
		}

		for (final ElectionEventTranslation electionEventTranslation : electionEventTranslations) {
			setTranslationsToFields(electionEventTranslation, electionEvent);
		}

		return electionEvent;
	}

	/**
	 * Can translate.
	 *
	 * @param translatable the translatable
	 * @return true, if successful
	 */
	@Override
	public boolean canTranslate(final Translatable translatable) {
		boolean canTranslate = false;

		if (translatable != null && ElectionEvent.class.equals(translatable.getClass())) {
			canTranslate = true;
		}

		return canTranslate;
	}

	/**
	 * Sets the translations to fields.
	 *
	 * @param electionEventTranslation the election event translation
	 * @param electionEvent            the election event
	 */
	private void setTranslationsToFields(final ElectionEventTranslation electionEventTranslation, final ElectionEvent electionEvent) {

		if (electionEventTranslation.getKey().equals(ElectionEventTranslationKey.TITLE.getKey())) {
			electionEvent.setTitle(electionEventTranslation.getText());
		}

		if (electionEventTranslation.getKey().equals(ElectionEventTranslationKey.DESCRIPTION.getKey())) {
			electionEvent.setDescription(electionEventTranslation.getText());
		}
	}

	/**
	 * The Enum ElectionEventTranslationKey.
	 */
	private enum ElectionEventTranslationKey {

		/**
		 * The title key.
		 */
		TITLE("election.event.title"),
		/**
		 * The description key.
		 */
		DESCRIPTION("election.event.description");

		/**
		 * The key.
		 */
		private final String key;

		/**
		 * Instantiates a new election event translation key.
		 *
		 * @param key the translation key
		 */
		ElectionEventTranslationKey(final String key) {
			this.key = key;
		}

		/**
		 * Gets the translation key.
		 *
		 * @return the key
		 */
		public String getKey() {
			return key;
		}
	}

}
