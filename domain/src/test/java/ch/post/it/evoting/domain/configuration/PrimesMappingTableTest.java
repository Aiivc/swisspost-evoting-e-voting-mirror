/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

@DisplayName("A PrimesMappingTable")
class PrimesMappingTableTest {

	private static final String actualVotingOption = "actualVotingOption";
	private static final String otherActualVotingOption = "otherActualVotingOption";
	private static final GqGroup gqGroup = GroupTestData.getGroupP59();
	private static final int desiredNumberOfPrimes = 3;
	private static List<PrimesMappingTableEntry> primesMappingTableEntries;

	@BeforeAll
	static void setUpAll() {
		GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers;
		do {
			smallPrimeGroupMembers = PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes);
		} while (new HashSet<>(smallPrimeGroupMembers).size() != smallPrimeGroupMembers.size()); // avoid duplicates.

		primesMappingTableEntries = List.of(
				new PrimesMappingTableEntry(actualVotingOption, smallPrimeGroupMembers.get(0)),
				new PrimesMappingTableEntry(actualVotingOption, smallPrimeGroupMembers.get(1)),
				new PrimesMappingTableEntry(otherActualVotingOption, smallPrimeGroupMembers.get(2))
		);
	}

	@Test
	@DisplayName("from a null entry, throws a NullPointerException.")
	void addNullEntryThrows() {
		assertThrows(NullPointerException.class, () -> PrimesMappingTable.from(null));
	}

	@Test
	@DisplayName("from a non-null entry, behaves as expected.")
	void addBehavesAsExpected() {
		assertEquals(0, PrimesMappingTable.from(List.of()).size());
		assertEquals(desiredNumberOfPrimes, PrimesMappingTable.from(primesMappingTableEntries).size());
	}

	@Test
	@DisplayName("from an entries containing duplicated encoded voting options, throws an IllegalArgumentException.")
	void addAlreadyExistingEncodedVotingOptionEntryThrows() {

		final List<PrimesMappingTableEntry> duplicatedPrimesMappingTableEntries = List.of(primesMappingTableEntries.get(0),
				primesMappingTableEntries.get(0));

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(duplicatedPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries contain duplicated encoded voting options.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}
}
