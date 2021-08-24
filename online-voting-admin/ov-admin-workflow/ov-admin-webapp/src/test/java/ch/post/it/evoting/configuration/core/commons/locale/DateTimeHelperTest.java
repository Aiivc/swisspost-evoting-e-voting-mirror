/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.locale;

import static org.junit.Assert.assertTrue;

import java.util.Calendar;

import org.junit.Test;

/**
 * The Class DateTimeHelperTest.
 */
public class DateTimeHelperTest {

	/**
	 * Test is date part the same.
	 */
	@Test
	public void testIsDatePartTheSame() {
		Calendar now = Calendar.getInstance();
		assertTrue(DateTimeHelper.isDatePartTheSame(now, now));
	}
}
