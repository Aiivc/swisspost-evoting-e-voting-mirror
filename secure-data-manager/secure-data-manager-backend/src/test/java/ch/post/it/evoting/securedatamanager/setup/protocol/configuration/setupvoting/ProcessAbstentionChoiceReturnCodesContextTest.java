/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

@DisplayName("ProcessAbstentionChoiceReturnCodesContext constructor with")
class ProcessAbstentionChoiceReturnCodesContextTest {

	private static final ZqGroup Z2 = new ZqGroup(BigInteger.TWO);
	private static final ZqElement ZERO = ZqElement.create(0, Z2);
	private static final ZqElement ONE = ZqElement.create(1, Z2);

	private static final int PG0 = 0;
	private static final int PG1 = 1;
	private static final int PG2 = 2;

	private static ImmutableList<Integer> presentationGroups;
	private static ImmutableList<ZqElement> abstentionGroups;
	private static ImmutableList<Integer> psiVector;

	@BeforeAll
	static void setUp() {
		presentationGroups = ImmutableList.of(PG0, PG1, PG2);
		abstentionGroups = ImmutableList.of(ZERO, ONE, ONE);
		psiVector = ImmutableList.of(2, 3, 1);
	}

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void nullArgumentsThrow() {
		assertThrows(NullPointerException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(null, abstentionGroups, psiVector));
		assertThrows(NullPointerException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, null, psiVector));
		assertThrows(NullPointerException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, abstentionGroups, null));
	}

	@Test
	@DisplayName("presentationGroups decreasing throws IllegalArgumentException")
	void presentationGroupsDecreasingThrows() {
		final ImmutableList<Integer> badPg = ImmutableList.of(PG0, PG1, PG0); // 1 → 0: decreasing
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(badPg, abstentionGroups, psiVector));
	}

	@Test
	@DisplayName("presentationGroups skipping a group index throws IllegalArgumentException")
	void presentationGroupsSkippingGroupThrows() {
		final ImmutableList<Integer> badPg = ImmutableList.of(PG0, PG0, PG2); // 0 → 2: skips group 1
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(badPg, abstentionGroups, psiVector));
	}

	@Test
	@DisplayName("last presentationGroup not matching abstentionGroups size throws IllegalArgumentException")
	void lastPresentationGroupMismatchAbstentionGroupsSizeThrows() {
		final ImmutableList<ZqElement> twoAbstentionGroups = ImmutableList.of(ZERO, ONE); // size=2, but getLast([0,1,2])+1=3
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, twoAbstentionGroups, psiVector));
		final String expectedErrorMessage = "The length of the abstentionGroup vector must correspond to the last presentation group. [last presentation group: %s, abstentionGroup.size: %s]".formatted(
				presentationGroups.getLast(), twoAbstentionGroups.size());
		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("any abstentionGroups element not in Z_2 throws IllegalArgumentException")
	void abstentionGroupsElementNotInZ2Throws() {
		final ZqGroup z5 = new ZqGroup(BigInteger.valueOf(5));
		final ZqElement notZ2 = ZqElement.create(1, z5);
		final ImmutableList<ZqElement> badAg = ImmutableList.of(ZERO, notZ2, ONE);
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, badAg, psiVector));
	}

	@Test
	@DisplayName("selectableVotingOptions size not matching presentationGroups size throws IllegalArgumentException")
	void selectableVotingOptionsSizeMismatchThrows() {
		final ImmutableList<Integer> twoOptions = ImmutableList.of(2, 3); // size=2, but presentationGroups.size()=3
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, abstentionGroups, twoOptions));
	}

	@Test
	@DisplayName("valid arguments construct successfully")
	void validContextConstructionSucceeds() {
		assertDoesNotThrow(() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, abstentionGroups, psiVector));
	}

	@Test
	@DisplayName("empty presentationGroups throws IllegalArgumentException")
	void emptyPresentationGroupsThrows() {
		final ImmutableList<Integer> emptyPresentationGroups = ImmutableList.emptyList();
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(emptyPresentationGroups, abstentionGroups, psiVector));
	}

	@Test
	@DisplayName("empty abstentionGroups throws IllegalArgumentException")
	void emptyAbstentionGroupsThrows() {
		final ImmutableList<ZqElement> emptyAbstentionGroups = ImmutableList.emptyList();
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, emptyAbstentionGroups, psiVector));
	}

	@Test
	@DisplayName("empty selectableVotingOptions throws IllegalArgumentException")
	void emptySelectableVotingOptionsThrows() {
		final ImmutableList<Integer> emptySelectableVotingOptions = ImmutableList.emptyList();
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, abstentionGroups, emptySelectableVotingOptions));
	}

	@Test
	@DisplayName("first presentationGroup not zero throws IllegalArgumentException")
	void firstPresentationGroupNotZeroThrows() {
		final ImmutableList<Integer> badPg = ImmutableList.of(PG1, PG1, PG2);
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(badPg, abstentionGroups, psiVector));
	}

	@Test
	@DisplayName("selectableVotingOptions containing non-positive value throws IllegalArgumentException")
	void nonPositiveSelectableVotingOptionsThrows() {
		final ImmutableList<Integer> badPsi = ImmutableList.of(2, 0, 1);
		assertThrows(IllegalArgumentException.class,
				() -> new ProcessAbstentionChoiceReturnCodesContext(presentationGroups, abstentionGroups, badPsi));
	}
}
