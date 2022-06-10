/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.BigIntegerOperationsService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;

@DisplayName("A PrimesMappingTableEntry")
class PrimesMappingTableEntryTest extends TestGroupSetup {

	private static final String actualVotingOption = "actualVotingOption";
	private static GqElement encodedVotingOption;

	@BeforeAll
	static void setUpAll() {
		do {
			encodedVotingOption = gqGroupGenerator.genMember();
		} while (encodedVotingOption.equals(gqGroup.getGenerator()) ||
				!BigIntegerOperationsService.isSmallPrime(encodedVotingOption.getValue()));
	}

	@Test
	@DisplayName("created with a null actual voting option, throws a NullPointerException.")
	void nullActualVotingOption() {
		assertThrows(NullPointerException.class, () -> new PrimesMappingTableEntry(null, encodedVotingOption));
	}

	@Test
	@DisplayName("created with a null encoded voting option, throws a NullPointerException.")
	void nullEncodedVotingOption() {
		assertThrows(NullPointerException.class, () -> new PrimesMappingTableEntry(actualVotingOption, null));
	}

	@Test
	@DisplayName("created with a non-null values does not throw.")
	void withNonNullValuesDoesNotThrow() {
		assertDoesNotThrow(() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption));
	}
}
