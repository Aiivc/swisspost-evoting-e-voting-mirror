/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.VerifiablePlaintextDecryption;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

@Service
public class NewMixDecOfflineService {

	private static final String MIX_DEC_OFFLINE = "MixDecOffline";
	private final Mixnet mixnet;
	private final ZeroKnowledgeProof zeroKnowledgeProof;

	public NewMixDecOfflineService(final Mixnet mixnet, final ZeroKnowledgeProof zeroKnowledgeProof) {
		this.mixnet = mixnet;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
	}

	/**
	 * @param electionEventId                ee, the election event identifier. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    bb, the ballot box identifier. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne delta_hat. Must be strictly positive.
	 * @param partiallyDecryptedVotes        c<sub>dec,4</sub>, a vector of ciphertexts. Must be non-null.
	 * @param electoralBoardKeyPair          (EB<sub>pk</sub>, EB<sub>sk</sub>), the key pair of the electoral board. Must be non-null.
	 * @return the result of the computations containing a verifiable shuffle and a verifiable plaintext decryption.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>there are less than 2 votes.</li>
	 *                                       <li>the partially encrypted votes do not have exactly number of allowed write-ins + 1 elements</li>
	 *                                       <li>the partially encrypted votes have more elements than the electoral board keys</li>
	 *                                   </ul>
	 */
	@SuppressWarnings("java:S117")
	public MixDecOfflineOutput mixDecOffline(final String electionEventId, final String ballotBoxId, final int numberOfAllowedWriteInsPlusOne,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> partiallyDecryptedVotes,
			final ElGamalMultiRecipientKeyPair electoralBoardKeyPair) {

		// Context
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);
		checkArgument(numberOfAllowedWriteInsPlusOne > 0, "The number of allowed write-ins + 1 must be strictly greater than 0. [delta_hat: %s]",
				numberOfAllowedWriteInsPlusOne);
		final int delta_hat = numberOfAllowedWriteInsPlusOne;

		// Input
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_4 = checkNotNull(partiallyDecryptedVotes);
		final ElGamalMultiRecipientKeyPair EB_pk_EB_sk = checkNotNull(electoralBoardKeyPair);

		final ElGamalMultiRecipientPublicKey EB_pk = EB_pk_EB_sk.getPublicKey();

		// Requires
		final int N_c_hat = c_dec_4.size();
		final int l = c_dec_4.getElementSize();
		final int delta = EB_pk.size();
		checkArgument(N_c_hat >= 2, "There must be at least 2 partially decrypted votes. [N_c_hat: %s]", N_c_hat);
		checkArgument(l == delta_hat,
				"The number of elements in the partially decrypted votes must correspond to the number of allowed write-ins + 1. [l: %s, delta_hat: %s]",
				l, delta_hat);
		checkArgument(l <= delta, "The partially decrypted votes must not have more elements than the electoral board keys. [l: %s, delta: %s]", l,
				delta);

		// Operation
		final ImmutableList<String> i_aux = ImmutableList.of(ee, bb, MIX_DEC_OFFLINE);
		final VerifiableShuffle c_mix_5_pi_mix_5 = mixnet.genVerifiableShuffle(c_dec_4, EB_pk);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_5 = c_mix_5_pi_mix_5.getShuffledCiphertexts();
		final VerifiableDecryptions c_dec_5_pi_dec_5 = zeroKnowledgeProof.genVerifiableDecryptions(c_mix_5, EB_pk_EB_sk, i_aux);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_5 = c_dec_5_pi_dec_5.getCiphertexts();
		final GroupVector<DecryptionProof, ZqGroup> pi_dec_5 = c_dec_5_pi_dec_5.getDecryptionProofs();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = c_dec_5.stream()
				.map(c_dec_5_i -> new ElGamalMultiRecipientMessage(c_dec_5_i.getPhi()))
				.collect(GroupVector.toGroupVector());

		return new MixDecOfflineOutput(c_mix_5_pi_mix_5, m, pi_dec_5);
	}

	/**
	 * Value class containing the result of a re-encrypting shuffle and decryption.
	 * <p>
	 * It is composed of:
	 * <ul>
	 * 		<li>a verifiable shuffle.</li>
	 * 		<li>a verifiable plaintext decryption.</li>
	 * </ul>
	 * </p>
	 */
	static class MixDecOfflineOutput {

		private final VerifiableShuffle verifiableShuffle;
		private final VerifiablePlaintextDecryption verifiablePlaintextDecryption;

		@VisibleForTesting
		MixDecOfflineOutput(final VerifiableShuffle verifiableShuffle, final GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes,
				final GroupVector<DecryptionProof, ZqGroup> decryptionProofs) {
			checkNotNull(verifiableShuffle);
			checkNotNull(decryptedVotes);
			checkNotNull(decryptionProofs);

			// Cross-group checks
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> shuffledCiphertexts = verifiableShuffle.getShuffledCiphertexts();
			checkArgument(shuffledCiphertexts.getGroup().equals(decryptedVotes.getGroup()),
					"The shuffled votes must have the same group as the decrypted votes.");
			checkArgument(decryptedVotes.getGroup().hasSameOrderAs(decryptionProofs.getGroup()),
					"The decrypted votes and the decryption proofs must have the same group order.");

			// Cross-dimension check
			checkArgument(shuffledCiphertexts.size() == decryptedVotes.size(), "The shuffled votes and the decrypted votes must have the same vector size.");
			checkArgument(shuffledCiphertexts.getElementSize() == decryptedVotes.getElementSize(), "The shuffled votes and the decrypted votes must have the same element size.");
			checkArgument(decryptedVotes.size() == decryptionProofs.size(), "The decrypted votes and the decryption proofs must have the same vector size.");

			this.verifiableShuffle = verifiableShuffle;
			this.verifiablePlaintextDecryption = new VerifiablePlaintextDecryption(decryptedVotes, decryptionProofs);
		}

		public VerifiableShuffle getVerifiableShuffle() {
			return verifiableShuffle;
		}

		public VerifiablePlaintextDecryption getVerifiablePlaintextDecryption() {
			return verifiablePlaintextDecryption;
		}
	}
}
