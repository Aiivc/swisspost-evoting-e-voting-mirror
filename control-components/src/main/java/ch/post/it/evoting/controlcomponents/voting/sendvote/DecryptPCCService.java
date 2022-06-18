/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.voting.sendvote.PartialDecryptPCCService.PARTIAL_DECRYPT_PCC;
import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxEntity;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the DecryptPCC_j algorithm.
 */
@Service
public class DecryptPCCService {

	private final int nodeID;
	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final VerificationCardSetService verificationCardSetService;
	private final BallotBoxService ballotBoxService;

	public DecryptPCCService(
			@Value("${nodeID}")
			final Integer nodeID,
			final ZeroKnowledgeProof zeroKnowledgeProof,
			final VerificationCardSetService verificationCardSetService,
			final BallotBoxService ballotBoxService) {
		this.nodeID = nodeID;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.verificationCardSetService = verificationCardSetService;
		this.ballotBoxService = ballotBoxService;
	}

	/**
	 * Decrypts the partial choice return codes.
	 *
	 * @param context the {@link ReturnCodesNodeContext} containing necessary ids and group. Non-null.
	 * @param input   the {@link DecryptPCCInput} containing all needed inputs. Non-null.
	 * @return the decrypted partial choice return codes.
	 * @throws NullPointerException     if any of the parameters is null.
	 * @throws IllegalStateException    if the verification of the other control component's exponentiation proof failed.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the context's encryption group is different from the input's group.</li>
	 *                                      <li>the size of the input's encrypted partial choice return codes is different from psi.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public GroupVector<GqElement, GqGroup> decryptPCC(final ReturnCodesNodeContext context, final DecryptPCCInput input) {
		checkNotNull(context);
		checkNotNull(input);

		checkArgument(context.encryptionGroup().equals(input.getGroup()), "The context and input must have the same group.");
		final int psi = getPsi(context.verificationCardSetId());
		checkArgument(input.getEncryptedPartialChoiceReturnCodes().size() == psi,
				"There must be psi encrypted partial Choice Return Codes. [psi: %s]", psi);
		final int delta_hat = getDeltaHat(context.verificationCardSetId());
		checkArgument(input.encryptedVote.getPhi().size() == delta_hat, "There must be delta_hat encrypted vote elements. [delta_hat: %s]",
				delta_hat);

		// Context.
		final GqElement g = context.encryptionGroup().getGenerator();
		final int j = nodeID;
		final List<Integer> j_hat = getOtherCcrIndexes(j);
		final String ee = context.electionEventId();

		// Input variables.
		final String vc_id = input.getVerificationCardId();
		final GroupVector<GqElement, GqGroup> d_j = input.getExponentiatedGammaElements();
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> d_j_hat = input.getOtherCcrExponentiatedGammaElements();
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_decPCC_j_hat = input.getOtherCcrExponentiationProofs();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCR_j_hat = input.getOtherCcrChoiceReturnCodesEncryptionKeys();
		final ElGamalMultiRecipientCiphertext E1 = input.getEncryptedVote();
		final ElGamalMultiRecipientCiphertext E1_tilde = input.getExponentiatedEncryptedVote();
		final ElGamalMultiRecipientCiphertext E2 = input.getEncryptedPartialChoiceReturnCodes();
		final GqElement gamma_1 = E1.getGamma();
		final GqElement gamma_1_k_id = E1_tilde.getGamma();
		final GqElement Phi_1_0_k_id = E1_tilde.get(0);
		final GqElement gamma_2 = E2.getGamma();
		final GroupVector<GqElement, GqGroup> Phi_2 = E2.getPhi();

		// Operations.
		for (int index = 0; index < j_hat.size(); index++) {
			// The For-loop is equivalent to the system specification's k ∈ j_hat. However, since we have 0-indexing in Java, the above implementation
			// is more convenient to work with. The For-loop works in the following way: if the control component's nodeID is 3, we loop over the
			// elements 1, 2, and 4.
			final int k = j_hat.get(index);

			final List<String> i_aux = Streams.concat(
					Stream.of(PARTIAL_DECRYPT_PCC, ee, vc_id),
					E2.getPhi().stream().map(Phi_2_k -> integerToString(Phi_2_k.getValue())),
					Stream.of(integerToString(gamma_1_k_id.getValue()), integerToString(Phi_1_0_k_id.getValue()),
							integerToString(gamma_1.getValue())),
					E1.getPhi().stream().map(Phi_1_k -> integerToString(Phi_1_k.getValue())),
					Stream.of(integerToString(BigInteger.valueOf(k)))
			).toList();

			final ElGamalMultiRecipientPublicKey pk_CCR_k = pk_CCR_j_hat.get(index);
			final GroupVector<GqElement, GqGroup> d_k = d_j_hat.get(index);
			final GroupVector<ExponentiationProof, ZqGroup> pi_decPCC_k = pi_decPCC_j_hat.get(index);

			final GroupVector<GqElement, GqGroup> bases = GroupVector.of(g, gamma_2);
			if (IntStream.range(0, psi).parallel().anyMatch(i ->
					!zeroKnowledgeProof.verifyExponentiation(bases, GroupVector.of(pk_CCR_k.get(i), d_k.get(i)), pi_decPCC_k.get(i), i_aux))) {
				throw new IllegalStateException(
						String.format("The verification of the other control component's exponentiation proof failed [control component: %d]", k));
			}
		}

		final GroupVector<GqElement, GqGroup> d = IntStream.range(0, psi)
				.mapToObj(i -> d_j.get(i).multiply(d_j_hat.get(0).get(i)).multiply(d_j_hat.get(1).get(i)).multiply(d_j_hat.get(2).get(i)))
				.collect(GroupVector.toGroupVector());

		return IntStream.range(0, psi)
				.mapToObj(i -> Phi_2.get(i).multiply(d.get(i).invert()))
				.collect(GroupVector.toGroupVector());
	}

	/**
	 * Returns a list containing the indexes of the other control components.
	 *
	 * @param j the index of this control component.
	 * @return a list with indexes 1 to 4 not containing j.
	 */
	private List<Integer> getOtherCcrIndexes(final int j) {
		return IntStream.rangeClosed(1, 4)
				.boxed()
				.filter(i -> !i.equals(j))
				.toList();
	}

	private int getPsi(final String verificationCardSetId) {
		final VerificationCardSetEntity verificationCardSet = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		return verificationCardSet.getCombinedCorrectnessInformation().getTotalNumberOfSelections();
	}

	private int getDeltaHat(final String verificationCardSetId) {
		final VerificationCardSetEntity verificationCardSet = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		final BallotBoxEntity ballotBox = ballotBoxService.getBallotBox(verificationCardSet);
		return ballotBox.getNumberOfWriteInsPlusOne();
	}

	public static class DecryptPCCInput {
		private final String verificationCardId;
		private final GroupVector<GqElement, GqGroup> exponentiatedGammaElements;
		private final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherCcrExponentiatedGammaElements;
		private final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherCcrExponentiationProofs;
		private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherCcrChoiceReturnCodesEncryptionKeys;
		private final ElGamalMultiRecipientCiphertext encryptedVote;
		private final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
		private final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;

		private DecryptPCCInput(final String verificationCardId,
				final GroupVector<GqElement, GqGroup> exponentiatedGammaElements,
				final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherCcrExponentiatedGammaElements,
				final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherCcrExponentiationProofs,
				final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherCcrChoiceReturnCodesEncryptionKeys,
				final ElGamalMultiRecipientCiphertext encryptedVote, final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
				final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {
			this.verificationCardId = verificationCardId;
			this.exponentiatedGammaElements = exponentiatedGammaElements;
			this.otherCcrExponentiatedGammaElements = otherCcrExponentiatedGammaElements;
			this.otherCcrExponentiationProofs = otherCcrExponentiationProofs;
			this.otherCcrChoiceReturnCodesEncryptionKeys = otherCcrChoiceReturnCodesEncryptionKeys;
			this.encryptedVote = encryptedVote;
			this.exponentiatedEncryptedVote = exponentiatedEncryptedVote;
			this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodes;
		}

		public String getVerificationCardId() {
			return verificationCardId;
		}

		public GroupVector<GqElement, GqGroup> getExponentiatedGammaElements() {
			return exponentiatedGammaElements;
		}

		public GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> getOtherCcrExponentiatedGammaElements() {
			return otherCcrExponentiatedGammaElements;
		}

		public GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> getOtherCcrExponentiationProofs() {
			return otherCcrExponentiationProofs;
		}

		public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getOtherCcrChoiceReturnCodesEncryptionKeys() {
			return otherCcrChoiceReturnCodesEncryptionKeys;
		}

		public ElGamalMultiRecipientCiphertext getEncryptedVote() {
			return encryptedVote;
		}

		public ElGamalMultiRecipientCiphertext getExponentiatedEncryptedVote() {
			return exponentiatedEncryptedVote;
		}

		public ElGamalMultiRecipientCiphertext getEncryptedPartialChoiceReturnCodes() {
			return encryptedPartialChoiceReturnCodes;
		}

		public GqGroup getGroup() {
			return encryptedVote.getGroup();
		}

		public static class Builder {
			private String verificationCardId;
			private GroupVector<GqElement, GqGroup> exponentiatedGammaElements;
			private GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherCcrExponentiatedGammaElements;
			private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherCcrExponentiationProofs;
			private GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherCcrChoiceReturnCodesEncryptionKeys;
			private ElGamalMultiRecipientCiphertext encryptedVote;
			private ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
			private ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;

			public Builder addVerificationCardId(final String verificationCardId) {
				this.verificationCardId = verificationCardId;
				return this;
			}

			public Builder addExponentiatedGammaElements(final GroupVector<GqElement, GqGroup> exponentiatedGammaElements) {
				this.exponentiatedGammaElements = exponentiatedGammaElements;
				return this;
			}

			public Builder addOtherCcrExponentiatedGammaElements(
					final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherCcrExponentiatedGammaElements) {
				this.otherCcrExponentiatedGammaElements = otherCcrExponentiatedGammaElements;
				return this;
			}

			public Builder addOtherCcrExponentiationProofs(
					final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherCcrExponentiationProofs) {
				this.otherCcrExponentiationProofs = otherCcrExponentiationProofs;
				return this;
			}

			public Builder addOtherCcrChoiceReturnCodesEncryptionKeys(
					final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherCcrChoiceReturnCodesEncryptionKeys) {
				this.otherCcrChoiceReturnCodesEncryptionKeys = otherCcrChoiceReturnCodesEncryptionKeys;
				return this;
			}

			public Builder addEncryptedVote(final ElGamalMultiRecipientCiphertext encryptedVote) {
				this.encryptedVote = encryptedVote;
				return this;
			}

			public Builder addExponentiatedEncryptedVote(final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote) {
				this.exponentiatedEncryptedVote = exponentiatedEncryptedVote;
				return this;
			}

			public Builder addEncryptedPartialChoiceReturnCodes(final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {
				this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodes;
				return this;
			}

			public DecryptPCCInput build() {
				checkNotNull(this.verificationCardId);
				checkNotNull(this.exponentiatedGammaElements);
				checkNotNull(this.otherCcrExponentiatedGammaElements);
				checkNotNull(this.otherCcrExponentiationProofs);
				checkNotNull(this.otherCcrChoiceReturnCodesEncryptionKeys);
				checkNotNull(this.encryptedVote);
				checkNotNull(this.exponentiatedEncryptedVote);
				checkNotNull(this.encryptedPartialChoiceReturnCodes);

				// Check sizes
				final List<Integer> sizes = List.of(exponentiatedGammaElements.size(),
						otherCcrExponentiatedGammaElements.get(0).size(), otherCcrExponentiationProofs.get(0).size());
				checkArgument(allEqual(sizes.stream(), Function.identity()),
						"The exponentiated gamma elements, the other CCR's exponentiated gamma elements and the other CCR's exponentiation proofs must have the same size");

				checkArgument(otherCcrExponentiatedGammaElements.size() == 3,
						"There must be exactly 3 vectors of other CCR's exponentiated gamma elements");
				checkArgument(otherCcrExponentiatedGammaElements.allEqual(GroupVector::size),
						"All other CCR's exponentiated gamma elements must have the same size");

				checkArgument(otherCcrExponentiationProofs.size() == 3, "There must be exactly 3 vectors of other CCR's exponentiation proofs");
				checkArgument(otherCcrExponentiationProofs.allEqual(GroupVector::size),
						"All other CCR's exponentiation proof vectors must have the same size");

				final int phi = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
				checkArgument(otherCcrChoiceReturnCodesEncryptionKeys.size() == 3,
						"There must be exactly 3 vectors of other CCR's Choice Return Codes encryption keys");
				checkArgument(otherCcrChoiceReturnCodesEncryptionKeys.allEqual(ElGamalMultiRecipientPublicKey::size),
						"All other CCR's Choice Return Codes encryption keys must have the same size");
				checkArgument(otherCcrChoiceReturnCodesEncryptionKeys.get(0).size() == phi,
						String.format("The other CCR's Choice Return Codes encryption keys must be of size phi. [phi: %s]", phi));

				checkArgument(encryptedVote.size() == 1, "The encrypted vote must have exactly one phi element");
				checkArgument(exponentiatedEncryptedVote.size() == 1, "The exponentiated encrypted votes must have exactly one phi element.");

				// Cross-group checks
				final List<GqGroup> gqGroups = Arrays.asList(
						exponentiatedGammaElements.getGroup(), otherCcrExponentiatedGammaElements.getGroup(),
						otherCcrChoiceReturnCodesEncryptionKeys.getGroup(), encryptedVote.getGroup(), exponentiatedEncryptedVote.getGroup(),
						encryptedPartialChoiceReturnCodes.getGroup());
				checkArgument(allEqual(gqGroups.stream(), Function.identity()), "All input Gq groups must be the same.");
				checkArgument(otherCcrExponentiationProofs.getGroup().hasSameOrderAs(encryptedVote.getGroup()),
						"The other CCR's exponentiation proofs' group must have the same order as the encrypted vote's group.");

				return new DecryptPCCInput(this.verificationCardId, this.exponentiatedGammaElements,
						this.otherCcrExponentiatedGammaElements, this.otherCcrExponentiationProofs, this.otherCcrChoiceReturnCodesEncryptionKeys,
						this.encryptedVote, this.exponentiatedEncryptedVote, this.encryptedPartialChoiceReturnCodes);
			}
		}
	}
}
