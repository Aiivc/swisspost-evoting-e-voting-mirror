/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.domain.generators.ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator;

@DisplayName("An ExtractedEncryptedVote constructed with")
class ExtractedEncryptedVoteTest {

	private ElGamalMultiRecipientCiphertext encryptedVote;
	private ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
	private ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;
	private ElGamalGenerator elGamalGenerator;

	@BeforeEach
	void setup() {
		final ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator generator = new ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator();
		final ExtractedEncryptedVote extractedEncryptedVote = generator.generateExtractedConfirmedVerificationCard().encryptedVote();

		encryptedVote = extractedEncryptedVote.encryptedVote();
		exponentiatedEncryptedVote = extractedEncryptedVote.exponentiatedEncryptedVote();
		encryptedPartialChoiceReturnCodes = extractedEncryptedVote.encryptedPartialChoiceReturnCodes();

		elGamalGenerator = new ElGamalGenerator(encryptedVote.getGroup());
	}

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedEncryptedVote(null, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes));
		assertThrows(NullPointerException.class,
				() -> new ExtractedEncryptedVote(encryptedVote, null, encryptedPartialChoiceReturnCodes));
		assertThrows(NullPointerException.class,
				() -> new ExtractedEncryptedVote(encryptedVote, exponentiatedEncryptedVote, null));
	}

	@Test
	@DisplayName("an invalid encrypted vote size throws IllegalArgumentException")
	void constructWithInvalidEncryptedVoteSizeThrows() {
		final int invalidDelta = MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2;
		final ElGamalMultiRecipientCiphertext invalidEncryptedVote = elGamalGenerator.genRandomCiphertext(invalidDelta);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedEncryptedVote(invalidEncryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes));

		final String expected = String.format(
				"The size of the encrypted vote must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				invalidDelta, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("an invalid exponentiated encrypted vote size throws IllegalArgumentException")
	void constructWithInvalidExponentiatedEncryptedVoteSizeThrows() {
		final ElGamalMultiRecipientCiphertext invalidExponentiatedEncryptedVote = elGamalGenerator.genRandomCiphertext(3);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedEncryptedVote(encryptedVote, invalidExponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes));

		final String expected = "The size of the exponentiated encrypted vote must be equal to 1.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("an invalid encrypted partial choice return codes size throws IllegalArgumentException")
	void constructWithInvalidEncryptedPartialChoiceReturnCodesSizeThrows() {
		final int invalidPsi = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1;
		final ElGamalMultiRecipientCiphertext invalidEncryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(invalidPsi);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedEncryptedVote(encryptedVote, exponentiatedEncryptedVote, invalidEncryptedPartialChoiceReturnCodes));

		final String expected = String.format(
				"The size of the encrypted partial Choice Return Codes must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				invalidPsi, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different groups throws IllegalArgumentException")
	void constructWithDifferentGroupsThrows() {
		final ElGamalGenerator otherGroupElGamalGenerator = new ElGamalGenerator(GroupTestData.getGroupP59());
		final ElGamalMultiRecipientCiphertext otherGroupEncryptedVote = otherGroupElGamalGenerator.genRandomCiphertext(encryptedVote.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedEncryptedVote(otherGroupEncryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes));

		final String expected = "The encryption groups of the encrypted vote, exponentiated encrypted vote and encrypted partial choice return codes must be the same.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void constructWithValidArgumentsCreatesInstance() {
		assertDoesNotThrow(() -> new ExtractedEncryptedVote(encryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes));
	}
}
