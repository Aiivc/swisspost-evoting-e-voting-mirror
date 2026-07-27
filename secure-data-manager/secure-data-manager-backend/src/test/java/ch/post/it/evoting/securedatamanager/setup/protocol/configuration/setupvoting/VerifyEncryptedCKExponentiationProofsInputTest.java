/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

@DisplayName("VerifyEncryptedCKExponentiationProofsInput with")
class VerifyEncryptedCKExponentiationProofsInputTest extends TestGroupSetup {

	private static int numberOfControlComponents;
	private static ElGamalMultiRecipientCiphertext encryptedHashedConfirmationKey;
	private static GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterVoteCastReturnCodeGenerationPublicKeys;
	private static GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedConfirmationKey;
	private static GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation;

	@BeforeAll
	static void setUpAll() {
		numberOfControlComponents = ControlComponentNode.numberOfIds();
		encryptedHashedConfirmationKey = elGamalGenerator.genRandomCiphertext(1);
		voterVoteCastReturnCodeGenerationPublicKeys = Stream.generate(() -> elGamalGenerator.genRandomPublicKey(1))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		exponentiatedEncryptedHashedConfirmationKey = elGamalGenerator.genRandomCiphertextVector(numberOfControlComponents, 1);
		proofsOfCorrectExponentiation = Stream.generate(
						() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
	}

	@ParameterizedTest
	@MethodSource("provideNullParameters")
	@DisplayName("null parameters throws NullPointerException")
	void nullParametersThrows(final ElGamalMultiRecipientCiphertext encryptedHashedConfirmationKey,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterVoteCastReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedConfirmationKey,
			final GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation) {
		assertThrows(NullPointerException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				encryptedHashedConfirmationKey,
				voterVoteCastReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedConfirmationKey,
				proofsOfCorrectExponentiation
		));
	}

	@ParameterizedTest
	@MethodSource("provideOtherGroupParameters")
	@DisplayName("other group parameters throws IllegalArgumentException")
	void otherGroupParametersThrows(final ElGamalMultiRecipientCiphertext encryptedHashedConfirmationKey,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterVoteCastReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedConfirmationKey) {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				encryptedHashedConfirmationKey,
				voterVoteCastReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedConfirmationKey,
				proofsOfCorrectExponentiation
		));

		final String expected = "All input elements must have the same encryption group.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("other group proofs throws IllegalArgumentException")
	void otherGroupProofsThrows() {
		final GroupVector<ExponentiationProof, ZqGroup> differentOrderGroup = Stream.generate(
						() -> new ExponentiationProof(otherZqGroupGenerator.genRandomZqElementMember(), otherZqGroupGenerator.genRandomZqElementMember()))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				encryptedHashedConfirmationKey,
				voterVoteCastReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedConfirmationKey,
				differentOrderGroup));

		final String expected = "The group of the proofs of correct exponentiation must have the same order as the input's encryption group.";
		assertEquals(expected, exception.getMessage());
	}

	@ParameterizedTest
	@MethodSource("provideDifferentSizeParameters")
	@DisplayName("different size parameters throws IllegalArgumentException")
	void differentSizeParametersThrows(final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterVoteCastReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedConfirmationKey,
			final GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation) {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				encryptedHashedConfirmationKey,
				voterVoteCastReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedConfirmationKey,
				proofsOfCorrectExponentiation
		));

		final String expected = "All input elements must have the same size.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("wrong number of control components throws IllegalArgumentException")
	void wrongNumberOfControlComponentsThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> wrongSizePublicKeys = Stream.generate(() -> elGamalGenerator.genRandomPublicKey(1))
				.limit(numberOfControlComponents + 1)
				.collect(toGroupVector());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> wrongSizeCiphertexts = elGamalGenerator.genRandomCiphertextVector(
				numberOfControlComponents + 1, 1);
		final GroupVector<ExponentiationProof, ZqGroup> wrongSizeProofs = Stream.generate(
						() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.limit(numberOfControlComponents + 1)
				.collect(toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				encryptedHashedConfirmationKey,
				wrongSizePublicKeys,
				wrongSizeCiphertexts,
				wrongSizeProofs));

		final String expected = String.format(
				"The size of each input element must be equal to the number of control components. [expected: %s, actual: %s]",
				numberOfControlComponents, numberOfControlComponents + 1);
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("different ciphertexts element size throws IllegalArgumentException")
	void differentCiphertextsElementSizeThrows() {
		final ElGamalMultiRecipientCiphertext differentElementSizeCiphertext = elGamalGenerator.genRandomCiphertext(2);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				differentElementSizeCiphertext,
				voterVoteCastReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedConfirmationKey,
				proofsOfCorrectExponentiation));

		final String expected = "The exponentiated, encrypted, hashed Confirmation Key must have the same size as the encrypted, hashed Confirmation Key.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("too big confirmation key size throws IllegalArgumentException")
	void tooBigConfirmationKeySizeThrows() {
		final ElGamalMultiRecipientCiphertext tooBigConfirmationKey = elGamalGenerator.genRandomCiphertext(2);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> tooBigExponentiatedConfirmationKey = elGamalGenerator.genRandomCiphertextVector(
				numberOfControlComponents, 2);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				tooBigConfirmationKey,
				voterVoteCastReturnCodeGenerationPublicKeys,
				tooBigExponentiatedConfirmationKey,
				proofsOfCorrectExponentiation));

		final String expected = "The encrypted, hashed Confirmation Key and the exponentiated, encrypted, hashed Confirmation Key must have one gamma and one phi.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("too big public key size throws IllegalArgumentException")
	void tooBigPublicKeySizeThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooBigPublicKeySize = Stream.generate(
						() -> elGamalGenerator.genRandomPublicKey(2))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedCKExponentiationProofsInput(
				encryptedHashedConfirmationKey,
				tooBigPublicKeySize,
				exponentiatedEncryptedHashedConfirmationKey,
				proofsOfCorrectExponentiation));

		final String expected = "The Voter Vote Cast Return Code Generation public keys must have 1 element.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParametersDoesNotThrow() {
		assertDoesNotThrow(() -> new VerifyEncryptedCKExponentiationProofsInput(encryptedHashedConfirmationKey,
				voterVoteCastReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedConfirmationKey, proofsOfCorrectExponentiation));
	}

	private static Stream<Arguments> provideNullParameters() {
		return Stream.of(
				Arguments.of(null, voterVoteCastReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedConfirmationKey,
						proofsOfCorrectExponentiation),
				Arguments.of(encryptedHashedConfirmationKey, null, exponentiatedEncryptedHashedConfirmationKey,
						proofsOfCorrectExponentiation),
				Arguments.of(encryptedHashedConfirmationKey, voterVoteCastReturnCodeGenerationPublicKeys, null, proofsOfCorrectExponentiation),
				Arguments.of(encryptedHashedConfirmationKey, voterVoteCastReturnCodeGenerationPublicKeys,
						exponentiatedEncryptedHashedConfirmationKey, null)
		);
	}

	private static Stream<Arguments> provideOtherGroupParameters() {
		final ElGamalMultiRecipientCiphertext otherGroupCiphertext = otherGroupElGamalGenerator.genRandomCiphertext(1);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherGroupCiphertexts = otherGroupElGamalGenerator.genRandomCiphertextVector(
				numberOfControlComponents, 1);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherGroupPublicKeys = Stream.generate(
						() -> otherGroupElGamalGenerator.genRandomPublicKey(1))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		return Stream.of(
				Arguments.of(otherGroupCiphertext, voterVoteCastReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedConfirmationKey),
				Arguments.of(encryptedHashedConfirmationKey, otherGroupPublicKeys, exponentiatedEncryptedHashedConfirmationKey),
				Arguments.of(encryptedHashedConfirmationKey, voterVoteCastReturnCodeGenerationPublicKeys, otherGroupCiphertexts)
		);
	}

	private static Stream<Arguments> provideDifferentSizeParameters() {
		final int differentSize = numberOfControlComponents + 1;
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> differentSizeCiphertexts = elGamalGenerator.genRandomCiphertextVector(
				differentSize, 1);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> differentSizePublicKeys = Stream.generate(
						() -> elGamalGenerator.genRandomPublicKey(1))
				.limit(differentSize)
				.collect(toGroupVector());
		final GroupVector<ExponentiationProof, ZqGroup> differentSizeProofs = Stream.generate(
						() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.limit(differentSize)
				.collect(toGroupVector());
		return Stream.of(
				Arguments.of(differentSizePublicKeys, exponentiatedEncryptedHashedConfirmationKey, proofsOfCorrectExponentiation),
				Arguments.of(voterVoteCastReturnCodeGenerationPublicKeys, differentSizeCiphertexts, proofsOfCorrectExponentiation),
				Arguments.of(voterVoteCastReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedConfirmationKey, differentSizeProofs)
		);
	}
}
