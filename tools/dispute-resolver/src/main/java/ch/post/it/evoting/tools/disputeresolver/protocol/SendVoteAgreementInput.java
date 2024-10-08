/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Function;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Regroups the input values needed for the SendVoteAgreement algorithm.
 *
 * <ul>
 *     <li>(d<sub>1</sub>, d<sub>2</sub>, d<sub>3</sub>, d<sub>4</sub>), the CCR's exponentiated gamma elements. Not null.</li>
 *     <li>(&pi;<sub>decPCC, 1</sub>, &pi;<sub>decPCC, 2</sub>, &pi;<sub>decPCC, 3</sub>, &pi;<sub>decPCC, 4</sub>), the CCR's exponentiation proofs. Not null.</li>
 *     <li>E1, the encrypted vote. Not null.</li>
 *     <li>E&#771;1, the exponentiated encrypted vote. Not null.</li>
 *     <li>E2, the encrypted partial Choice Return Codes. Not null.</li>
 * </ul>
 */
public class SendVoteAgreementInput {

	private final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements;
	private final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs;
	private final ElGamalMultiRecipientCiphertext encryptedVote;
	private final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
	private final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;

	private SendVoteAgreementInput(final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements,
			final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs,
			final ElGamalMultiRecipientCiphertext encryptedVote,
			final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
			final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {
		this.ccrExponentiatedGammaElements = ccrExponentiatedGammaElements;
		this.ccrExponentiationProofs = ccrExponentiationProofs;
		this.encryptedVote = encryptedVote;
		this.exponentiatedEncryptedVote = exponentiatedEncryptedVote;
		this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodes;
	}

	GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> getCcrExponentiatedGammaElements() {
		return ccrExponentiatedGammaElements;
	}

	GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> getCcrExponentiationProofs() {
		return ccrExponentiationProofs;
	}

	ElGamalMultiRecipientCiphertext getEncryptedVote() {
		return encryptedVote;
	}

	ElGamalMultiRecipientCiphertext getExponentiatedEncryptedVote() {
		return exponentiatedEncryptedVote;
	}

	ElGamalMultiRecipientCiphertext getEncryptedPartialChoiceReturnCodes() {
		return encryptedPartialChoiceReturnCodes;
	}

	public static class Builder {

		private GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements;
		private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs;
		private ElGamalMultiRecipientCiphertext encryptedVote;
		private ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
		private ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;

		public Builder setCcrExponentiatedGammaElements(
				final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements) {
			this.ccrExponentiatedGammaElements = ccrExponentiatedGammaElements;
			return this;
		}

		public Builder setCcrExponentiationProofs(
				final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs) {
			this.ccrExponentiationProofs = ccrExponentiationProofs;
			return this;
		}

		public Builder setEncryptedVote(final ElGamalMultiRecipientCiphertext encryptedVote) {
			this.encryptedVote = encryptedVote;
			return this;
		}

		public Builder setExponentiatedEncryptedVote(final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote) {
			this.exponentiatedEncryptedVote = exponentiatedEncryptedVote;
			return this;
		}

		public Builder setEncryptedPartialChoiceReturnCodes(final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {
			this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodes;
			return this;
		}

		public SendVoteAgreementInput build() {
			checkNotNull(ccrExponentiatedGammaElements);
			checkNotNull(ccrExponentiationProofs);
			checkNotNull(encryptedVote);
			checkNotNull(exponentiatedEncryptedVote);
			checkNotNull(encryptedPartialChoiceReturnCodes);

			// Cross-group checks
			final ImmutableList<GqGroup> gqGroups = ImmutableList.of(ccrExponentiatedGammaElements.getGroup(), encryptedVote.getGroup(),
					exponentiatedEncryptedVote.getGroup(), encryptedPartialChoiceReturnCodes.getGroup());
			checkArgument(allEqual(gqGroups.stream(), Function.identity()), "All inputs must have the same group.");
			checkArgument(ccrExponentiationProofs.getGroup().hasSameOrderAs(encryptedVote.getGroup()),
					"The CCR's exponentiation proofs' group must have the same order as the encrypted vote's group.");

			// Size checks
			final ImmutableList<Integer> sizes = ImmutableList.of(ccrExponentiatedGammaElements.getElementSize(),
					ccrExponentiationProofs.getElementSize(), encryptedPartialChoiceReturnCodes.size());
			checkArgument(allEqual(sizes.stream(), Function.identity()),
					"The CCR's exponentiated gamma elements, the CCR's exponentiation proofs and the encrypted partial Choice Return Codes must have the same size.");
			checkArgument(ccrExponentiatedGammaElements.getElementSize() <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
					"The size of the CCR's exponentiated gamma elements must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
					ccrExponentiatedGammaElements.getElementSize(), MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);

			checkArgument(ccrExponentiatedGammaElements.size() == ControlComponentNode.ids().size(),
					"There must be as many CCR's exponentiated gamma elements as node ids.");
			checkArgument(ccrExponentiationProofs.size() == ControlComponentNode.ids().size(),
					"There must be as many CCR's exponentiation proofs as node ids.");

			checkArgument(encryptedVote.size() > 0, "The size of the encrypted vote must be at least one.");
			checkArgument(encryptedVote.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
					"The size of the encrypted vote must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
					encryptedVote.size(), MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);

			checkArgument(exponentiatedEncryptedVote.size() == 1, "The exponentiated encrypted votes must have exactly one phi element.");

			return new SendVoteAgreementInput(ccrExponentiatedGammaElements, ccrExponentiationProofs, encryptedVote, exponentiatedEncryptedVote,
					encryptedPartialChoiceReturnCodes);
		}
	}
}
