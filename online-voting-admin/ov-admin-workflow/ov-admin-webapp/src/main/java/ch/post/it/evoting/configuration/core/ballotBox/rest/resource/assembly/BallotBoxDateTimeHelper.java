/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly;

import java.util.Date;
import java.util.Locale;

import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;

/**
 * The Class BallotBoxDateTimeHelper.
 */
public class BallotBoxDateTimeHelper {

	/**
	 * The Constant SPACE.
	 */
	private static final String SPACE = " ";

	/**
	 * Builds the date time from.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param dateFrom          the date from
	 * @param locale            the locale
	 */
	public static void buildDateTimeFrom(final BallotBoxResource ballotBoxResource, final Date dateFrom, final Locale locale) {

		String formattedDate = DateTimeHelper.getDateFormatted(dateFrom, locale);
		String[] dateAndTime = formattedDate.split(SPACE);
		ballotBoxResource.setDateFrom(dateAndTime[0]);
		ballotBoxResource.setTimeFrom(dateAndTime[1]);
	}

	/**
	 * Builds the date time to.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param dateTo            the date to
	 * @param locale            the locale
	 */
	public static void buildDateTimeTo(final BallotBoxResource ballotBoxResource, final Date dateTo, final Locale locale) {

		String formattedDate = DateTimeHelper.getDateFormatted(dateTo, locale);
		String[] dateAndTime = formattedDate.split(SPACE);
		ballotBoxResource.setDateTo(dateAndTime[0]);
		ballotBoxResource.setTimeTo(dateAndTime[1]);
	}

}
