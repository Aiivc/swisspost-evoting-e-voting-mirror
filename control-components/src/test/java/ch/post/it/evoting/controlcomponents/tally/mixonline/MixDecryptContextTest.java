/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

@DisplayName("Constructing a MixDecryptContext with ")
class MixDecryptContextTest {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();
	private static final int UUID_LENGTH = 32;

	private String electionEventId;
	private String ballotBoxId;
	private int numberAllowedWriteInsPlusOne;

	@BeforeEach
	void setup() {
		electionEventId = RANDOM_SERVICE.genRandomBase16String(UUID_LENGTH).toLowerCase();
		ballotBoxId = RANDOM_SERVICE.genRandomBase16String(UUID_LENGTH).toLowerCase();
		numberAllowedWriteInsPlusOne = RANDOM.nextInt(10) + 1;
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> new MixDecryptContext(null, ballotBoxId, numberAllowedWriteInsPlusOne));
		assertThrows(NullPointerException.class, () -> new MixDecryptContext(electionEventId, null, numberAllowedWriteInsPlusOne));
	}

	@Test
	@DisplayName("invalid identifiers throws a FailedValidationException")
	void constructWithInvalidIdentifiersThrows() {
		final String badId = "badElectionEventId";
		assertThrows(FailedValidationException.class, () -> new MixDecryptContext(badId, ballotBoxId, numberAllowedWriteInsPlusOne));
		assertThrows(FailedValidationException.class, () -> new MixDecryptContext(electionEventId, badId, numberAllowedWriteInsPlusOne));
	}

	@Test
	@DisplayName("the number of allowed write-ins plus one too small throws an IllegalArgumentException")
	void constructWithTooSmallNumberOfAllowedWriteInsPlusOne() {
		assertThrows(IllegalArgumentException.class, () -> new MixDecryptContext(electionEventId, ballotBoxId, 0));
	}

	@Test
	@DisplayName("valid input is successful")
	void constructWithValidInputDoesNotThrow() {
		assertDoesNotThrow(() -> new MixDecryptContext(electionEventId, ballotBoxId, numberAllowedWriteInsPlusOne));
	}
}