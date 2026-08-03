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

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.domain.generators.SetupComponentVerificationDataPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;

@DisplayName("CombineEncLongCodeSharesInput with")
class CombineEncLongCodeSharesInputTest extends TestGroupSetup {

	private static int numberOfEligibleVoters;
	private static ElGamalMultiRecipientPrivateKey setupSecretKey;
	private static GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix;
	private static GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeysMatrix;

	@BeforeAll
	static void setUpAll() {
		final SetupComponentVerificationDataPayloadGenerator setupComponentVerificationDataPayloadGenerator = new SetupComponentVerificationDataPayloadGenerator(
				gqGroup);
		final SetupComponentVerificationDataPayload setupComponentVerificationDataPayload = setupComponentVerificationDataPayloadGenerator.generate();
		final var setupComponentVerificationData = setupComponentVerificationDataPayload.getSetupComponentVerificationData();
		numberOfEligibleVoters = setupComponentVerificationData.size();
		final int numberOfVotingOptions = setupComponentVerificationData.getFirst().encryptedHashedSquaredPartialChoiceReturnCodes().size();

		final ControlComponentCodeSharesPayloadGenerator controlComponentCodeSharesPayloadGenerator = new ControlComponentCodeSharesPayloadGenerator(
				gqGroup);
		final var controlComponentCodeSharesPayloads = controlComponentCodeSharesPayloadGenerator.generate(
				setupComponentVerificationDataPayload.getElectionEventId(), setupComponentVerificationDataPayload.getVerificationCardSetId(),
				setupComponentVerificationDataPayload.getChunkId(), numberOfEligibleVoters, numberOfVotingOptions);

		setupSecretKey = elGamalGenerator.genRandomPrivateKey(10);

		exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix = controlComponentCodeSharesPayloads.stream()
				.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
				.map(share -> share.stream().map(ControlComponentCodeShare::exponentiatedEncryptedPartialChoiceReturnCodes)
						.collect(toGroupVector())).collect(toGroupVector());
		exponentiatedEncryptedHashedConfirmationKeysMatrix = controlComponentCodeSharesPayloads.stream()
				.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
				.map(share -> share.stream().map(ControlComponentCodeShare::exponentiatedEncryptedConfirmationKey).collect(toGroupVector()))
				.collect(toGroupVector());
	}

	@Test
	@DisplayName("null setupSecretKey throws NullPointerException")
	void nullSetupSecretKeyThrows() {
		assertThrows(NullPointerException.class, () -> new CombineEncLongCodeSharesInput(null,
				exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix, exponentiatedEncryptedHashedConfirmationKeysMatrix));
	}

	@Test
	@DisplayName("null exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors throws NullPointerException")
	void nullCExpPCCThrows() {
		assertThrows(NullPointerException.class, () -> new CombineEncLongCodeSharesInput(setupSecretKey,
				null, exponentiatedEncryptedHashedConfirmationKeysMatrix));
	}

	@Test
	@DisplayName("null exponentiatedEncryptedHashedConfirmationKeysVectors throws NullPointerException")
	void nullCExpCKThrows() {
		assertThrows(NullPointerException.class, () -> new CombineEncLongCodeSharesInput(setupSecretKey,
				exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix, null));
	}

	@Test
	@DisplayName("different encryption group throws IllegalArgumentException")
	void differentEncryptionGroupThrows() {
		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> otherGroupMatrix = otherGroupElGamalGenerator
				.genRandomCiphertextMatrix(numberOfEligibleVoters, ControlComponentNode.numberOfIds(), 1).columnStream().collect(toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CombineEncLongCodeSharesInput(setupSecretKey, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
						otherGroupMatrix));

		assertEquals("All input elements must have the same encryption group.", exception.getMessage());
	}

	@Test
	@DisplayName("ZqGroup not same order as encryption group throws IllegalArgumentException")
	void zqGroupNotSameOrderAsEncryptionGroupThrows() {
		final ElGamalMultiRecipientPrivateKey otherZqGroupPrivateKey = new ElGamalMultiRecipientPrivateKey(
				otherZqGroupGenerator.genRandomZqElementVector(10));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CombineEncLongCodeSharesInput(otherZqGroupPrivateKey, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
						exponentiatedEncryptedHashedConfirmationKeysMatrix));

		assertEquals("The input's ZqGroup must have the same order as the input's encryption group.", exception.getMessage());
	}

	@Test
	@DisplayName("too big setup secret key throws IllegalArgumentException")
	void tooBigSetupSecretKeyThrows() {
		final ElGamalMultiRecipientPrivateKey tooBigSetupSecretKey = new ElGamalMultiRecipientPrivateKey(
				Stream.generate(() -> zqGroupGenerator.genRandomZqElementMember()).limit(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1)
						.collect(toGroupVector()));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CombineEncLongCodeSharesInput(tooBigSetupSecretKey, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
						exponentiatedEncryptedHashedConfirmationKeysMatrix));

		assertEquals("The size of the setup secret key must be smaller or equal to the maximum supported number of voting options.",
				exception.getMessage());
	}

	@Test
	@DisplayName("different element sizes throws IllegalArgumentException")
	void differentElementSizesThrows() {
		final int otherElementSize = numberOfEligibleVoters + 1;
		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> otherSizeMatrix = elGamalGenerator
				.genRandomCiphertextMatrix(otherElementSize, ControlComponentNode.numberOfIds(), 1).columnStream().collect(toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CombineEncLongCodeSharesInput(setupSecretKey, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
						otherSizeMatrix));

		assertEquals("All input elements must have the same size.", exception.getMessage());
	}

	@Test
	@DisplayName("different number of CC vectors throws IllegalArgumentException")
	void differentNumberOfCCVectorsThrows() {
		final int otherSize = ControlComponentNode.numberOfIds() + 1;
		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> otherSizeMatrix = elGamalGenerator
				.genRandomCiphertextMatrix(numberOfEligibleVoters, otherSize, 1).columnStream().collect(toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new CombineEncLongCodeSharesInput(setupSecretKey, otherSizeMatrix, exponentiatedEncryptedHashedConfirmationKeysMatrix));

		assertEquals("The size of the control component's vectors must all be equal.", exception.getMessage());
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void validArgumentDoesNotThrow() {
		assertDoesNotThrow(() -> new CombineEncLongCodeSharesInput(setupSecretKey, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
				exponentiatedEncryptedHashedConfirmationKeysMatrix));
	}
}
