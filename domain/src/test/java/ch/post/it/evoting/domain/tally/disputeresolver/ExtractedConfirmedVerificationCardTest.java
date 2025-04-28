/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.generators.ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("An ExtractedConfirmedVerificationCard constructed with")
class ExtractedConfirmedVerificationCardTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();

	private String verificationCardId;
	private ExtractedPartiallyDecryptedPCC partiallyDecryptedPCC;
	private ExtractedEncryptedVote encryptedVote;
	private ImmutableList<String> hashedLongVoteCastReturnCodeShares;

	@BeforeEach
	void setup() {
		final ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator generator = new ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator();
		final ExtractedConfirmedVerificationCard extractedConfirmedVerificationCard = generator.generateExtractedConfirmedVerificationCard();

		verificationCardId = extractedConfirmedVerificationCard.verificationCardId();
		partiallyDecryptedPCC = extractedConfirmedVerificationCard.partiallyDecryptedPCC();
		encryptedVote = extractedConfirmedVerificationCard.encryptedVote();
		hashedLongVoteCastReturnCodeShares = extractedConfirmedVerificationCard.hashedLongVoteCastReturnCodeShares();
	}

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedConfirmedVerificationCard(null, partiallyDecryptedPCC, encryptedVote, hashedLongVoteCastReturnCodeShares));
		assertThrows(NullPointerException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, null, encryptedVote, hashedLongVoteCastReturnCodeShares));
		assertThrows(NullPointerException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, null, hashedLongVoteCastReturnCodeShares));
		assertThrows(NullPointerException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, encryptedVote, null));
	}

	@Test
	@DisplayName("an invalid verification card id throws IllegalArgumentException")
	void constructWithInvalidVerificationCardIdThrows() {
		assertThrows(FailedValidationException.class,
				() -> new ExtractedConfirmedVerificationCard("invalid verification card id", partiallyDecryptedPCC, encryptedVote,
						hashedLongVoteCastReturnCodeShares));
	}

	@Test
	@DisplayName("an invalid number of hashedLongVoteCastReturnCodeShares throws IllegalArgumentException")
	void constructWithInvalidNumberOfHashedLVCCSharesThrows() {
		final ImmutableList<String> invalidHashedLongVoteCastReturnCodeShares = Stream.generate(
						() -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.limit(ControlComponentNode.ids().size() + 1)
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, encryptedVote,
						invalidHashedLongVoteCastReturnCodeShares));

		final String expected = String.format("There must be exactly %s hashed Long Vote Cast Return Code shares.",
				ControlComponentNode.ids().size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid length of hashedLongVoteCastReturnCodeShares throws an IllegalArgumentException")
	void constructWithInvalidLengthOfHashedLVCCSharesThrows() {
		final ImmutableList<String> invalidLengthHashedLVCCShares = Stream.generate(
						() -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet))
				.limit(ControlComponentNode.ids().size())
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, encryptedVote,
						invalidLengthHashedLVCCShares));

		final String expected = String.format("The hashed long Vote Cast Return Code shares must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthHashedLVCCShares.getFirst().length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid base64 encoded hashedLongVoteCastReturnCodeShares throws a FailedValidationException")
	void constructWithInvalidBase64EncodedHashedLVCCSharesThrows() {
		final ImmutableList<String> invalidBase64EncodedHashedLVCCShares = Stream.generate(
						() -> "%" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet))
				.limit(ControlComponentNode.ids().size())
				.collect(ImmutableList.toImmutableList());

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, encryptedVote,
						invalidBase64EncodedHashedLVCCShares));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedHashedLVCCShares.getFirst());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different groups throws IllegalArgumentException")
	void constructWithDifferentGroupsThrows() {
		final ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator otherGroupGenerator = new ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator(
				GroupTestData.getGroupP59());
		final ExtractedPartiallyDecryptedPCC otherGroupPartiallyDecryptedPCC = otherGroupGenerator.generateExtractedConfirmedVerificationCard()
				.partiallyDecryptedPCC();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, otherGroupPartiallyDecryptedPCC, encryptedVote,
						hashedLongVoteCastReturnCodeShares));

		final String expected = "The encryption groups of the partially decrypted PCC and encrypted vote must be the same.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different number of selections throws IllegalArgumentException")
	void constructWithDifferentNumberOfSelectionsThrows() {
		final int numberOfSelections = encryptedVote.encryptedPartialChoiceReturnCodes().size();
		final ElGamalMultiRecipientCiphertext otherPsiEncryptedPartialChoiceReturnCodes = ElGamalMultiRecipientCiphertext.create(
				encryptedVote.encryptedPartialChoiceReturnCodes().getGamma(),
				encryptedVote.encryptedPartialChoiceReturnCodes().getPhis().subVector(0, numberOfSelections - 1)
		);
		final ExtractedEncryptedVote otherPsiExtractedEncryptedVote = new ExtractedEncryptedVote(encryptedVote.encryptedVote(),
				encryptedVote.exponentiatedEncryptedVote(), otherPsiEncryptedPartialChoiceReturnCodes);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, otherPsiExtractedEncryptedVote,
						hashedLongVoteCastReturnCodeShares));

		final String expected = "The size of the exponentiated gammas must be equal to the number of encrypted partial Choice Return Codes.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void constructWithValidArgumentsCreatesInstance() {
		assertDoesNotThrow(() -> new ExtractedConfirmedVerificationCard(verificationCardId, partiallyDecryptedPCC, encryptedVote,
				hashedLongVoteCastReturnCodeShares));
	}
}
