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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.domain.generators.SetupComponentVerificationDataPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationData;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;

@DisplayName("VerifyCCRExponentiationProofsInput")
class VerifyCCRExponentiationProofsInputTest extends TestGroupSetup {

	@Nested
	@DisplayName("builder with")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class Builder {

		private int numberOfEligibleVoters;
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes;
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys;
		private GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterChoiceReturnCodeGenerationPublicKeysVectors;
		private GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterVoteCastReturnCodeGenerationPublicKeysVectors;
		private GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix;
		private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectPartialChoiceReturnCodesExponentiation;
		private GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeysMatrix;
		private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectConfirmationKeysExponentiation;

		@BeforeAll
		void setUpAll() {
			final SetupComponentVerificationDataPayloadGenerator setupGenerator = new SetupComponentVerificationDataPayloadGenerator(gqGroup);
			final SetupComponentVerificationDataPayload setupPayload = setupGenerator.generate();
			final ImmutableList<SetupComponentVerificationData> setupData = setupPayload.getSetupComponentVerificationData();
			numberOfEligibleVoters = setupData.size();
			final int numberOfVotingOptions = setupData.getFirst().encryptedHashedSquaredPartialChoiceReturnCodes().size();

			final ControlComponentCodeSharesPayloadGenerator ccGenerator = new ControlComponentCodeSharesPayloadGenerator(gqGroup);
			final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads = ccGenerator.generate(
					setupPayload.getElectionEventId(), setupPayload.getVerificationCardSetId(),
					setupPayload.getChunkId(), numberOfEligibleVoters, numberOfVotingOptions);

			encryptedHashedPartialChoiceReturnCodes = setupData.stream()
					.map(SetupComponentVerificationData::encryptedHashedSquaredPartialChoiceReturnCodes).collect(toGroupVector());
			encryptedHashedConfirmationKeys = setupData.stream()
					.map(SetupComponentVerificationData::encryptedHashedSquaredConfirmationKey).collect(toGroupVector());
			voterChoiceReturnCodeGenerationPublicKeysVectors = ccPayloads.stream()
					.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
					.map(share -> share.stream().map(ControlComponentCodeShare::voterChoiceReturnCodeGenerationPublicKey).collect(toGroupVector()))
					.collect(toGroupVector());
			voterVoteCastReturnCodeGenerationPublicKeysVectors = ccPayloads.stream()
					.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
					.map(share -> share.stream().map(ControlComponentCodeShare::voterVoteCastReturnCodeGenerationPublicKey).collect(toGroupVector()))
					.collect(toGroupVector());
			exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix = ccPayloads.stream()
					.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
					.map(share -> share.stream().map(ControlComponentCodeShare::exponentiatedEncryptedPartialChoiceReturnCodes)
							.collect(toGroupVector())).collect(toGroupVector());
			proofsOfCorrectPartialChoiceReturnCodesExponentiation = ccPayloads.stream()
					.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
					.map(share -> share.stream().map(ControlComponentCodeShare::encryptedPartialChoiceReturnCodeExponentiationProof)
							.collect(toGroupVector())).collect(toGroupVector());
			exponentiatedEncryptedHashedConfirmationKeysMatrix = ccPayloads.stream()
					.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
					.map(share -> share.stream().map(ControlComponentCodeShare::exponentiatedEncryptedConfirmationKey).collect(toGroupVector()))
					.collect(toGroupVector());
			proofsOfCorrectConfirmationKeysExponentiation = ccPayloads.stream()
					.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
					.map(share -> share.stream().map(ControlComponentCodeShare::encryptedConfirmationKeyExponentiationProof).collect(toGroupVector()))
					.collect(toGroupVector());
		}

		@ParameterizedTest
		@MethodSource("provideNullArguments")
		@DisplayName("null arguments throws NullPointerException")
		void nullParams(
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pCC,
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_ck,
				final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> K,
				final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> Kc,
				final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> C_expPCC,
				final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_expPCC,
				final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> C_expCK,
				final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_expCK) {

			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(c_pCC)
					.setEncryptedHashedConfirmationKeys(c_ck)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(K)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(Kc)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(C_expPCC)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(pi_expPCC)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(C_expCK)
					.setProofsOfCorrectConfirmationKeysExponentiation(pi_expCK);

			assertThrows(NullPointerException.class, builder::build);
		}

		Stream<Arguments> provideNullArguments() {
			return Stream.of(
					Arguments.of(null, encryptedHashedConfirmationKeys, voterChoiceReturnCodeGenerationPublicKeysVectors,
							voterVoteCastReturnCodeGenerationPublicKeysVectors, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
							proofsOfCorrectPartialChoiceReturnCodesExponentiation, exponentiatedEncryptedHashedConfirmationKeysMatrix,
							proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, null, voterChoiceReturnCodeGenerationPublicKeysVectors,
							voterVoteCastReturnCodeGenerationPublicKeysVectors, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
							proofsOfCorrectPartialChoiceReturnCodesExponentiation, exponentiatedEncryptedHashedConfirmationKeysMatrix,
							proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, encryptedHashedConfirmationKeys, null,
							voterVoteCastReturnCodeGenerationPublicKeysVectors, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
							proofsOfCorrectPartialChoiceReturnCodesExponentiation, exponentiatedEncryptedHashedConfirmationKeysMatrix,
							proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, encryptedHashedConfirmationKeys,
							voterChoiceReturnCodeGenerationPublicKeysVectors, null, exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix,
							proofsOfCorrectPartialChoiceReturnCodesExponentiation, exponentiatedEncryptedHashedConfirmationKeysMatrix,
							proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, encryptedHashedConfirmationKeys,
							voterChoiceReturnCodeGenerationPublicKeysVectors, voterVoteCastReturnCodeGenerationPublicKeysVectors, null,
							proofsOfCorrectPartialChoiceReturnCodesExponentiation, exponentiatedEncryptedHashedConfirmationKeysMatrix,
							proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, encryptedHashedConfirmationKeys,
							voterChoiceReturnCodeGenerationPublicKeysVectors, voterVoteCastReturnCodeGenerationPublicKeysVectors,
							exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix, null, exponentiatedEncryptedHashedConfirmationKeysMatrix,
							proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, encryptedHashedConfirmationKeys,
							voterChoiceReturnCodeGenerationPublicKeysVectors, voterVoteCastReturnCodeGenerationPublicKeysVectors,
							exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix, proofsOfCorrectPartialChoiceReturnCodesExponentiation,
							null, proofsOfCorrectConfirmationKeysExponentiation),
					Arguments.of(encryptedHashedPartialChoiceReturnCodes, encryptedHashedConfirmationKeys,
							voterChoiceReturnCodeGenerationPublicKeysVectors, voterVoteCastReturnCodeGenerationPublicKeysVectors,
							exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix, proofsOfCorrectPartialChoiceReturnCodesExponentiation,
							exponentiatedEncryptedHashedConfirmationKeysMatrix, null)
			);
		}

		@Test
		@DisplayName("different encryption group throws IllegalArgumentException")
		void differentEncryptionGroupThrows() {
			final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> otherGroupMatrix = otherGroupElGamalGenerator
					.genRandomCiphertextMatrix(2, 2, 3).columnStream().collect(toGroupVector());

			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(encryptedHashedPartialChoiceReturnCodes)
					.setEncryptedHashedConfirmationKeys(encryptedHashedConfirmationKeys)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(otherGroupMatrix)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(proofsOfCorrectPartialChoiceReturnCodesExponentiation)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(exponentiatedEncryptedHashedConfirmationKeysMatrix)
					.setProofsOfCorrectConfirmationKeysExponentiation(proofsOfCorrectConfirmationKeysExponentiation);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("All input elements must have the same encryption group.", exception.getMessage());
		}

		@Test
		@DisplayName("different ZqGroup throws IllegalArgumentException")
		void differentZqGroupThrows() {
			final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherZqGroupProofs = GroupVector.of(GroupVector.of(
					new ExponentiationProof(otherZqGroupGenerator.genRandomZqElementMember(), otherZqGroupGenerator.genRandomZqElementMember())));

			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(encryptedHashedPartialChoiceReturnCodes)
					.setEncryptedHashedConfirmationKeys(encryptedHashedConfirmationKeys)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(otherZqGroupProofs)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(exponentiatedEncryptedHashedConfirmationKeysMatrix)
					.setProofsOfCorrectConfirmationKeysExponentiation(proofsOfCorrectConfirmationKeysExponentiation);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("All input elements must have the same ZqGroup.", exception.getMessage());
		}

		@Test
		@DisplayName("ZqGroup not same order as encryption group throws IllegalArgumentException")
		void zqGroupNotSameOrderAsEncryptionGroupThrows() {
			final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherZqGroupProofs = GroupVector.of(GroupVector.of(
					new ExponentiationProof(otherZqGroupGenerator.genRandomZqElementMember(), otherZqGroupGenerator.genRandomZqElementMember())));

			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(encryptedHashedPartialChoiceReturnCodes)
					.setEncryptedHashedConfirmationKeys(encryptedHashedConfirmationKeys)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(otherZqGroupProofs)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(exponentiatedEncryptedHashedConfirmationKeysMatrix)
					.setProofsOfCorrectConfirmationKeysExponentiation(otherZqGroupProofs);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The input's ZqGroup must have the same order as the input's encryption group.", exception.getMessage());
		}

		@Test
		@DisplayName("different element sizes throws IllegalArgumentException")
		void differentElementSizesThrows() {
			final int otherSize = numberOfEligibleVoters + 1;
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherSizeCiphertexts = elGamalGenerator.genRandomCiphertextVector(otherSize,
					3);

			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(otherSizeCiphertexts)
					.setEncryptedHashedConfirmationKeys(encryptedHashedConfirmationKeys)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(proofsOfCorrectPartialChoiceReturnCodesExponentiation)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(exponentiatedEncryptedHashedConfirmationKeysMatrix)
					.setProofsOfCorrectConfirmationKeysExponentiation(proofsOfCorrectConfirmationKeysExponentiation);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("All input elements must have the same size.", exception.getMessage());
		}

		@Test
		@DisplayName("different CC vector count throws IllegalArgumentException")
		void differentCCVectorCountThrows() {
			final int otherCCSize = ControlComponentNode.numberOfIds() + 1;
			final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> otherSizeMatrix = elGamalGenerator
					.genRandomCiphertextMatrix(numberOfEligibleVoters, otherCCSize, 3).columnStream().collect(toGroupVector());

			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(encryptedHashedPartialChoiceReturnCodes)
					.setEncryptedHashedConfirmationKeys(encryptedHashedConfirmationKeys)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(otherSizeMatrix)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(proofsOfCorrectPartialChoiceReturnCodesExponentiation)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(exponentiatedEncryptedHashedConfirmationKeysMatrix)
					.setProofsOfCorrectConfirmationKeysExponentiation(proofsOfCorrectConfirmationKeysExponentiation);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The size of the control component's vectors must all be equal.", exception.getMessage());
		}

		@Test
		@DisplayName("valid arguments does not throw")
		void validParams() {
			final VerifyCCRExponentiationProofsInput.Builder builder = new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(encryptedHashedPartialChoiceReturnCodes)
					.setEncryptedHashedConfirmationKeys(encryptedHashedConfirmationKeys)
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(voterChoiceReturnCodeGenerationPublicKeysVectors)
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(voterVoteCastReturnCodeGenerationPublicKeysVectors)
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(exponentiatedEncryptedHashedPartialChoiceReturnCodesMatrix)
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(proofsOfCorrectPartialChoiceReturnCodesExponentiation)
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(exponentiatedEncryptedHashedConfirmationKeysMatrix)
					.setProofsOfCorrectConfirmationKeysExponentiation(proofsOfCorrectConfirmationKeysExponentiation);

			assertDoesNotThrow(builder::build);
		}
	}
}
