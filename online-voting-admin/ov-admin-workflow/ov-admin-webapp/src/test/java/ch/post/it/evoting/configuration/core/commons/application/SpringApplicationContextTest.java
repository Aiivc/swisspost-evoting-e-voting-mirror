/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.GenericWebApplicationContext;

import ch.post.it.evoting.configuration.core.ballotBox.service.impl.BallotBoxProxyImpl;

/**
 * The Class SpringApplicationContextTest.
 */
public class SpringApplicationContextTest {

	/**
	 * The class under test.
	 */
	private ApplicationContextAwareCore classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new ApplicationContextAwareCore();
	}

	/**
	 * Test get bean.
	 */
	@Test(expected = IllegalStateException.class)
	public void testGetBean() {

		ApplicationContext appCtx = new GenericWebApplicationContext();

		classUnderTest.setApplicationContext(appCtx);
		ApplicationContextAwareCore.getBean(BallotBoxProxyImpl.class);
	}

}
