/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class VerificationCardStateEntityTest {

	@Test
	void updateStateDoesNotThrow() {
		final VerificationCardStateEntity verificationCardStateEntity = new VerificationCardStateEntity();
		final LocalDateTime initialStateDate = verificationCardStateEntity.getStateDate();

		final VerificationCardState sent = VerificationCardState.SENT;

		assertNotEquals(sent, verificationCardStateEntity.getState());

		assertDoesNotThrow(() -> verificationCardStateEntity.updateState(sent));

		assertEquals(sent, verificationCardStateEntity.getState());
		assertTrue(initialStateDate.isBefore(verificationCardStateEntity.getStateDate()));
	}

	@Test
	void updateStateThrowsOnNullInput() {
		final VerificationCardStateEntity verificationCardStateEntity = new VerificationCardStateEntity();

		assertThrows(NullPointerException.class, () -> verificationCardStateEntity.updateState(null));
	}
}