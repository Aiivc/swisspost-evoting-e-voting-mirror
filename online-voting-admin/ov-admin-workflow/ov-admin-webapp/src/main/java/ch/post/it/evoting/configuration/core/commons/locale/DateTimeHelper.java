/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.locale;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class DateTimeHelper.
 */
public class DateTimeHelper {

	/**
	 * Gets the date formatted.
	 *
	 * @param date   the date
	 * @param locale the locale
	 * @return the date formatted
	 */
	public static String getDateFormatted(final Date date, final Locale locale) {

		String languageTag = null;

		if (locale == null) {
			LogUtil.error("Locale is null");
		} else {
			languageTag = locale.toLanguageTag();
		}

		DateFormat dateTimeFormat = new SimpleDateFormat(SupportedLocale.getDateAndTimeFormatForLanguageTag(languageTag), locale);

		return dateTimeFormat.format(date);
	}

	/**
	 * Gets the date formatted to utc with iso.
	 *
	 * @param date the date
	 * @return the date formatted to utc with iso
	 */
	public static String getDateFormattedToUTCWithISO(final Date date) {

		LocalDateTime dt = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
		ZoneId zone = ZoneId.systemDefault();
		ZonedDateTime zdt = dt.atZone(zone);
		ZoneOffset offset = zdt.getOffset();

		Date dateInUTC = convertDateToUTCDate(date, offset.toString());

		String formatted = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.UK).format(dateInUTC);

		return new StringBuffer(formatted).append("Z").toString();
	}

	/**
	 * Checks if is date part the same.
	 *
	 * @param dateFrom the date from
	 * @param dateTo   the date to
	 * @return true, if is date part the same
	 */
	public static boolean isDatePartTheSame(final Calendar dateFrom, final Calendar dateTo) {

		int yearBB = dateFrom.get(Calendar.YEAR);
		int monthBB = dateFrom.get(Calendar.MONTH);
		int dayBB = dateFrom.get(Calendar.DAY_OF_MONTH);

		int yearEE = dateTo.get(Calendar.YEAR);
		int monthEE = dateTo.get(Calendar.MONTH);
		int dayEE = dateTo.get(Calendar.DAY_OF_MONTH);

		return yearBB == yearEE && monthBB == monthEE && dayBB == dayEE;
	}

	/**
	 * Convert date to utc.
	 *
	 * @param date              the date
	 * @param timeZoneStr       the time zone str
	 * @param formattedByLocale the formatted by locale
	 * @return the string
	 */
	public static String convertDateToUTC(final Date date, final String timeZoneStr, final Locale formattedByLocale) {

		TimeZone timeZone = TimeZone.getTimeZone("GMT" + timeZoneStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTimeZone(timeZone);
		calendar.setTime(date);

		calendar.add(Calendar.MILLISECOND, timeZone.getRawOffset() * -1);

		if (timeZone.inDaylightTime(calendar.getTime())) {
			calendar.add(Calendar.MILLISECOND, calendar.getTimeZone().getDSTSavings() * -1);
		}

		return getDateFormatted(calendar.getTime(), formattedByLocale);
	}

	/**
	 * Convert date to utc date.
	 *
	 * @param date        the date
	 * @param timeZoneStr the time zone str
	 * @return the date
	 */
	public static Date convertDateToUTCDate(final Date date, final String timeZoneStr) {

		TimeZone timeZone = TimeZone.getTimeZone("GMT" + timeZoneStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTimeZone(timeZone);
		calendar.setTime(date);

		calendar.add(Calendar.MILLISECOND, timeZone.getRawOffset() * -1);

		if (timeZone.inDaylightTime(calendar.getTime())) {
			calendar.add(Calendar.MILLISECOND, calendar.getTimeZone().getDSTSavings() * -1);
		}

		return calendar.getTime();
	}
}
