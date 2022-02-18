/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.logout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * The Class CustomRequestMatcherTest.
 */
public class CustomRequestMatcherTest {

	/**
	 * The class under test.
	 */
	private CustomRequestMatcher classUnderTest;

	/**
	 * The request.
	 */
	private MockHttpServletRequest request;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new CustomRequestMatcher();
		request = new MockHttpServletRequest();
	}

	/**
	 * Test matches true.
	 */
	@Test
	public void testMatchesTrue() {
		request.setRequestURI("/login");

		final boolean bool = classUnderTest.matches(request);

		assertTrue(bool);
	}

	/**
	 * Test matches false.
	 */
	@Test
	public void testMatchesFalse() {
		request.setRequestURI("/test");

		final boolean bool = classUnderTest.matches(request);

		assertFalse(bool);
	}
}
