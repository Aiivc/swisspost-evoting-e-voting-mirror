/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.locale.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Class LocaleServiceImpl.
 */
@Service
public class LocaleServiceImpl implements LocaleService {

	/**
	 * The http session.
	 */
	@Autowired
	private HttpSession httpSession;

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Gets the current translation locale.
	 *
	 * @return the current locale
	 */
	@Override
	public Locale getCurrentTranslationLocale() {
		final Locale locale;

		if (httpSession == null || httpSession.getAttribute("translationLocaleTag") == null) {
			final GeneralSettingsData generalSettingsData = generalSettingsService.getGeneralSettings();
			locale = Locale.forLanguageTag(generalSettingsData.getGeneralSettings().getDefaultTranslationLocale());
		} else {
			final String localeTag = (String) httpSession.getAttribute("translationLocaleTag");
			if (SupportedLocale.isSupported(localeTag)) {
				locale = Locale.forLanguageTag(localeTag);
			} else {
				LogUtil.info(
						"Translation locale is not supported: " + localeTag + ". Switching back to default: " + SupportedLocale.getDefaultLocale());
				locale = Locale.forLanguageTag(SupportedLocale.getDefaultLocale());
			}
		}
		return locale;
	}

	/**
	 * Gets the default translation locales.
	 *
	 * @return the default translation locales
	 */
	@Override
	public List<Locale> getDefaultTranslationLocales() {

		final List<Locale> locales = new ArrayList<Locale>();

		if (generalSettingsService.getGeneralSettings().getGeneralSettings().getDefaultSupportedTranslationLocales() == null) {
			return locales;
		}

		final String[] localeTags = generalSettingsService.getGeneralSettings().getGeneralSettings().getDefaultSupportedTranslationLocales().split(",");

		final Locale currentLocale = getCurrentTranslationLocale();
		locales.add(currentLocale);

		for (final String localeTag : localeTags) {

			if (!localeTag.equals(currentLocale.toLanguageTag()) && !locales.contains(Locale.forLanguageTag(localeTag))) {

				locales.add(Locale.forLanguageTag(localeTag));
			}
		}

		return locales;
	}

	/**
	 * Gets the current user locale.
	 *
	 * @return the current user locale
	 */
	@Override
	public Locale getCurrentUserLocale() {
		final Locale locale;

		if (httpSession == null || httpSession.getAttribute("userLocaleTag") == null) {
			locale = Locale.forLanguageTag(SupportedLocale.getDefaultLocale());
		} else {
			final String localeTag = (String) httpSession.getAttribute("userLocaleTag");

			if (SupportedLocale.isSupported(localeTag)) {
				locale = Locale.forLanguageTag(localeTag);
			} else {
				LogUtil.info("User locale is not supported: " + localeTag + ". Switching back to default: " + SupportedLocale.getDefaultLocale());
				locale = Locale.forLanguageTag(SupportedLocale.getDefaultLocale());
			}
		}
		return locale;
	}

	/**
	 * Checks if is valid date string.
	 *
	 * @param dateStr     the date str
	 * @param languageTag the language tag
	 * @return true, if is valid date string
	 */
	@Override
	public boolean isValidDateString(final String dateStr, final String languageTag) {

		if (languageTag.equals(SupportedLocale.EN_GB.getLocale())) {
			return isValidDateStringEnGB(dateStr);
		} else if (languageTag.equals(SupportedLocale.FR_CH.getLocale())) {
			return isValidDateStringFrCH(dateStr);
		}

		return false;
	}

	/**
	 * Checks if is valid date string.
	 *
	 * @param dateStr the date str
	 * @return true, if is valid date string
	 */
	private boolean isValidDateStringEnGB(final String dateStr) {

		final boolean result;
		final String[] dateParts = dateStr.split("/");

		if (dateParts.length != 3) {
			return false;
		}

		final String yearsAndTime = dateParts[2];
		final String[] yearsAndTimeParts = yearsAndTime.split(" ");

		if (yearsAndTimeParts.length != 2) {
			return false;
		}

		final String time = yearsAndTimeParts[1];
		final String[] timeParts = time.split(":");

		if (timeParts.length != 2) {
			return false;
		}

		result = validateTotalEnGBFormat(yearsAndTimeParts, dateParts, timeParts);

		return result;
	}

	/**
	 * Checks if is valid date string fr ch.
	 *
	 * @param dateStr the date str
	 * @return true, if is valid date string fr ch
	 */
	private boolean isValidDateStringFrCH(final String dateStr) {

		final boolean result;
		final String[] dateParts = dateStr.split("/");

		if (dateParts.length != 3) {
			return false;
		}

		final String yearsAndTime = dateParts[2];
		final String[] yearsAndTimeParts = yearsAndTime.split(" ");

		if (yearsAndTimeParts.length != 2) {
			return false;
		}

		final String time = yearsAndTimeParts[1];
		final String[] timeParts = time.split(":");

		if (timeParts.length != 2) {
			return false;
		}

		result = validateTotalFrCHFormat(yearsAndTimeParts, dateParts, timeParts);

		return result;
	}

	/**
	 * Validate total uk format.
	 *
	 * @param yearsAndTimeParts the years and time parts
	 * @param dateParts         the date parts
	 * @param timeParts         the time parts
	 * @return true, if successful
	 */
	private boolean validateTotalEnGBFormat(final String[] yearsAndTimeParts, final String[] dateParts, final String[] timeParts) {

		boolean valid = true;

		final String hours = timeParts[0];
		final String minutes = timeParts[1];

		final String days = dateParts[0];
		final String months = dateParts[1];
		final String years = yearsAndTimeParts[0];

		if (days.length() > 2 || months.length() > 2 || years.length() != 4 || hours.length() != 2 || minutes.length() != 2) {
			valid = false;
		}

		return valid;
	}

	/**
	 * Validate total fr ch format.
	 *
	 * @param yearsAndTimeParts the years and time parts
	 * @param dateParts         the date parts
	 * @param timeParts         the time parts
	 * @return true, if successful
	 */
	private boolean validateTotalFrCHFormat(final String[] yearsAndTimeParts, final String[] dateParts, final String[] timeParts) {

		boolean valid = true;

		final String hours = timeParts[0];
		final String minutes = timeParts[1];

		final String days = dateParts[0];
		final String months = dateParts[1];
		final String years = yearsAndTimeParts[0];

		if (days.length() > 2 || months.length() > 2 || years.length() != 4 || hours.length() != 2 || minutes.length() != 2) {
			valid = false;
		}

		return valid;
	}
}
