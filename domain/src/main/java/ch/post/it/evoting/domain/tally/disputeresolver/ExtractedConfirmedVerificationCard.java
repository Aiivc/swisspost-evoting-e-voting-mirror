/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * @param verificationCardId                 vc<sub>id</sub>, the verification card id. Must be non-null and a valid uuid.
 * @param partiallyDecryptedPCC              partiallyDecryptedPCC, the CCR's exponentiated gammas and exponentiation proofs. Must be non-null.
 * @param encryptedVote                      (E1, E&#771;1, E2), the encrypted vote, the exponentiated encrypted vote and the encrypted Partial Choice
 *                                           Return Codes. Must be non-null.
 * @param hashedLongVoteCastReturnCodeShares (hlVCC<sub>id,1</sub>, hlVCC<sub>id,2</sub>, hlVCC<sub>id,3</sub>, hlVCC<sub>id,4</sub>), the CCR's
 *                                           hashed long Vote Cast Return Code shares. Must be non-null.
 */
public record ExtractedConfirmedVerificationCard(String verificationCardId,
												 ExtractedPartiallyDecryptedPCC partiallyDecryptedPCC,
												 ExtractedEncryptedVote encryptedVote,
												 ImmutableList<String> hashedLongVoteCastReturnCodeShares) implements HashableList {

	public ExtractedConfirmedVerificationCard {
		validateUUID(verificationCardId);
		checkNotNull(partiallyDecryptedPCC);
		checkNotNull(encryptedVote);
		checkNotNull(hashedLongVoteCastReturnCodeShares);

		checkArgument(hashedLongVoteCastReturnCodeShares.size() == ControlComponentNode.ids().size(),
				"There must be exactly %s hashed Long Vote Cast Return Code shares.", ControlComponentNode.ids().size());
		hashedLongVoteCastReturnCodeShares.forEach(hlVCC -> {
			checkArgument(hlVCC.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
					"The hashed long Vote Cast Return Code shares must be of size l_HB64. [size: %s, l_HB64: %s]", hlVCC.length(),
					BASE64_ENCODED_HASH_OUTPUT_LENGTH);
			validateBase64Encoded(hlVCC);
		});

		checkArgument(partiallyDecryptedPCC.exponentiatedGammas().getGroup().equals(encryptedVote.exponentiatedEncryptedVote().getGroup()),
				"The encryption groups of the partially decrypted PCC and encrypted vote must be the same.");

		checkArgument(partiallyDecryptedPCC.exponentiatedGammas().getElementSize() == encryptedVote.encryptedPartialChoiceReturnCodes().size(),
				"The size of the exponentiated gammas must be equal to the number of encrypted partial Choice Return Codes.");

		// The constructors of ExtractedPartiallyDecryptedPCC and ExtractedEncryptedVote do group and size checks.
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(verificationCardId),
				partiallyDecryptedPCC,
				encryptedVote,
				hashedLongVoteCastReturnCodeShares.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList())
		);
	}
}
