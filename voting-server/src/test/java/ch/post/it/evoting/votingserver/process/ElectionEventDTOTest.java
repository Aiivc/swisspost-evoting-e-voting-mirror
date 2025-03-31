/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class ElectionEventDTOTest {

	private String electionEventId;
	private String electionEventAlias;
	private String electionEventDescription;

	@BeforeEach
	void setup() {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		electionEventId = uuidGenerator.generate();
		electionEventAlias = electionEventId + "_alias";
		electionEventDescription = electionEventId + "_description";
	}

	@Test
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> new ElectionEventDTO(null, electionEventAlias, electionEventDescription));
		assertThrows(NullPointerException.class, () -> new ElectionEventDTO(electionEventId, null, electionEventDescription));
		assertThrows(NullPointerException.class, () -> new ElectionEventDTO(electionEventId, electionEventAlias, null));
	}

	@Test
	void constructWithNonUuidElectionEventIdThrows() {
		assertThrows(FailedValidationException.class, () -> new ElectionEventDTO("xyz", electionEventAlias, electionEventDescription));
	}

	@Test
	void constructWithAliasOrDescriptionNotValidUcsThrows() {
		assertThrows(FailedValidationException.class, () -> new ElectionEventDTO(electionEventId, "\uDFFF", electionEventDescription));
		assertThrows(FailedValidationException.class, () -> new ElectionEventDTO(electionEventId, electionEventAlias, "\uDFFF"));
	}

	@Test
	void constructWithValidArgumentsDoesNotThrow() {
		final ElectionEventDTO electionEventDTO = assertDoesNotThrow(
				() -> new ElectionEventDTO(electionEventId, electionEventAlias, electionEventDescription));
		assertEquals(electionEventId, electionEventDTO.electionEventId());
		assertEquals(electionEventAlias, electionEventDTO.electionEventAlias());
		assertEquals(electionEventDescription, electionEventDTO.electionEventDescription());
	}
}
