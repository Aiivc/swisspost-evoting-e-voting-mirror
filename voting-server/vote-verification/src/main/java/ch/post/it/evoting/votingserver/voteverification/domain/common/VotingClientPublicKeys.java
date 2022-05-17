/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.domain.common;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Represents the voting client public keys.
 */
public class VotingClientPublicKeys {

	private final GqGroup encryptionParameters;

	private final ElGamalMultiRecipientPublicKey electionPublicKey;

	private final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

	public VotingClientPublicKeys(
			final GqGroup encryptionParameters,
			final ElGamalMultiRecipientPublicKey electionPublicKey,
			final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
		this.encryptionParameters = checkNotNull(encryptionParameters);
		this.electionPublicKey = checkNotNull(electionPublicKey);
		this.choiceReturnCodesEncryptionPublicKey = checkNotNull(choiceReturnCodesEncryptionPublicKey);
	}

	public GqGroup getEncryptionParameters() {
		return encryptionParameters;
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey() {
		return electionPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey() {
		return choiceReturnCodesEncryptionPublicKey;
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

	@Override
	public int hashCode() {
		return Objects.hash(encryptionParameters, electionPublicKey, choiceReturnCodesEncryptionPublicKey);
	}
}
