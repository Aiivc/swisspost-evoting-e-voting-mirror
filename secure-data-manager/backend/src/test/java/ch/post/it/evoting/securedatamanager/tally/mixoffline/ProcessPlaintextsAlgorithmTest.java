/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;

@DisplayName("ProcessPlaintexts with")
class ProcessPlaintextsAlgorithmTest {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final GqGroup GQ_GROUP = GroupTestData.getLargeGqGroup();
	private static ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;

	private List<GqElement> encodedVotingOptions;
	private GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes;
	private int numberOfSelectableVotes;
	private int numberOfAllowedWriteInsPlusOne;

	@BeforeAll
	static void setupAll() {
		processPlaintextsAlgorithm = new ProcessPlaintextsAlgorithm(new FactorizeService(), ElGamalFactory.createElGamal());
	}

	@BeforeEach
	void setup() {
		final GqElement five = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(5), GQ_GROUP);
		final GqElement seven = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(7), GQ_GROUP);
		final GqElement eleven = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(11), GQ_GROUP);
		encodedVotingOptions = List.of(five, seven, eleven);
		numberOfSelectableVotes = RANDOM.nextInt(120) + 1; // range [1, 120]
		numberOfAllowedWriteInsPlusOne = RANDOM.nextInt(5) + 1;
		final int n = RANDOM.nextInt(4) + 2;
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(GQ_GROUP);
		plaintextVotes = elGamalGenerator.genRandomMessageVector(n, numberOfAllowedWriteInsPlusOne);
	}

	@Test
	@DisplayName("processPlaintexts with number of selectable votes less than 1 throws an IllegalArgumentException")
	void processPlaintextsWithTooSmallNumberOfSelectableVotesThrows() {
		final int tooSmallNumberOfSelectableVotes = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(plaintextVotes, tooSmallNumberOfSelectableVotes, numberOfAllowedWriteInsPlusOne,
						encodedVotingOptions));
		assertEquals(
				String.format("The number of selectable voting options must be greater or equal to 1. [psi: %s]", tooSmallNumberOfSelectableVotes),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("processPlaintexts with number of selectable votes more than 120 throws an IllegalArgumentException")
	void processPlaintextsWithTooBigNumberOfSelectableVotesThrows() {
		final int tooBigNumberOfSelectableVotes = 121;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(plaintextVotes, tooBigNumberOfSelectableVotes, numberOfAllowedWriteInsPlusOne,
						encodedVotingOptions));
		assertEquals(
				String.format("The number of selectable voting options must be smaller or equal to 120. [psi: %s]", tooBigNumberOfSelectableVotes),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("processPlaintexts with number of write-ins + 1 less than 1 throws an IllegalArgumentException")
	void processPlaintextsWithTooSmallNumberOfAllowedWriteInsPlusOneThrows() {
		final int tooSmallNumberOfWriteInsPlusOne = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(plaintextVotes, numberOfSelectableVotes, tooSmallNumberOfWriteInsPlusOne,
						encodedVotingOptions));
		assertEquals(String.format("The number of allowed write-ins + 1 must be strictly greater than 0. [delta_hat: %s]",
				tooSmallNumberOfWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("processPlaintexts with number of write-ins + 1 bigger than number of elements in the decrypted votes throws an IllegalArgumentException")
	void processPlaintextsWithTooSmallBigNumberOfAllowedWriteInsPlusOneThrows() {
		final int tooBigNumberOfWriteInsPlusOne = plaintextVotes.getElementSize() + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(plaintextVotes, numberOfSelectableVotes, tooBigNumberOfWriteInsPlusOne,
						encodedVotingOptions));
		assertEquals(String.format(
				"The number of allowed write-ins + 1 must be smaller or equal to the number of elements in the decrypted votes. [delta_hat: %s, l: %s]",
				tooBigNumberOfWriteInsPlusOne, plaintextVotes.getElementSize()), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("processPlaintexts with non-prime encoded voting options throws an IllegalArgumentException")
	void processPlaintextsWithNonPrimeEncodedVotingOptionsThrows() {
		final GqElement twelve = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(12), GQ_GROUP);
		final List<GqElement> nonPrimeEncodedVotingOptions = List.of(twelve);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(plaintextVotes, numberOfSelectableVotes, numberOfAllowedWriteInsPlusOne,
						nonPrimeEncodedVotingOptions));
		assertEquals("The encoding primes must contain only prime numbers.", Throwables.getRootCause(exception).getMessage());
	}
}