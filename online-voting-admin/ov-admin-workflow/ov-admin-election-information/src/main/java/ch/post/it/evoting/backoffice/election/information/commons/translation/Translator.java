/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation;

import java.util.Locale;

/**
 * The Interface Translator.
 */
public interface Translator {

	/**
	 * Translates a translatable object.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locale       the locale
	 * @return the translatable translated
	 */
	<T extends Translatable> Translatable translate(final T translatable, final Locale locale);

	/**
	 * Can translate.
	 *
	 * @param translatable the translatable
	 * @return true, if successful
	 */
	boolean canTranslate(final Translatable translatable);

}
