/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ExponentiationProofGroupVectorDeserializer;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.GqGroupVectorDeserializer;

/**
 * @param verificationCardId                 vc_id, the verification card id. Must be a valid uuid.
 * @param exponentiatedGammas                (d<sub>1</sub>, d<sub>2</sub>, d<sub>3</sub>, d<sub>4</sub>), the CCR's exponentiated gammas. Must be
 *                                           non-null and of size of number of control components.
 * @param exponentiationProofs               (pi_decPCC1, pi_decPCC2, pi_decPCC3, pi_decPCC4), the CCR's exponentiation proofs. Must be non-null and
 *                                           of size of number of control components.
 * @param encryptedVote                      E1, the encrypted vote. Must be non-null.
 * @param exponentiatedEncryptedVote         E_tilde, the exponentiated encrypted vote. Must be non-null.
 * @param encryptedPartialChoiceReturnCodes  E2, the encrypted partial Choice Return Codes. Must be non-null.
 * @param hashedLongVoteCastReturnCodeShares (hlVCC<sub>id,1</sub>, hlVCC<sub>id,2</sub>, hlVCC<sub>id,3</sub>, hlVCC<sub>id,4</sub>), the CCR's
 *                                           hashed long Vote Cast Return Code shares. Must be non-null.
 */
public record ExtractedVerificationCard(String verificationCardId,
										@JsonDeserialize(using = GqGroupVectorDeserializer.class)
										GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> exponentiatedGammas,
										@JsonDeserialize(using = ExponentiationProofGroupVectorDeserializer.class)
										GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> exponentiationProofs,
										ElGamalMultiRecipientCiphertext encryptedVote,
										ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
										ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes,
										ImmutableList<String> hashedLongVoteCastReturnCodeShares) implements HashableList {

	public ExtractedVerificationCard {
		validateUUID(verificationCardId);
		checkNotNull(encryptedVote);
		checkNotNull(exponentiatedEncryptedVote);
		checkNotNull(encryptedPartialChoiceReturnCodes);
		checkNotNull(hashedLongVoteCastReturnCodeShares);

		checkArgument(encryptedVote.size() <= encryptedPartialChoiceReturnCodes.size() + 1,
				"The encrypted vote size must be smaller or equal to the encrypted partial choice return codes size + 1.");
		checkArgument(exponentiatedEncryptedVote.size() == 1, "The exponentiated encrypted vote size must be one.");
		checkArgument(exponentiatedGammas.size() == ControlComponentNode.ids().size(),
				"There must be %s exponentiated gammas lists.", ControlComponentNode.ids().size());
		checkArgument(exponentiationProofs.size() == ControlComponentNode.ids().size(),
				"There must be %s exponentiation proofs gammas lists.", ControlComponentNode.ids().size());
		checkArgument(exponentiatedGammas.getElementSize() == exponentiationProofs.getElementSize(),
				"There must be as many exponentiated gammas as there are exponentiation proofs.");
		checkArgument(hashedLongVoteCastReturnCodeShares.size() == ControlComponentNode.ids().size(),
				"There must be %s hashed Long Vote Cast Return Code shares.", ControlComponentNode.ids().size());

		checkArgument(exponentiatedGammas.getGroup().hasSameOrderAs(exponentiationProofs.getGroup()),
				"The groups of the exponentiated gammas and the exponentiation proofs must be the same.");
		checkArgument(exponentiatedGammas.getGroup().equals(encryptedVote.getGroup()),
				"The groups of the exponentiated gammas and the encrypted vote must be the same.");
		checkArgument(encryptedVote.getGroup().equals(exponentiatedEncryptedVote.getGroup()),
				"The groups of the encrypted vote and the exponentiated encrypted vote must be the same.");
		checkArgument(encryptedVote.getGroup().equals(encryptedPartialChoiceReturnCodes.getGroup()),
				"The groups of the encrypted vote and the encrypted partial choice return codes must be the same.");
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(verificationCardId),
				exponentiatedGammas,
				exponentiationProofs,
				encryptedVote,
				exponentiatedEncryptedVote,
				encryptedPartialChoiceReturnCodes);

	}

}
