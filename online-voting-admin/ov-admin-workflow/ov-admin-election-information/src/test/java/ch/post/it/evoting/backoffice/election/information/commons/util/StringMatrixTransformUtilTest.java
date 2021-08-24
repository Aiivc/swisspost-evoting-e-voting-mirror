/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.util;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class StringMatrixTransformUtilTest {

	@Test
	public void fromStringToMatrix() {

		List<List<String>> result = StringMatrixTransformUtil.fromStringToMatrix("[[\"Alias1\",\"Alias2\"]]");

		assertEquals(1, result.size());
		assertEquals(2, result.get(0).size());
		assertEquals("Alias1", result.get(0).get(0));
		assertEquals("Alias2", result.get(0).get(1));
	}

	@Test
	public void fromMatrixToString() {

		List<List<String>> matrix = Arrays.asList(Arrays.asList("Alias1", "Alias2"), Arrays.asList("Alias3", "Alias4"));
		String result = StringMatrixTransformUtil.fromMatrixToString(matrix, "questionId");

		assertEquals("[[\"Alias1\",\"Alias2\"],[\"Alias3\",\"Alias4\"]]", result);
	}
}
