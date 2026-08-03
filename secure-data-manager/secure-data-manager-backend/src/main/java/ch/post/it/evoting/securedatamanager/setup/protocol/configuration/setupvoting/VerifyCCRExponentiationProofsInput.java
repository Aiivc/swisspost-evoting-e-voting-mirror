/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Regroups the inputs needed by the VerifyCCRExponentiationProofs algorithm.
 *
 * <ul>
 *    <li>c<sub>pCC</sub>, the vector of encrypted, hashed partial Choice Return Codes. Non-null.</li>
 *    <li>c<sub>ck</sub>, the vector of encrypted, hashed Confirmation Keys. Non-null.</li>
 *    <li>(K<sub>1</sub>, K<sub>2</sub>, K<sub>3</sub>, K<sub>4</sub>), the control component's vectors of Voter Choice Return Code Generation public keys. Non-null.</li>
 *    <li>(Kc<sub>1</sub>, Kc<sub>2</sub>, Kc<sub>3</sub>, Kc<sub>4</sub>), the control component's vectors of Voter Vote Cast Return Code Generation public keys. Non-null.</li>
 *    <li>C<sub>expPCC</sub>, the vectors of exponentiated, encrypted, hashed partial Choice Return Codes. Non-null.</li>
 *    <li>(&pi;<sub>expPCC,1</sub>, &pi;<sub>expPCC,2</sub>, &pi;<sub>expPCC,3</sub>, &pi;<sub>expPCC,4</sub>), the control component's proofs of correct exponentiation of the partial Choice Return Codes. Non-null.</li>
 *    <li>C<sub>expCK</sub>, the vectors of exponentiated, encrypted, hashed Confirmation Keys. Non-null.</li>
 *    <li>(&pi;<sub>expCK,1</sub>, &pi;<sub>expCK,2</sub>, &pi;<sub>expCK,3</sub>, &pi;<sub>expCK,4</sub>), the control component's proofs of correct exponentiation of the Confirmation Keys. Non-null.</li>
 * </ul>
 **/
public class VerifyCCRExponentiationProofsInput {

	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys;
	private final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterChoiceReturnCodeGenerationPublicKeysVectors;
	private final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterVoteCastReturnCodeGenerationPublicKeysVectors;
	private final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors;
	private final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectPartialChoiceReturnCodesExponentiation;
	private final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeysVectors;
	private final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectConfirmationKeysExponentiation;

	@SuppressWarnings("java:S107")
	private VerifyCCRExponentiationProofsInput(
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys,
			final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterChoiceReturnCodeGenerationPublicKeysVectors,
			final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterVoteCastReturnCodeGenerationPublicKeysVectors,
			final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors,
			final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectPartialChoiceReturnCodesExponentiation,
			final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeysVectors,
			final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectConfirmationKeysExponentiation) {
		this.encryptedHashedPartialChoiceReturnCodes = encryptedHashedPartialChoiceReturnCodes;
		this.encryptedHashedConfirmationKeys = encryptedHashedConfirmationKeys;
		this.voterChoiceReturnCodeGenerationPublicKeysVectors = voterChoiceReturnCodeGenerationPublicKeysVectors;
		this.voterVoteCastReturnCodeGenerationPublicKeysVectors = voterVoteCastReturnCodeGenerationPublicKeysVectors;
		this.exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors = exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors;
		this.proofsOfCorrectPartialChoiceReturnCodesExponentiation = proofsOfCorrectPartialChoiceReturnCodesExponentiation;
		this.exponentiatedEncryptedHashedConfirmationKeysVectors = exponentiatedEncryptedHashedConfirmationKeysVectors;
		this.proofsOfCorrectConfirmationKeysExponentiation = proofsOfCorrectConfirmationKeysExponentiation;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedHashedPartialChoiceReturnCodes() {
		return encryptedHashedPartialChoiceReturnCodes;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedHashedConfirmationKeys() {
		return encryptedHashedConfirmationKeys;
	}

	public GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> getVoterChoiceReturnCodeGenerationPublicKeysVectors() {
		return voterChoiceReturnCodeGenerationPublicKeysVectors;
	}

	public GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> getVoterVoteCastReturnCodeGenerationPublicKeysVectors() {
		return voterVoteCastReturnCodeGenerationPublicKeysVectors;
	}

	public GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> getExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors() {
		return exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors;
	}

	public GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> getProofsOfCorrectPartialChoiceReturnCodesExponentiation() {
		return proofsOfCorrectPartialChoiceReturnCodesExponentiation;
	}

	public GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> getExponentiatedEncryptedHashedConfirmationKeysVectors() {
		return exponentiatedEncryptedHashedConfirmationKeysVectors;
	}

	public GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> getProofsOfCorrectConfirmationKeysExponentiation() {
		return proofsOfCorrectConfirmationKeysExponentiation;
	}

	public static class Builder {
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes;
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys;
		private GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterChoiceReturnCodeGenerationPublicKeysVectors;
		private GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterVoteCastReturnCodeGenerationPublicKeysVectors;
		private GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodes;
		private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectPartialChoiceReturnCodesExponentiation;
		private GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeys;
		private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectConfirmationKeysExponentiation;

		public Builder setEncryptedHashedPartialChoiceReturnCodes(
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedPartialChoiceReturnCodes) {
			this.encryptedHashedPartialChoiceReturnCodes = encryptedHashedPartialChoiceReturnCodes;
			return this;
		}

		public Builder setEncryptedHashedConfirmationKeys(
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedHashedConfirmationKeys) {
			this.encryptedHashedConfirmationKeys = encryptedHashedConfirmationKeys;
			return this;
		}

		public Builder setVoterChoiceReturnCodeGenerationPublicKeysVectors(
				final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterChoiceReturnCodeGenerationPublicKeysVectors) {
			this.voterChoiceReturnCodeGenerationPublicKeysVectors = voterChoiceReturnCodeGenerationPublicKeysVectors;
			return this;
		}

		public Builder setVoterVoteCastReturnCodeGenerationPublicKeysVectors(
				final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> voterVoteCastReturnCodeGenerationPublicKeysVectors) {
			this.voterVoteCastReturnCodeGenerationPublicKeysVectors = voterVoteCastReturnCodeGenerationPublicKeysVectors;
			return this;
		}

		public Builder setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(
				final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodes) {
			this.exponentiatedEncryptedHashedPartialChoiceReturnCodes = exponentiatedEncryptedHashedPartialChoiceReturnCodes;
			return this;
		}

		public Builder setProofsOfCorrectPartialChoiceReturnCodesExponentiation(
				final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectPartialChoiceReturnCodesExponentiation) {
			this.proofsOfCorrectPartialChoiceReturnCodesExponentiation = proofsOfCorrectPartialChoiceReturnCodesExponentiation;
			return this;
		}

		public Builder setExponentiatedEncryptedHashedConfirmationKeysVectors(
				final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeys) {
			this.exponentiatedEncryptedHashedConfirmationKeys = exponentiatedEncryptedHashedConfirmationKeys;
			return this;
		}

		public Builder setProofsOfCorrectConfirmationKeysExponentiation(
				final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> proofsOfCorrectConfirmationKeysExponentiation) {
			this.proofsOfCorrectConfirmationKeysExponentiation = proofsOfCorrectConfirmationKeysExponentiation;
			return this;
		}

		/**
		 * Creates the VerifyCCRExponentiationProofs input. All fields must have been set and be non-null.
		 *
		 * @throws NullPointerException     if any of the fields is null.
		 * @throws IllegalArgumentException if
		 *                                  <ul>
		 *                                    <li>Not all inputs have the same encryption group.</li>
		 *                                    <li>Not all inputs have the same {@link ZqGroup}.</li>
		 *                                    <li>The input's {@link ZqGroup} does not have the same order as the input's encryption group.</li>
		 *                                    <li>All input elements do not have the same size.</li>
		 *                                    <li>N_E = 0.</li>
		 *                                    <li>The number of K, Kc, &pi;<sub>expPCC</sub>, and &pi;<sub>expCK</sub> is not equal to the number of node ids.</li>
		 *                                    <li>The number of vectors in C_expPCC and C_expCK is different from the number of node ids.</li>
		 *                                    <li>The ciphertexts of c_pCC and C_expPCC do not have the same number of elements.</li>
		 *                                    <li>n is not in (0, n_sup].</li>
		 *                                    <li>The ciphertexts of c_ck and C_expCK do not have the same number of elements.</li>
		 *                                    <li>The ciphertexts of c_ck and C_expCK have more elements than expected.</li>
		 *                                  </ul>
		 */
		public VerifyCCRExponentiationProofsInput build() {
			checkNotNull(encryptedHashedPartialChoiceReturnCodes);
			checkNotNull(encryptedHashedConfirmationKeys);
			checkNotNull(voterChoiceReturnCodeGenerationPublicKeysVectors);
			checkNotNull(voterVoteCastReturnCodeGenerationPublicKeysVectors);
			checkNotNull(exponentiatedEncryptedHashedPartialChoiceReturnCodes);
			checkNotNull(proofsOfCorrectPartialChoiceReturnCodesExponentiation);
			checkNotNull(exponentiatedEncryptedHashedConfirmationKeys);
			checkNotNull(proofsOfCorrectConfirmationKeysExponentiation);

			// Cross-group checks.
			checkArgument(Stream.of(encryptedHashedPartialChoiceReturnCodes.getGroup(), encryptedHashedConfirmationKeys.getGroup(),
									voterChoiceReturnCodeGenerationPublicKeysVectors.getGroup(), voterVoteCastReturnCodeGenerationPublicKeysVectors.getGroup(),
									exponentiatedEncryptedHashedPartialChoiceReturnCodes.getGroup(),
									exponentiatedEncryptedHashedConfirmationKeys.getGroup())
							.distinct()
							.count() == 1,
					"All input elements must have the same encryption group.");
			checkArgument(Stream.of(proofsOfCorrectPartialChoiceReturnCodesExponentiation.getGroup(),
							proofsOfCorrectConfirmationKeysExponentiation.getGroup()).distinct().count() == 1,
					"All input elements must have the same ZqGroup.");
			checkArgument(proofsOfCorrectPartialChoiceReturnCodesExponentiation.getGroup().hasSameOrderAs(encryptedHashedPartialChoiceReturnCodes.getGroup()),
					"The input's ZqGroup must have the same order as the input's encryption group.");

			// Size checks.
			checkArgument(Stream.of(encryptedHashedPartialChoiceReturnCodes.size(),
									encryptedHashedConfirmationKeys.size(),
									voterChoiceReturnCodeGenerationPublicKeysVectors.getElementSize(),
									voterVoteCastReturnCodeGenerationPublicKeysVectors.getElementSize(),
									exponentiatedEncryptedHashedPartialChoiceReturnCodes.getElementSize(),
									proofsOfCorrectPartialChoiceReturnCodesExponentiation.getElementSize(),
									exponentiatedEncryptedHashedConfirmationKeys.getElementSize(),
									proofsOfCorrectConfirmationKeysExponentiation.getElementSize())
							.distinct()
							.count() == 1,
					"All input elements must have the same size.");
			checkArgument(!encryptedHashedPartialChoiceReturnCodes.isEmpty(), "All input elements must be non-empty.");
			checkArgument(Stream.of(voterChoiceReturnCodeGenerationPublicKeysVectors.size(),
									voterVoteCastReturnCodeGenerationPublicKeysVectors.size(),
									exponentiatedEncryptedHashedPartialChoiceReturnCodes.size(),
									proofsOfCorrectPartialChoiceReturnCodesExponentiation.size(),
									exponentiatedEncryptedHashedConfirmationKeys.size(),
									proofsOfCorrectConfirmationKeysExponentiation.size())
							.distinct()
							.count() == 1,
					"The size of the control component's vectors must all be equal.");
			checkArgument(voterChoiceReturnCodeGenerationPublicKeysVectors.size() == ControlComponentNode.numberOfIds(),
					"There must be exactly %s control component's vectors.", ControlComponentNode.numberOfIds());

			checkArgument(encryptedHashedPartialChoiceReturnCodes.getElementSize() ==
							exponentiatedEncryptedHashedPartialChoiceReturnCodes.getFirst().getElementSize(),
					"The size of each encrypted, hashed partial Choice Return Codes must be equal to the size of each exponentiated, encrypted, hashed partial Choice Return Codes.");
			checkArgument(encryptedHashedPartialChoiceReturnCodes.getElementSize() <= MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS,
					"The size of each encrypted, hashed partial Choice Return Codes must be smaller or equal to the maximum supported number of voting options. [n: %s, n_sup: %s]",
					encryptedHashedPartialChoiceReturnCodes.getElementSize(), MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
			checkArgument(encryptedHashedPartialChoiceReturnCodes.getElementSize() > 0,
					"Each encrypted, hashed partial Choice Return Codes must have at least one element.");

			checkArgument(exponentiatedEncryptedHashedConfirmationKeys.getFirst().getElementSize() ==
							encryptedHashedConfirmationKeys.getElementSize(),
					"The size of each exponentiated, encrypted, hashed Confirmation Keys must be equal to the size of each encrypted, hashed Confirmation Keys.");
			checkArgument(encryptedHashedConfirmationKeys.getElementSize() == 1,
					"Each ciphertext of the encrypted, hashed Confirmation Keys must have 1 gamma element and 1 phi element.");

			return new VerifyCCRExponentiationProofsInput(encryptedHashedPartialChoiceReturnCodes,
					encryptedHashedConfirmationKeys, voterChoiceReturnCodeGenerationPublicKeysVectors,
					voterVoteCastReturnCodeGenerationPublicKeysVectors, exponentiatedEncryptedHashedPartialChoiceReturnCodes,
					proofsOfCorrectPartialChoiceReturnCodesExponentiation, exponentiatedEncryptedHashedConfirmationKeys,
					proofsOfCorrectConfirmationKeysExponentiation);
		}
	}
}
