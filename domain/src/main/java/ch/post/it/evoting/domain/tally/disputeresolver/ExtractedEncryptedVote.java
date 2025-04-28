/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Function;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;

/**
 * @param encryptedVote                     E1, the encrypted vote. Must be non-null.
 * @param exponentiatedEncryptedVote        E&#771;1, the exponentiated encrypted vote. Must be non-null.
 * @param encryptedPartialChoiceReturnCodes E2, the encrypted partial Choice Return Codes. Must be non-null.
 */
public record ExtractedEncryptedVote(ElGamalMultiRecipientCiphertext encryptedVote,
									 ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
									 ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) implements HashableList {

	public ExtractedEncryptedVote {
		checkNotNull(encryptedVote);
		checkNotNull(exponentiatedEncryptedVote);
		checkNotNull(encryptedPartialChoiceReturnCodes);

		final int delta = encryptedVote.size();
		checkArgument(delta <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The size of the encrypted vote must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				delta, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		checkArgument(exponentiatedEncryptedVote.size() == 1,
				"The size of the exponentiated encrypted vote must be equal to 1.");
		final int psi = encryptedPartialChoiceReturnCodes.size();
		checkArgument(psi <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
				"The size of the encrypted partial Choice Return Codes must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				psi, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);

		checkArgument(allEqual(Stream.of(encryptedVote.getGroup(), exponentiatedEncryptedVote.getGroup(), exponentiatedEncryptedVote.getGroup()),
						Function.identity()),
				"The encryption groups of the encrypted vote, exponentiated encrypted vote and encrypted partial choice return codes must be the same.");

		// The constructor of ElGamalMultiRecipientCiphertext ensures the size is strictly positive.
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				encryptedVote,
				exponentiatedEncryptedVote,
				encryptedPartialChoiceReturnCodes
		);
	}
}
