/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.locale;

/**
 * The Enum SupportedLocale.
 */
public enum SupportedLocale {

	/**
	 * The en gb.
	 */
	EN_GB("en-GB"),
	/**
	 * The fr ch.
	 */
	FR_CH("fr-CH");

	/**
	 * The locale.
	 */
	private final String locale;

	/**
	 * Instantiates a new supported locale.
	 *
	 * @param locale the locale
	 */
	SupportedLocale(final String locale) {
		this.locale = locale;
	}

	/**
	 * Gets the default locale.
	 *
	 * @return the default locale
	 */
	public static String getDefaultLocale() {
		return EN_GB.getLocale();
	}

	/**
	 * Gets the date and time format for language tag.
	 *
	 * @param languageTag the language tag e.g. en-GB
	 * @return the date format for language tag
	 */
	public static String getDateAndTimeFormatForLanguageTag(final String languageTag) {

		String defaultDateFormat = null;

		for (final SupportedLocale lt : SupportedLocale.values()) {
			if (lt.getLocale().equals(languageTag)) {
				if (lt.equals(SupportedLocale.EN_GB)) {
					defaultDateFormat = "dd/MM/yyyy HH:mm";
				}

				if (lt.equals(SupportedLocale.FR_CH)) {
					defaultDateFormat = "dd/MM/yyyy HH:mm";
				}
			}
		}

		return defaultDateFormat;
	}

	/**
	 * Gets the date format for language tag.
	 *
	 * @param languageTag the language tag
	 * @return the date format for language tag
	 */
	public static String getDateFormatForLanguageTag(final String languageTag) {

		String defaultDateFormat = null;

		for (final SupportedLocale lt : SupportedLocale.values()) {
			if (lt.getLocale().equals(languageTag)) {
				if (lt.equals(SupportedLocale.EN_GB)) {
					defaultDateFormat = "dd/MM/yyyy";
				}

				if (lt.equals(SupportedLocale.FR_CH)) {
					defaultDateFormat = "dd/MM/yyyy";
				}
			}
		}

		return defaultDateFormat;
	}

	/**
	 * Gets the time format for language tag.
	 *
	 * @param languageTag the language tag
	 * @return the time format for language tag
	 */
	public static String getTimeFormatForLanguageTag(final String languageTag) {

		String defaultDateFormat = null;

		for (final SupportedLocale lt : SupportedLocale.values()) {
			if (lt.getLocale().equals(languageTag)) {
				if (lt.equals(SupportedLocale.EN_GB)) {
					defaultDateFormat = "HH:mm";
				}

				if (lt.equals(SupportedLocale.FR_CH)) {
					defaultDateFormat = "HH:mm";
				}
			}
		}

		return defaultDateFormat;
	}

	/**
	 * Checks if is supported.
	 *
	 * @param languageTag the language tag
	 * @return true, if is supported
	 */
	public static boolean isSupported(final String languageTag) {

		boolean supported = false;

		for (final SupportedLocale lt : SupportedLocale.values()) {
			if (lt.getLocale().equals(languageTag)) {

				if (lt.equals(SupportedLocale.EN_GB)) {
					supported = true;
				} else if (lt.equals(SupportedLocale.FR_CH)) {
					supported = true;
				}
			}
		}

		return supported;
	}

	/**
	 * Gets the locale.
	 *
	 * @return the locale
	 */
	public String getLocale() {
		return locale;
	}
}
