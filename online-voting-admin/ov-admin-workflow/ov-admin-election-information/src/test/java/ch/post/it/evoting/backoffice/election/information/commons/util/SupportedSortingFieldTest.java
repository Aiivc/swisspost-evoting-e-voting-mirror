/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.util;

import static org.junit.Assert.assertEquals;

import org.junit.Assert;
import org.junit.Test;

/**
 * The Class SupportedSortingFieldTest.
 */
public class SupportedSortingFieldTest {

	/**
	 * Test field names.
	 */
	@Test
	public void testFieldNames() {
		Assert.assertEquals("title", SupportedSortingField.TITLE.getFieldName());
		assertEquals("alias", SupportedSortingField.ALIAS.getFieldName());
		assertEquals("lastModified", SupportedSortingField.LAST_MODIFIED.getFieldName());
		assertEquals("status", SupportedSortingField.STATUS.getFieldName());
	}
}
