/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon;

import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class DateUtils {

	private DateUtils() {
		// intentionally left blank.
	}

	public static LocalDateTime toLocalDateTimeInSystemTimeZone(final String dateTimeWithZone) {
		checkNotNull(dateTimeWithZone);

		return OffsetDateTime.parse(dateTimeWithZone, DateTimeFormatter.ISO_DATE_TIME)
				.atZoneSameInstant(ZoneId.systemDefault())
				.toLocalDateTime();
	}
}
