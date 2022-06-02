/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.domain.common;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Represents the voting client public keys.
 */
public record VotingClientPublicKeys(GqGroup encryptionParameters, ElGamalMultiRecipientPublicKey electionPublicKey,
									 ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {

	public VotingClientPublicKeys {
		checkNotNull(encryptionParameters);
		checkNotNull(electionPublicKey);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		VotingClientPublicKeys that = (VotingClientPublicKeys) o;
		return encryptionParameters.equals(that.encryptionParameters) && electionPublicKey.equals(that.electionPublicKey)
				&& choiceReturnCodesEncryptionPublicKey.equals(that.choiceReturnCodesEncryptionPublicKey);
	}

}
