/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.TranslationService;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;

/**
 * The Class TranslationServiceImpl.
 */
@Service
class TranslationServiceImpl implements TranslationService {

	/**
	 * The translators.
	 */
	@Autowired
	private List<Translator> translators;

	@Autowired
	private AttributeTranslator attributeTranslator;

	/**
	 * Translate a translatable object.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locale       the locale
	 * @return the string
	 */
	@Override
	public <T extends Translatable> Translatable translate(final T translatable, final Locale locale) {

		Translatable translatedTranslatable = translatable;

		for (final Translator translator : translators) {

			if (translator.canTranslate(translatable)) {
				translatedTranslatable = translator.translate(translatable, locale);
				break;
			}
		}

		return translatedTranslatable;
	}

	/**
	 * Translates attributes
	 *
	 * @param attribute to be translated
	 * @param locale    language to be translated to
	 * @return the attribute translation
	 */
	@Override
	public Translatable translateAttribute(final Attribute attribute, final Locale locale) {

		return attributeTranslator.translate(attribute, locale);
	}

	/**
	 * Translate map.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locales      the locales
	 * @return the map
	 */
	public <T extends Translatable> Map<Locale, Translatable> translateMap(final T translatable, final List<Locale> locales) {

		final Map<Locale, Translatable> mapTranslatedTranslatables = new HashMap<Locale, Translatable>();

		for (final Translator translator : translators) {

			if (translator.canTranslate(translatable)) {
				translateForLocalesMap(translator, translatable, locales, mapTranslatedTranslatables);
				break;
			}
		}

		return mapTranslatedTranslatables;
	}

	/**
	 * Translate for locales map.
	 *
	 * @param translator                 the translator
	 * @param translatable               the translatable
	 * @param locales                    the locales
	 * @param mapTranslatedTranslatables the map translated translatables
	 */
	private void translateForLocalesMap(final Translator translator, final Translatable translatable, final List<Locale> locales,
			final Map<Locale, Translatable> mapTranslatedTranslatables) {

		Translatable translatedTranslatable;

		for (final Locale locale : locales) {
			translatedTranslatable = translator.translate(translatable, locale);
			if (translatedTranslatable != null) {
				mapTranslatedTranslatables.put(locale, translatedTranslatable);
			}
		}
	}

}
