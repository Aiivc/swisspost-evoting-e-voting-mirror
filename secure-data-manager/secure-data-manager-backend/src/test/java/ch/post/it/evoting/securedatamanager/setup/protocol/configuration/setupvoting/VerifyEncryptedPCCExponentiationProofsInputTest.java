/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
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

@DisplayName("VerifyPCCEncryptedExponentiationProofsInput with")
class VerifyEncryptedPCCExponentiationProofsInputTest extends TestGroupSetup {

	private static int numberOfControlComponents;
	private static int numberOfVotingOptions;
	private static ElGamalMultiRecipientCiphertext encryptedHashedPartialChoiceReturnCodes;
	private static GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterChoiceReturnCodeGenerationPublicKeys;
	private static GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodes;
	private static GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation;

	@BeforeAll
	static void setUpAll() {
		numberOfControlComponents = ControlComponentNode.numberOfIds();
		numberOfVotingOptions = 3;
		encryptedHashedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfVotingOptions);
		voterChoiceReturnCodeGenerationPublicKeys = Stream.generate(() -> elGamalGenerator.genRandomPublicKey(1))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		exponentiatedEncryptedHashedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertextVector(numberOfControlComponents,
				numberOfVotingOptions);
		proofsOfCorrectExponentiation = Stream.generate(
						() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
	}

	@ParameterizedTest
	@MethodSource("provideNullParameters")
	@DisplayName("null parameters throws NullPointerException")
	void nullParametersThrows(final ElGamalMultiRecipientCiphertext encryptedHashedPartialChoiceReturnCodes,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterChoiceReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodes,
			final GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation) {
		assertThrows(NullPointerException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				encryptedHashedPartialChoiceReturnCodes,
				voterChoiceReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
				proofsOfCorrectExponentiation
		));
	}

	@ParameterizedTest
	@MethodSource("provideOtherGroupParameters")
	@DisplayName("other group parameters throws IllegalArgumentException")
	void otherGroupParametersThrows(final ElGamalMultiRecipientCiphertext encryptedHashedPartialChoiceReturnCodes,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterChoiceReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodes) {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				encryptedHashedPartialChoiceReturnCodes,
				voterChoiceReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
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
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				encryptedHashedPartialChoiceReturnCodes,
				voterChoiceReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
				differentOrderGroup));

		final String expected = "The group of the proofs of correct exponentiation must have the same order as the input's encryption group.";
		assertEquals(expected, exception.getMessage());
	}

	@ParameterizedTest
	@MethodSource("provideDifferentSizeParameters")
	@DisplayName("different size parameters throws IllegalArgumentException")
	void differentSizeParametersThrows(final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterChoiceReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodes,
			final GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation) {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				encryptedHashedPartialChoiceReturnCodes,
				voterChoiceReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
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
				numberOfControlComponents + 1, numberOfVotingOptions);
		final GroupVector<ExponentiationProof, ZqGroup> wrongSizeProofs = Stream.generate(
						() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.limit(numberOfControlComponents + 1)
				.collect(toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				encryptedHashedPartialChoiceReturnCodes,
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
		final ElGamalMultiRecipientCiphertext differentElementSizeCiphertext = elGamalGenerator.genRandomCiphertext(numberOfVotingOptions + 1);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				differentElementSizeCiphertext,
				voterChoiceReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
				proofsOfCorrectExponentiation));

		final String expected = "The encrypted, hashed partial Choice Return Codes must have the same size as the exponentiated, encrypted hashed partial Choice Return Codes.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("too big number of voting options throws IllegalArgumentException")
	void tooBigNumberOfVotingOptionsThrows() {
		final ElGamalMultiRecipientCiphertext tooBigCiphertext = elGamalGenerator.genRandomCiphertext(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> tooBigExponentiatedCiphertexts = elGamalGenerator.genRandomCiphertextVector(
				numberOfControlComponents, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				tooBigCiphertext,
				voterChoiceReturnCodeGenerationPublicKeys,
				tooBigExponentiatedCiphertexts,
				proofsOfCorrectExponentiation));

		final String expected = String.format(
				"The number of voting options must be smaller or equal to the maximum supported number of voting options. [n: %s, n_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("too big public key size throws IllegalArgumentException")
	void tooBigPublicKeySizeThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooBigPublicKeySize = Stream.generate(
						() -> elGamalGenerator.genRandomPublicKey(2))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new VerifyEncryptedPCCExponentiationProofsInput(
				encryptedHashedPartialChoiceReturnCodes,
				tooBigPublicKeySize,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
				proofsOfCorrectExponentiation));

		final String expected = "The Voter Choice Return Code Generation public keys must have 1 element.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParametersDoesNotThrow() {
		assertDoesNotThrow(() -> new VerifyEncryptedPCCExponentiationProofsInput(encryptedHashedPartialChoiceReturnCodes,
				voterChoiceReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedPartialChoiceReturnCodes, proofsOfCorrectExponentiation));
	}

	private static Stream<Arguments> provideNullParameters() {
		return Stream.of(
				Arguments.of(null, voterChoiceReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedPartialChoiceReturnCodes,
						proofsOfCorrectExponentiation),
				Arguments.of(encryptedHashedPartialChoiceReturnCodes, null, exponentiatedEncryptedHashedPartialChoiceReturnCodes,
						proofsOfCorrectExponentiation),
				Arguments.of(encryptedHashedPartialChoiceReturnCodes, voterChoiceReturnCodeGenerationPublicKeys, null, proofsOfCorrectExponentiation),
				Arguments.of(encryptedHashedPartialChoiceReturnCodes, voterChoiceReturnCodeGenerationPublicKeys,
						exponentiatedEncryptedHashedPartialChoiceReturnCodes, null)
		);
	}

	private static Stream<Arguments> provideOtherGroupParameters() {
		final ElGamalMultiRecipientCiphertext otherGroupCiphertext = otherGroupElGamalGenerator.genRandomCiphertext(numberOfVotingOptions);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherGroupCiphertexts = otherGroupElGamalGenerator.genRandomCiphertextVector(
				numberOfControlComponents, numberOfVotingOptions);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherGroupPublicKeys = Stream.generate(
						() -> otherGroupElGamalGenerator.genRandomPublicKey(1))
				.limit(numberOfControlComponents)
				.collect(toGroupVector());
		return Stream.of(
				Arguments.of(otherGroupCiphertext, voterChoiceReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedPartialChoiceReturnCodes),
				Arguments.of(encryptedHashedPartialChoiceReturnCodes, otherGroupPublicKeys, exponentiatedEncryptedHashedPartialChoiceReturnCodes),
				Arguments.of(encryptedHashedPartialChoiceReturnCodes, voterChoiceReturnCodeGenerationPublicKeys, otherGroupCiphertexts)
		);
	}

	private static Stream<Arguments> provideDifferentSizeParameters() {
		final int differentSize = numberOfControlComponents + 1;
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> differentSizeCiphertexts = elGamalGenerator.genRandomCiphertextVector(
				differentSize, numberOfVotingOptions);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> differentSizePublicKeys = Stream.generate(
						() -> elGamalGenerator.genRandomPublicKey(1))
				.limit(differentSize)
				.collect(toGroupVector());
		final GroupVector<ExponentiationProof, ZqGroup> differentSizeProofs = Stream.generate(
						() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.limit(differentSize)
				.collect(toGroupVector());
		return Stream.of(
				Arguments.of(differentSizePublicKeys, exponentiatedEncryptedHashedPartialChoiceReturnCodes, proofsOfCorrectExponentiation),
				Arguments.of(voterChoiceReturnCodeGenerationPublicKeys, differentSizeCiphertexts, proofsOfCorrectExponentiation),
				Arguments.of(voterChoiceReturnCodeGenerationPublicKeys, exponentiatedEncryptedHashedPartialChoiceReturnCodes, differentSizeProofs)
		);
	}
}
