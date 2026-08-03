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

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

class ElectionSummaryTest {

	private String electionId;
	private int electionPosition;
	private int electionType;
	private int primarySecondaryType;
	private ImmutableMap<String, String> electionDescription;
	private int numberOfMandates;
	private boolean writeInsAllowed;
	private int candidateAccumulation;
	private int numberOfCandidates;
	private int numberOfNonEmptyLists;
	private int numberOfUnionLists;

	@BeforeEach
	void setUp() {
		final SummaryGenerator summaryGenerator = new SummaryGenerator();
		final ElectionSummary electionSummary = summaryGenerator.generateElectionSummary();
		electionId = electionSummary.getElectionIdentification();
		electionPosition = electionSummary.getElectionPosition();
		electionType = electionSummary.getElectionType();
		primarySecondaryType = electionSummary.getPrimarySecondaryType();
		electionDescription = electionSummary.getElectionDescription();
		numberOfMandates = electionSummary.getNumberOfMandates();
		writeInsAllowed = electionSummary.isWriteInsAllowed();
		candidateAccumulation = electionSummary.getCandidateAccumulation();
		numberOfCandidates = electionSummary.getNumberOfCandidates();
		numberOfNonEmptyLists = electionSummary.getNumberOfNonEmptyLists();
		numberOfUnionLists = electionSummary.getNumberOfUnionLists();
	}

	@Test
	@DisplayName("should create instance with valid inputs")
	void shouldCreateInstanceWithValidInputs() {
		assertDoesNotThrow(() -> new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists)
				.build());
	}

	@Test
	@DisplayName("should throw exception when electionId is null")
	void shouldThrowExceptionWhenElectionIdIsNull() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(null)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when electionPosition is negative")
	void shouldThrowExceptionWhenElectionPositionIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(-2)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The election position must be positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when electionType is negative")
	void shouldThrowExceptionWhenElectionTypeIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(-2)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The election type must be either 1 or 2.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when electionType is smaller than 1")
	void shouldThrowExceptionWhenElectionTypeIsSmallerThanOne() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(0)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The election type must be either 1 or 2.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when electionType is greater than 2")
	void shouldThrowExceptionWhenElectionTypeIsGreaterThanTwo() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(3)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The election type must be either 1 or 2.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when primarySecondaryType is out of range")
	void shouldThrowExceptionWhenPrimarySecondaryTypeIsOutOfRange() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(4)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The primary secondary type must be equal to 0, 1 or 2.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when electionDescription is null")
	void shouldThrowExceptionWhenElectionDescriptionIsNull() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(null)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when numberOfMandates is zero")
	void shouldThrowExceptionWhenNumberOfMandatesIsZero() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(0)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The number of mandates must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when numberOfMandates is negative")
	void shouldThrowExceptionWhenNumberOfMandatesIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(-50)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The number of mandates must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when candidateAccumulation is negative")
	void shouldThrowExceptionWhenCandidateAccumulationIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(-50)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The candidate accumulation must be positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when numberOfCandidates is negative")
	void shouldThrowExceptionWhenNumberOfCandidatesIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(-50)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		assertThrows(IllegalArgumentException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when numberOfCandidates is zero")
	void shouldThrowExceptionWhenNumberOfCandidatesIsZero() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(0)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists);
		assertThrows(IllegalArgumentException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when numberOfNonEmptyLists is negative")
	void shouldThrowExceptionWhenNumberOfNonEmptyListsIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(-50)
				.setNumberOfUnionLists(numberOfUnionLists);
		assertThrows(IllegalArgumentException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when numberOfUnionLists is negative")
	void shouldThrowExceptionWhenNumberOfUnionListsIsNegative() {
		final ElectionSummary.Builder builder = new ElectionSummary.Builder()
				.setElectionIdentification(electionId)
				.setElectionPosition(electionPosition)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(electionDescription)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(-50);
		assertThrows(IllegalArgumentException.class, builder::build);
	}
}
