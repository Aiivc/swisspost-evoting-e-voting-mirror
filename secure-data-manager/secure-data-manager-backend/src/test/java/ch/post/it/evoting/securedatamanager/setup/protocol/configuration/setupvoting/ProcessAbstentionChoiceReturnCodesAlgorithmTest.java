/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.math.TestRandomService;
import ch.post.it.evoting.cryptoprimitives.math.Base10Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

@DisplayName("calling processAbstentionChoiceReturnCodes with")
class ProcessAbstentionChoiceReturnCodesAlgorithmTest {

	private static final TestRandomService randomService = new TestRandomService();

	private static final ZqGroup Z2 = new ZqGroup(BigInteger.TWO);
	private static final ZqElement ZERO = ZqElement.create(0, Z2);
	private static final ZqElement ONE = ZqElement.create(1, Z2);

	// Z_3 group for presentation group elements (group indices 0, 1, 2).
	private static final int PG0 = 0; // election 0 → group 0
	private static final int PG1 = 1; // election 1 → group 1
	private static final int PG2 = 2; // election 2 → group 2

	private static final ProcessAbstentionChoiceReturnCodesAlgorithm algorithm = new ProcessAbstentionChoiceReturnCodesAlgorithm();

	// Three elections, one per group:
	//   election 0 → group 0  (abstention not allowed)
	//   election 1 → group 1  (abstention allowed)
	//   election 2 → group 2  (abstention allowed)
	private static ImmutableList<Integer> presentationGroups;
	private static ImmutableList<ZqElement> abstentionGroups;

	private ImmutableList<String> shortCrc;
	private ImmutableList<String> suffixes;

	private ProcessAbstentionChoiceReturnCodesContext context;

	@BeforeAll
	static void setUpAll() {
		presentationGroups = ImmutableList.of(PG0, PG1, PG2);
		abstentionGroups = ImmutableList.of(ZERO, ONE, ONE);
	}

	@BeforeEach
	void setUp() {
		final ImmutableList<Integer> psiVector = presentationGroups.stream()
				.map(_ -> randomService.genRandomInteger(10) + 1)
				.collect(toImmutableList());
		final int totalCRCs = psiVector.stream().mapToInt(Integer::intValue).sum();
		shortCrc = IntStream.range(0, totalCRCs)
				.mapToObj(_ -> randomService.genRandomString(4, Base10Alphabet.getInstance()))
				.collect(toImmutableList());
		suffixes = randomService.genUniqueDecimalStrings(2, presentationGroups.size());
		context = new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, abstentionGroups, psiVector);
	}


	@Nested
	@DisplayName("happy path")
	class HappyPath {

		@Test
		@DisplayName("all-zero abstention vector returns empty list")
		void allZeroReturnsEmpty() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ZERO, ZERO);
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes));
			assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("exactly one abstaining group returns one ACC")
		void oneAbstainingGroupReturnsOneAcc() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ZERO);
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes));
			assertEquals(1, result.size());
		}

		@Test
		@DisplayName("multiple abstaining groups return one ACC per group")
		void multipleAbstainingGroupsReturnMultipleACCs() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ONE);
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes));
			assertEquals(2, result.size());
		}

		@Test
		@DisplayName("each ACC has length 6")
		void eachAccHasLengthSix() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ONE);
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes));
			result.forEach(acc -> assertEquals(6, acc.length()));
		}

		@Test
		@DisplayName("each ACC ends with the suffix of its presentation group")
		void eachAccEndsWithGroupSuffix() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ONE);
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes));
			assertTrue(result.get(0).endsWith(suffixes.get(1)));
			assertTrue(result.get(1).endsWith(suffixes.get(2)));
		}

		@Test
		@DisplayName("same inputs produce identical output")
		void deterministicOutput() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ONE);
			final ProcessAbstentionChoiceReturnCodesInput input = new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes);
			final ImmutableList<String> result1 = algorithm.processAbstentionChoiceReturnCodes(context, input);
			final ImmutableList<String> result2 = algorithm.processAbstentionChoiceReturnCodes(context, input);
			assertEquals(result1, result2);
		}

		@Test
		@DisplayName("CRCs from non-abstaining groups do not affect other groups' ACCs")
		void groupIsolation() {
			final ImmutableList<ZqElement> abstainGroup1 = ImmutableList.of(ZERO, ONE, ZERO);
			final ImmutableList<ZqElement> abstainGroup2 = ImmutableList.of(ZERO, ZERO, ONE);
			final ImmutableList<String> result1 = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, abstainGroup1, suffixes));
			final ImmutableList<String> result2 = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, abstainGroup2, suffixes));
			assertNotEquals(result1.get(0), result2.get(0));
		}

		@Test
		@DisplayName("single presentation group gives expected output")
		void singlePresentationGroup() {
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(
					new ProcessAbstentionChoiceReturnCodesContext(ImmutableList.of(PG0), ImmutableList.of(ONE), ImmutableList.of(3)),
					new ProcessAbstentionChoiceReturnCodesInput(ImmutableList.of("1111", "2222", "3333"), ImmutableList.of(ONE), ImmutableList.of("02")));
			assertEquals(1, result.size());
			assertEquals("666602", result.get(0));
		}

		@Test
		@DisplayName("each ACC consists only of decimal digits")
		void accContainsOnlyDecimalDigits() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ONE);
			final ImmutableList<String> result = algorithm.processAbstentionChoiceReturnCodes(context,
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes));
			result.forEach(acc -> assertTrue(acc.matches("\\d{6}"), "ACC must contain only decimal digits: " + acc));
		}
	}

	@Nested
	@DisplayName("invalid inputs")
	class InvalidInputs {

		@Test
		@DisplayName("null context or input throws NullPointerException")
		void nullContextOrInputThrows() {
			final ProcessAbstentionChoiceReturnCodesInput input =
					new ProcessAbstentionChoiceReturnCodesInput(shortCrc, ImmutableList.of(ZERO, ONE, ZERO), suffixes);
			assertThrows(NullPointerException.class, () -> algorithm.processAbstentionChoiceReturnCodes(null, input));
			assertThrows(NullPointerException.class, () -> algorithm.processAbstentionChoiceReturnCodes(context, null));
		}

		@Test
		@DisplayName("abstentionVector length mismatch throws IllegalArgumentException")
		void abstentionVectorLengthMismatchThrows() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE); // size 2, matches twoSuffixes
			final ImmutableList<String> twoSuffixes = ImmutableList.of("00", "02"); // size 2 == a.size(), but eta=3
			final ProcessAbstentionChoiceReturnCodesInput input = new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, twoSuffixes);
			assertThrows(IllegalArgumentException.class,
					() -> algorithm.processAbstentionChoiceReturnCodes(context, input));
		}

		@Test
		@DisplayName("shortChoiceReturnCodes length mismatch throws IllegalArgumentException")
		void shortChoiceReturnCodesLengthMismatchThrows() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ZERO);
			final ImmutableList<String> tooShort = ImmutableList.of("1234", "5678"); // only 2, need sum(psi)
			final ProcessAbstentionChoiceReturnCodesInput input = new ProcessAbstentionChoiceReturnCodesInput(tooShort, a, suffixes);
			assertThrows(IllegalArgumentException.class,
					() -> algorithm.processAbstentionChoiceReturnCodes(context, input));
		}

		@Test
		@DisplayName("abstaining from a group that does not allow abstention throws IllegalArgumentException")
		void abstainFromGroupWithNoAbstentionThrows() {
			// group 0 has ag[0]=ZERO (no abstention), but a[0]=ONE
			final ImmutableList<ZqElement> a = ImmutableList.of(ONE, ZERO, ZERO);
			final ProcessAbstentionChoiceReturnCodesInput input = new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, suffixes);
			assertThrows(IllegalArgumentException.class,
					() -> algorithm.processAbstentionChoiceReturnCodes(context, input));
		}

		@Test
		@DisplayName("duplicate suffixes throws IllegalArgumentException")
		void duplicateSuffixesThrows() {
			final ImmutableList<ZqElement> a = ImmutableList.of(ZERO, ONE, ONE);
			final ImmutableList<String> duplicateSuffixes = ImmutableList.of("00", "02", "02"); // "02" repeated
			final ProcessAbstentionChoiceReturnCodesInput input = new ProcessAbstentionChoiceReturnCodesInput(shortCrc, a, duplicateSuffixes);
			assertThrows(IllegalArgumentException.class,
					() -> algorithm.processAbstentionChoiceReturnCodes(context, input));
		}
	}
}
