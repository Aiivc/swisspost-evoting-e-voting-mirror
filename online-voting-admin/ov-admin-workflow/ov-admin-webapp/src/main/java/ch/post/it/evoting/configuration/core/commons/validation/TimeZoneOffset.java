/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.validation;

/**
 * The Enum TimeZoneOffset.
 */
public enum TimeZoneOffset {

	/**
	 * The MINUS_12_00.
	 */
	MINUS_12_00("-12:00"),

	/**
	 * The MINUS_11_00.
	 */
	MINUS_11_00("-11:00"),

	/**
	 * The MINUS_10_00.
	 */
	MINUS_10_00("-10:00"),

	/**
	 * The MINUS_09_30.
	 */
	MINUS_09_30("-09:30"),

	/**
	 * The MINUS_09_00.
	 */
	MINUS_09_00("-09:00"),

	/**
	 * The MINUS_08_00.
	 */
	MINUS_08_00("-08:00"),

	/**
	 * The MINUS_07_00.
	 */
	MINUS_07_00("-07:00"),

	/**
	 * The MINUS_06_00.
	 */
	MINUS_06_00("-06:00"),

	/**
	 * The MINUS_05_00.
	 */
	MINUS_05_00("-05:00"),

	/**
	 * The MINUS_04_30.
	 */
	MINUS_04_30("-04:30"),

	/**
	 * The MINUS_04_00.
	 */
	MINUS_04_00("-04:00"),

	/**
	 * The MINUS_03_30.
	 */
	MINUS_03_30("-03:30"),

	/**
	 * The MINUS_03_00.
	 */
	MINUS_03_00("-03:00"),

	/**
	 * The MINUS_02_00.
	 */
	MINUS_02_00("-02:00"),

	/**
	 * The MINUS_01_00.
	 */
	MINUS_01_00("-01:00"),

	/**
	 * The PLUS_00_00.
	 */
	PLUS_00_00("+00:00"),

	/**
	 * The PLUS_01_00.
	 */
	PLUS_01_00("+01:00"),

	/**
	 * The PLUS_02_00.
	 */
	PLUS_02_00("+02:00"),

	/**
	 * The PLUS_03_00.
	 */
	PLUS_03_00("+03:00"),

	/**
	 * The PLUS_03_30.
	 */
	PLUS_03_30("+03:30"),

	/**
	 * The PLUS_04_00.
	 */
	PLUS_04_00("+04:00"),

	/**
	 * The PLUS_04_30.
	 */
	PLUS_04_30("+04:30"),

	/**
	 * The PLUS_05_00.
	 */
	PLUS_05_00("+05:00"),

	/**
	 * The PLUS_05_30.
	 */
	PLUS_05_30("+05:30"),

	/**
	 * The PLUS_05_45.
	 */
	PLUS_05_45("+05:45"),

	/**
	 * The PLUS_06_00.
	 */
	PLUS_06_00("+06:00"),

	/**
	 * The PLUS_06_30.
	 */
	PLUS_06_30("+06:30"),

	/**
	 * The PLUS_07_00.
	 */
	PLUS_07_00("+07:00"),

	/**
	 * The PLUS_08_00.
	 */
	PLUS_08_00("+08:00"),

	/**
	 * The PLUS_08_30.
	 */
	PLUS_08_30("+08:30"),

	/**
	 * The PLUS_08_45.
	 */
	PLUS_08_45("+08:45"),

	/**
	 * The PLUS_09_00.
	 */
	PLUS_09_00("+09:00"),

	/**
	 * The PLUS_09_30.
	 */
	PLUS_09_30("+09:30"),

	/**
	 * The PLUS_10_00.
	 */
	PLUS_10_00("+10:00"),

	/**
	 * The PLUS_10_30.
	 */
	PLUS_10_30("+10:30"),

	/**
	 * The PLUS_11_00.
	 */
	PLUS_11_00("+11:00"),

	/**
	 * The PLUS_12_00.
	 */
	PLUS_12_00("+12:00"),

	/**
	 * The PLUS_13_00.
	 */
	PLUS_13_00("+13:00"),

	/**
	 * The PLUS_13_45.
	 */
	PLUS_13_45("+13:45"),

	/**
	 * The PLUS_14_00.
	 */
	PLUS_14_00("+14:00");

	/**
	 * The time zone offset value.
	 */
	private final String timeZoneOffsetValue;

	/**
	 * Instantiates a new time zone offset.
	 *
	 * @param timeZoneOffset the time zone offset
	 */
	TimeZoneOffset(final String timeZoneOffset) {
		timeZoneOffsetValue = timeZoneOffset;
	}

	/**
	 * Gets the time zone offset.
	 *
	 * @return the time zone offset
	 */
	public String getTimeZoneOffset() {
		return timeZoneOffsetValue;
	}

}
