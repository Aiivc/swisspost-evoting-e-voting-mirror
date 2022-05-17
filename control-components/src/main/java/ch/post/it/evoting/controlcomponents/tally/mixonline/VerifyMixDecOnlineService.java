/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.domain.tally.VerifyMixDecInput;

/**
 * Implements the VerifyMixDecOnline_j algorithm.
 */
@Service
class VerifyMixDecOnlineService {

	private static final String MIX_DEC_ONLINE = "MixDecOnline";

	private final Mixnet mixnetService;
	private final ElGamal elGamalService;
	private final ZeroKnowledgeProof zeroKnowledgeProofService;

	VerifyMixDecOnlineService(
			final Mixnet mixnetService,
			final ElGamal elGamalService,
			final ZeroKnowledgeProof zeroKnowledgeProofService) {
		this.mixnetService = mixnetService;
		this.elGamalService = elGamalService;
		this.zeroKnowledgeProofService = zeroKnowledgeProofService;
	}

	/**
	 * Verifies the preceding control components' mixing and decryption proofs. This is not done by the very first control component.
	 *
	 * @param context the {@link VerifyMixDecOnlineContext} containing the needed ids.
	 * @param input   the {@link VerifyMixDecInput} containing the needed inputs.
	 * @return {@code true} all preceding shuffle and decryption proofs are verified, {@code false} otherwise.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>There are less than two votes.</li>
	 *                                      <li>The ciphertexts element size does not match the number of allowed write-ins + 1.</li>
	 *                                      <li>The ciphertexts element size is not smaller or equal to the election public key size.</li>
	 *                                      <li>There is not the expected number of verifiable shuffles.</li>
	 *                                      <li>There is not the expected number of verifiable decryptions.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	boolean verifyMixDecOnline(final VerifyMixDecOnlineContext context, final VerifyMixDecInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Requires.
		final int N_c_hat = input.getInitialCiphertexts().size();
		checkArgument(N_c_hat >= 2, "There must be at least two votes.");

		final int l = input.getInitialCiphertexts().getElementSize();
		final int delta_hat = context.getNumberOfAllowedWriteInsPlusOne();
		checkArgument(l == delta_hat, "The ciphertexts size must be the number of allowed write-ins + 1. [l: %s, delta_hat: %s]", l, delta_hat);

		final int delta = input.getElectionPublicKey().size();
		// Ciphertext size positivity ensured by ElGamalCiphertext.
		// Public keys consistency ensured by VerifyMixDecInput.

		// Size checks.
		final int j = context.getNodeId();
		final int verifiableShufflesSize = input.getPrecedingVerifiableShuffledVotes().size();
		checkArgument(verifiableShufflesSize == j - 1, "Wrong number of verifiable shuffles. [expected: %s, actual: %s]", j - 1,
				verifiableShufflesSize);
		final int verifiableDecryptionsSize = input.getPrecedingVerifiableDecryptedVotes().size();
		checkArgument(verifiableDecryptionsSize == j - 1, "Wrong number of verifiable decryptions. [expected: %s, actual: %s]",
				j - 1, verifiableDecryptionsSize);

		// Variables.
		final ElGamalMultiRecipientPublicKey EL_pk = input.getElectionPublicKey();
		final List<ElGamalMultiRecipientPublicKey> ccmElectionPublicKeys = input.getCcmElectionPublicKeys();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_init_j = input.getInitialCiphertexts();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_1 = input.getPrecedingVerifiableShuffledVotes().get(0)
				.getShuffledCiphertexts();
		final ShuffleArgument pi_mix_1 = input.getPrecedingVerifiableShuffledVotes().get(0).getShuffleArgument();
		final String ee = context.getElectionEventId();
		final String bb = context.getBallotBoxId();
		final ElGamalMultiRecipientPublicKey EL_pk_1 = ccmElectionPublicKeys.get(0);
		final VerifiableDecryptions dec_1 = input.getPrecedingVerifiableDecryptedVotes().get(0);
		final ElGamalMultiRecipientPublicKey EB_pk = input.getElectoralBoardPublicKey();

		// Operation.
		final List<ElGamalMultiRecipientPublicKey> EL_pk_prime = ccmElectionPublicKeys.stream()
				.map(ccmElectionPublicKey -> ccmElectionPublicKey.getKeyElements().subList(0, delta))
				.map(ElGamalMultiRecipientPublicKey::new)
				.collect(Collectors.toList());

		final boolean shuffleVerif_1 = mixnetService.verifyShuffle(c_init_j, c_mix_1, pi_mix_1, EL_pk).isVerified();

		final List<String> i_aux_1 = Arrays.asList(ee, bb, MIX_DEC_ONLINE, integerToString(1));
		final boolean decryptVerif_1 = zeroKnowledgeProofService.verifyDecryptions(c_mix_1, EL_pk_1, dec_1, i_aux_1).isVerified();

		boolean shuffleVerif = shuffleVerif_1;
		boolean decryptVerif = decryptVerif_1;
		for (int k = 1; k < j - 1; k++) {
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys = Streams.concat(
							EL_pk_prime.subList(k, EL_pk_prime.size()).stream(),
							Stream.of(EB_pk))
					.collect(GroupVector.toGroupVector());
			final ElGamalMultiRecipientPublicKey EL_pk_bar = elGamalService.combinePublicKeys(publicKeys);

			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_k_minus_one = input.getPrecedingVerifiableDecryptedVotes()
					.get(k - 1).getCiphertexts();
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_k = input.getPrecedingVerifiableShuffledVotes().get(k)
					.getShuffledCiphertexts();
			final ShuffleArgument pi_mix_k = input.getPrecedingVerifiableShuffledVotes().get(k).getShuffleArgument();
			final boolean shuffleVerif_k = mixnetService.verifyShuffle(c_dec_k_minus_one, c_mix_k, pi_mix_k, EL_pk_bar).isVerified();

			final List<String> i_aux_k = Arrays.asList(ee, bb, MIX_DEC_ONLINE, integerToString(k + 1));
			final VerifiableDecryptions dec_k = input.getPrecedingVerifiableDecryptedVotes().get(k);
			final ElGamalMultiRecipientPublicKey EL_pk_k = ccmElectionPublicKeys.get(k);
			final boolean decryptVerif_k = zeroKnowledgeProofService.verifyDecryptions(c_mix_k, EL_pk_k, dec_k, i_aux_k).isVerified();

			shuffleVerif = shuffleVerif && shuffleVerif_k;
			decryptVerif = decryptVerif && decryptVerif_k;
		}

		return shuffleVerif && decryptVerif;
	}

	/**
	 * Regroups the context information needed by the VerifyMixDecOnline_j algorithm.
	 */
	static class VerifyMixDecOnlineContext {

		private final int nodeId;
		private final String electionEventId;
		private final String ballotBoxId;
		private final int numberOfAllowedWriteInsPlusOne;

		/**
		 * Construct the context.
		 *
		 * @throws FailedValidationException if the ids are invalid.
		 * @throws NullPointerException      if the ids are null.
		 */
		VerifyMixDecOnlineContext(final int nodeId, final String electionEventId, final String ballotBoxId,
				final int numberOfAllowedWriteInsPlusOne) {
			this.nodeId = nodeId;
			this.electionEventId = validateUUID(electionEventId);
			this.ballotBoxId = validateUUID(ballotBoxId);
			this.numberOfAllowedWriteInsPlusOne = numberOfAllowedWriteInsPlusOne;
		}

		public int getNodeId() {
			return nodeId;
		}

		public String getElectionEventId() {
			return electionEventId;
		}

		public String getBallotBoxId() {
			return ballotBoxId;
		}

		public int getNumberOfAllowedWriteInsPlusOne() {
			return numberOfAllowedWriteInsPlusOne;
		}
	}

}
