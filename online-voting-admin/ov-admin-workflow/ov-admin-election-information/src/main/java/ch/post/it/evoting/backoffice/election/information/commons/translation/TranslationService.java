/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;

/**
 * The Interface TranslationService.
 */
public interface TranslationService {

	/**
	 * Translate a translatable object.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locale       the locale
	 * @return the string
	 */
	<T extends Translatable> Translatable translate(T translatable, Locale locale);

	/**
	 * Translate map.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locales      the locales
	 * @return the map
	 */
	<T extends Translatable> Map<Locale, Translatable> translateMap(final T translatable, final List<Locale> locales);

	/**
	 * Translates attributes
	 *
	 * @param attribute attribute to be translates
	 * @param locale    language to be translated to
	 * @return a translated attribute fields
	 */
	Translatable translateAttribute(final Attribute attribute, final Locale locale);

}
