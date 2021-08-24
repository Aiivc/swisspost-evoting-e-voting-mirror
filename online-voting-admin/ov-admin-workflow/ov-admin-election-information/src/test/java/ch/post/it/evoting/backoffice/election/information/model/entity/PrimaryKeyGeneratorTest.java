/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import org.junit.Assert;
import org.junit.Test;

/**
 * The Class PrimaryKeyGeneratorTest.
 */
public class PrimaryKeyGeneratorTest {

	/**
	 * Test generation of primary keys.
	 */
	@Test
	public void testGenerationOfPrimaryKeys() {
		Assert.assertEquals(32, PrimaryKeyGenerator.generate().length());
	}
}
