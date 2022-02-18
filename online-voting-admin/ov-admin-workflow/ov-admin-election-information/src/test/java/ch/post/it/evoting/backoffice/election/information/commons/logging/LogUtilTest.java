/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.logging;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;

/**
 * The Class LogUtilTest.
 */
public class LogUtilTest {

	/**
	 * Test info.
	 */
	@Test
	public void testInfo() {
		LogUtil.info("Test");
		LogUtil.info(ActionOnResource.CREATE, "Test");
	}

	/**
	 * Test error.
	 */
	@Test
	public void testError() {
		LogUtil.error("Test");
		LogUtil.error(new Exception("test exception"));
		LogUtil.error(new Exception("test exception"), "test");
	}

	/**
	 * Test warn.
	 */
	@Test
	public void testWarn() {
		LogUtil.warn("Test");
		LogUtil.warn(ActionOnResource.CREATE, "Test");
	}

	/**
	 * Test debug.
	 */
	@Test
	public void testDebug() {
		LogUtil.debug("Test");
		LogUtil.debug(ActionOnResource.CREATE, "Test");
	}

	@Test
	public void testTrace() {
		LogUtil.trace("Test");
	}

}
