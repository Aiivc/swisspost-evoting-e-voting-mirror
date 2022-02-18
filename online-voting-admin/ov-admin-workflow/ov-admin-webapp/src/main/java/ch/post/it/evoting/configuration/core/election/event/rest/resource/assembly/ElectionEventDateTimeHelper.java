/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly;

import java.util.Date;
import java.util.Locale;

import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;

/**
 * The Class ElectionEventDateTimeHelper.
 */
public class ElectionEventDateTimeHelper {

	/**
	 * The Constant SPACE.
	 */
	private static final String SPACE = " ";

	/**
	 * Builds the last modified date time.
	 *
	 * @param electionEventResource the election event resource
	 * @param lastModifiedDate      the last modified date
	 * @param locale                the locale
	 */
	public static void buildLastModifiedDateTime(final ElectionEventResource electionEventResource, final Date lastModifiedDate,
			final Locale locale) {
		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(lastModifiedDate);
		electionEventResource.setModificationDate(formattedDate);
	}

	/**
	 * Builds the date time from.
	 *
	 * @param electionEventResource the election event resource
	 * @param dateFrom              the date from
	 * @param locale                the locale
	 */
	public static void buildDateTimeFrom(final ElectionEventResource electionEventResource, final Date dateFrom, final Locale locale) {
		final String formattedDate = DateTimeHelper.getDateFormatted(dateFrom, locale);
		final String[] dateAndTime = formattedDate.split(SPACE);
		electionEventResource.setDateFrom(dateAndTime[0]);
		electionEventResource.setTimeFrom(dateAndTime[1]);
	}

	/**
	 * Builds the date time to.
	 *
	 * @param electionEventResource the election event resource
	 * @param dateTo                the date to
	 * @param locale                the locale
	 */
	public static void buildDateTimeTo(final ElectionEventResource electionEventResource, final Date dateTo, final Locale locale) {
		final String formattedDate = DateTimeHelper.getDateFormatted(dateTo, locale);
		final String[] dateAndTime = formattedDate.split(SPACE);
		electionEventResource.setDateTo(dateAndTime[0]);
		electionEventResource.setTimeTo(dateAndTime[1]);
	}

}
