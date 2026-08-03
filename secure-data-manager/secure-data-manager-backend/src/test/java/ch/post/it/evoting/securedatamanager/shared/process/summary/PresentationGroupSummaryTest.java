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
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

@DisplayName("PresentationGroupSummary built with")
class PresentationGroupSummaryTest {

	private String presentationGroupIdentification;
	private int presentationGroupPosition;
	private ImmutableMap<String, String> presentationGroupDescription;
	private boolean abstentionAllowed;
	private ImmutableList<String> voteIdentifications;
	private ImmutableList<String> electionGroupIdentifications;

	@BeforeEach
	void setUp() {
		final SummaryGenerator summaryGenerator = new SummaryGenerator();
		final PresentationGroupSummary presentationGroupSummary = summaryGenerator.generatePresentationGroupSummary();
		presentationGroupIdentification = presentationGroupSummary.getPresentationGroupIdentification();
		presentationGroupPosition = presentationGroupSummary.getPresentationGroupPosition();
		presentationGroupDescription = presentationGroupSummary.getPresentationGroupDescription();
		abstentionAllowed = presentationGroupSummary.isAbstentionAllowed();
		voteIdentifications = presentationGroupSummary.getVoteIdentifications();
		electionGroupIdentifications = presentationGroupSummary.getElectionGroupIdentifications();
	}

	@Test
	@DisplayName("null presentationGroupIdentification throws NullPointerException")
	void nullPresentationGroupIdentificationThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(null)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(electionGroupIdentifications);
		assertThrows(NullPointerException.class, presentationGroupBuilder::build);
	}

	@Test
	@DisplayName("null presentationGroupDescription throws NullPointerException")
	void nullPresentationGroupDescriptionThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(null)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(electionGroupIdentifications);
		assertThrows(NullPointerException.class, presentationGroupBuilder::build);
	}

	@Test
	@DisplayName("null voteIdentifications throws NullPointerException")
	void nullVoteIdentificationsThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(null)
				.setElectionGroupIdentifications(electionGroupIdentifications);
		assertThrows(NullPointerException.class, presentationGroupBuilder::build);
	}

	@Test
	@DisplayName("null electionGroupIdentifications throws NullPointerException")
	void nullElectionGroupIdentificationsThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(null);
		assertThrows(NullPointerException.class, presentationGroupBuilder::build);
	}

	@Test
	@DisplayName("negative presentationGroupPosition throws IllegalArgumentException")
	void negativePresentationGroupPositionThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(-2)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(electionGroupIdentifications);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, presentationGroupBuilder::build);

		final String expected = "The presentation group position must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("zero presentationGroupPosition throws IllegalArgumentException")
	void zeroPresentationGroupPositionThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(0)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(electionGroupIdentifications);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, presentationGroupBuilder::build);

		final String expected = "The presentation group position must be strictly positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("empty voteIdentifications and electionGroupIdentifications throws IllegalArgumentException")
	void emptyVoteIdentificationsAndElectionGroupIdentificationsThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(ImmutableList.emptyList())
				.setElectionGroupIdentifications(ImmutableList.emptyList());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, presentationGroupBuilder::build);

		final String expected = "There must be at least one vote identification or election group identification.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("empty voteIdentifications and non empty electionGroupIdentifications does not throw")
	void emptyVoteIdentificationsAndNonEmptyElectionGroupIdentificationsDoesNotThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(ImmutableList.emptyList())
				.setElectionGroupIdentifications(electionGroupIdentifications);
		assertDoesNotThrow(presentationGroupBuilder::build);
	}

	@Test
	@DisplayName("non empty voteIdentifications and empty electionGroupIdentifications does not throw")
	void nonEmptyVoteIdentificationsAndEmptyElectionGroupIdentificationsDoesNotThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(ImmutableList.emptyList());
		assertDoesNotThrow(presentationGroupBuilder::build);
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParametersDoesNotThrows() {
		final PresentationGroupSummary.Builder presentationGroupBuilder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupIdentification)
				.setPresentationGroupPosition(presentationGroupPosition)
				.setPresentationGroupDescription(presentationGroupDescription)
				.setAbstentionAllowed(abstentionAllowed)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(electionGroupIdentifications);
		assertDoesNotThrow(presentationGroupBuilder::build);
	}
}