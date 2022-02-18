/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.locale;

import java.util.List;
import java.util.Locale;

/**
 * The Interface LocaleService.
 */
public interface LocaleService {

	/**
	 * Gets the current translation locale.
	 *
	 * @return the current locale
	 */
	Locale getCurrentTranslationLocale();

	/**
	 * Gets the current user locale.
	 *
	 * @return the current user locale
	 */
	Locale getCurrentUserLocale();

	/**
	 * Gets the default translation locales.
	 *
	 * @return the default translation locales
	 */
	List<Locale> getDefaultTranslationLocales();

	/**
	 * Checks if is valid date string.
	 *
	 * @param dateStr     the date str
	 * @param languageTag the language tag
	 * @return true, if is valid date string
	 */
	boolean isValidDateString(final String dateStr, final String languageTag);
}
