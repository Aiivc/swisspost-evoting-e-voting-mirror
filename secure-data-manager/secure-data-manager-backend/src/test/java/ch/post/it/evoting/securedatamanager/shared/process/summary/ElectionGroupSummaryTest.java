/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

class ElectionGroupSummaryTest {

	private String electionGroupId;
	private int electionGroupPosition;
	private ImmutableList<AuthorizationSummary> authorizations;
	private ImmutableList<ElectionSummary> elections;

	@BeforeEach
	void setUp() {
		final SummaryGenerator summaryGenerator = new SummaryGenerator();
		final ElectionGroupSummary electionGroupSummary = summaryGenerator.generateElectionGroupSummary();
		electionGroupId = electionGroupSummary.electionGroupIdentification();
		electionGroupPosition = electionGroupSummary.electionGroupPosition();
		authorizations = electionGroupSummary.authorizations();
		elections = electionGroupSummary.elections();
	}

	@Test
	@DisplayName("should create instance with valid inputs")
	void shouldCreateInstanceWithValidInputs() {
		assertDoesNotThrow(
				() -> new ElectionGroupSummary(electionGroupId, electionGroupPosition, elections, authorizations));
	}

	@Test
	@DisplayName("should throw exception when electionGroupIdentification is null")
	void shouldThrowExceptionWhenElectionGroupIdIsNull() {
		assertThrows(NullPointerException.class,
				() -> new ElectionGroupSummary(null, electionGroupPosition, elections, authorizations));
	}

	@Test
	@DisplayName("should throw exception when electionGroupPosition is negative")
	void shouldThrowExceptionWhenElectionGroupPositionIsNegative() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionGroupSummary(electionGroupId, -3, elections, authorizations));

		final String expected = "The election group position must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when elections is null")
	void shouldThrowExceptionWhenElectionsIsNull() {
		assertThrows(NullPointerException.class,
				() -> new ElectionGroupSummary(electionGroupId, electionGroupPosition, null, authorizations));
	}

	@Test
	@DisplayName("should throw exception when authorizations is null")
	void shouldThrowExceptionWhenAuthorizationsIsNull() {
		assertThrows(NullPointerException.class,
				() -> new ElectionGroupSummary(electionGroupId, electionGroupPosition, elections, null));
	}
}
