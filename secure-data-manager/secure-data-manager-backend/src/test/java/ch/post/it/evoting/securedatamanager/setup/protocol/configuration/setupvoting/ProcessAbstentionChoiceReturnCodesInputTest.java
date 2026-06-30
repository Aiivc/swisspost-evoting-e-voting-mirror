/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

@DisplayName("ProcessAbstentionChoiceReturnCodesInput constructor with")
class ProcessAbstentionChoiceReturnCodesInputTest {

	private static final ZqGroup Z2 = new ZqGroup(BigInteger.TWO);
	private static final ZqElement ZERO = ZqElement.create(0, Z2);
	private static final ZqElement ONE = ZqElement.create(1, Z2);

	private static final ImmutableList<String> SHORT_CRC = ImmutableList.of("1234", "5678", "1111", "2222", "3333", "4444");
	private static final ImmutableList<ZqElement> ABSTENTION_VECTOR = ImmutableList.of(ZERO, ONE, ZERO);
	private static final ImmutableList<String> SUFFIXES = ImmutableList.of("00", "02", "03");

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void nullArgumentsThrow() {
		assertThrows(NullPointerException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(null, ABSTENTION_VECTOR, SUFFIXES));
		assertThrows(NullPointerException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, null, SUFFIXES));
		assertThrows(NullPointerException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, ABSTENTION_VECTOR, null));
	}

	@Test
	@DisplayName("any abstentionVector element not in Z_2 throws IllegalArgumentException")
	void abstentionVectorElementNotInZ2Throws() {
		final ZqGroup z5 = new ZqGroup(BigInteger.valueOf(5));
		final ZqElement notZ2 = ZqElement.create(1, z5);
		final ImmutableList<ZqElement> badVector = ImmutableList.of(ZERO, notZ2, ZERO);
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, badVector, SUFFIXES));
	}

	@Test
	@DisplayName("abstentionVector and suffixes sizes differing throws IllegalArgumentException")
	void abstentionVectorAndSuffixesSizeMismatchThrows() {
		final ImmutableList<ZqElement> twoElements = ImmutableList.of(ZERO, ONE); // size=2, but SUFFIXES.size()=3
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, twoElements, SUFFIXES));
	}

	@Test
	@DisplayName("valid arguments construct successfully")
	void validInputConstructionSucceeds() {
		assertDoesNotThrow(() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, ABSTENTION_VECTOR, SUFFIXES));
	}

	@Test
	@DisplayName("empty abstentionVector throws IllegalArgumentException")
	void emptyAbstentionVectorThrows() {
		final ImmutableList<ZqElement> emptyAbstentionVector = ImmutableList.emptyList();
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, emptyAbstentionVector, SUFFIXES));
	}

	@Test
	@DisplayName("empty suffixes throws IllegalArgumentException")
	void emptySuffixesThrows() {
		final ImmutableList<String> emptySuffixes = ImmutableList.emptyList();
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, ABSTENTION_VECTOR, emptySuffixes));
	}

	@Test
	@DisplayName("shortChoiceReturnCodes containing non-digit characters throws IllegalArgumentException")
	void shortChoiceReturnCodesNonDigitThrows() {
		final ImmutableList<String> badCrc = ImmutableList.of("abcd", "5678", "1111", "2222", "3333", "4444");
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(badCrc, ABSTENTION_VECTOR, SUFFIXES));
	}

	@Test
	@DisplayName("shortChoiceReturnCodes having wrong length throws IllegalArgumentException")
	void shortChoiceReturnCodesWrongLengthThrows() {
		final ImmutableList<String> badCrc = ImmutableList.of("12", "5678", "1111", "2222", "3333", "4444");
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(badCrc, ABSTENTION_VECTOR, SUFFIXES));
	}

	@Test
	@DisplayName("suffixes containing non-digit characters throws IllegalArgumentException")
	void suffixesNonDigitThrows() {
		final ImmutableList<String> badSuffixes = ImmutableList.of("ab", "02", "03");
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, ABSTENTION_VECTOR, badSuffixes));
	}

	@Test
	@DisplayName("suffixes having wrong length throws IllegalArgumentException")
	void suffixesWrongLengthThrows() {
		final ImmutableList<String> badSuffixes = ImmutableList.of("0", "02", "03");
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesInput(SHORT_CRC, ABSTENTION_VECTOR, badSuffixes));
	}
}
