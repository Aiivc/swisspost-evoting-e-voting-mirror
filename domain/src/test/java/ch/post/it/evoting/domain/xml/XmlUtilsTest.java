/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.xml;

import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class XmlUtilsTest {

	private static Stream<Arguments> xsTokenNormalizeSource() {
		return Stream.of(
				Arguments.of("", ""),
				Arguments.of("normal", "normal"),
				Arguments.of(" ", ""),
				Arguments.of(" leadingSpace", "leadingSpace"),
				Arguments.of("trailingSpace ", "trailingSpace"),
				Arguments.of("	leadingTab", "leadingTab"),
				Arguments.of("trailingTab	", "trailingTab"),
				Arguments.of("\rleadingCarriageReturn", "leadingCarriageReturn"),
				Arguments.of("trailingCarriageReturn\r", "trailingCarriageReturn"),
				Arguments.of("  leadingSpace", "leadingSpace"),
				Arguments.of("trailingSpace  ", "trailingSpace"),
				Arguments.of("		leadingTab", "leadingTab"),
				Arguments.of("trailingTab		", "trailingTab"),
				Arguments.of("\r\rleadingCarriageReturn", "leadingCarriageReturn"),
				Arguments.of("trailingCarriageReturn\r\r", "trailingCarriageReturn"),
				Arguments.of("\r\n\t leadingMix", "leadingMix"),
				Arguments.of("trailingMix\n\r\t ", "trailingMix"),
				Arguments.of("single space", "single space"),
				Arguments.of("double  space", "double space"),
				Arguments.of("multiple       space", "multiple space"),
				Arguments.of("multiple \t\n\rmix", "multiple mix"),
				Arguments.of(" \t all   mix\n\r     test", "all mix test")
		);
	}

	@ParameterizedTest
	@MethodSource("xsTokenNormalizeSource")
	void xsTokenNormalize(String input, String expectedOutput) {
		String normalizedOutput = XmlUtils.xsTokenNormalize(input);
		assertEquals(expectedOutput, normalizedOutput);
	}

}