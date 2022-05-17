/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the MixDecOnline_j algorithm.
 */
@Service
public class NewMixDecOnlineService {

	private static final String MIX_DEC_ONLINE = "MixDecOnline";

	private final BallotBoxService ballotBoxService;
	private final Mixnet mixnet;
	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final ElGamal elGamal;
	private final int nodeId;

	public NewMixDecOnlineService(final BallotBoxService ballotBoxService, final Mixnet mixnet,
			final ZeroKnowledgeProof zeroKnowledgeProof, final ElGamal elGamal,
			@Value("${nodeID}")
			final int nodeId) {
		this.ballotBoxService = ballotBoxService;
		this.mixnet = mixnet;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.elGamal = elGamal;
		this.nodeId = nodeId;
	}

	/**
	 * Mixes and partially decrypts ciphertexts, providing proofs of knowledge for the shuffle and the decryption.
	 *
	 * @param context the context of the mixing and decryption. Must be non-null.
	 * @param input   the input to the mixing and decryption. Must be non-null.
	 * @return the output of the mixing and decryption of the ciphertexts.
	 */
	@SuppressWarnings("java:S117")
	MixDecryptOutput mixDecOnline(final MixDecryptContext context, final MixDecryptInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Context
		final String ee = context.getElectionEventId();
		final String bb = context.getBallotBoxId();
		final int j = nodeId;
		final int delta_hat = context.getNumberOfAllowedWriteInsPlusOne();

		// Input
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_j_minus_one = input.getPartiallyDecryptedVotes();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk = input.getCcmElectionPublicKeys();
		final ElGamalMultiRecipientPublicKey EB_pk = input.getElectoralBoardPublicKey();
		final ElGamalMultiRecipientPublicKey EL_pk_j = EL_pk.get(j - 1);
		final ElGamalMultiRecipientPrivateKey EL_sk_j = input.getCcmjElectionSecretKey();
		final ElGamalMultiRecipientKeyPair EL_pk_j_EL_sk_j = ElGamalMultiRecipientKeyPair.from(EL_sk_j, EL_pk_j.getGroup().getGenerator());
		checkArgument(EL_pk_j.equals(EL_pk_j_EL_sk_j.getPublicKey()),
				"The public key of the reconstituted CCMj election public key pair does not correspond to the given CCMj election public key.");

		final int N_c_hat = c_dec_j_minus_one.size();
		final int l = c_dec_j_minus_one.getElementSize();
		final int delta = EB_pk.size();
		final int mu = EL_sk_j.size();

		// Requires
		checkArgument(N_c_hat >= 2, "There must be at least 2 partially decrypted votes.");
		checkArgument(l == delta_hat, "The partially decrypted votes must have the allowed number of write-ins + 1 elements.");
		checkArgument(l <= delta, "The electoral board public key must not have less elements than the partially decrypted votes.");
		checkArgument(delta <= mu, "The CCM election keys must not have less elements than the electoral board public key.");
		checkArgument(!ballotBoxService.isMixed(bb), "The ballot box has already been mixed by the control component. [ballotBoxId: %s]", bb);

		// Operations
		final List<ElGamalMultiRecipientPublicKey> EL_pk_prime = EL_pk.stream()
				.map(EL_pk_k -> new ElGamalMultiRecipientPublicKey(EL_pk_k.getKeyElements().subList(0, delta)))
				.collect(Collectors.toList());
		final ElGamalMultiRecipientPublicKey EL_pk_bar = elGamal.combinePublicKeys(
				Streams.concat(EL_pk_prime.subList(j - 1, EL_pk_prime.size()).stream(), Stream.of(EB_pk)).collect(GroupVector.toGroupVector()));
		final List<String> i_aux = Arrays.asList(ee, bb, MIX_DEC_ONLINE, integerToString(j));
		final VerifiableShuffle cAndPi_mix_j = mixnet.genVerifiableShuffle(c_dec_j_minus_one, EL_pk_bar);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_j = cAndPi_mix_j.getShuffledCiphertexts();
		final VerifiableDecryptions cAndPi_dec_j = zeroKnowledgeProof.genVerifiableDecryptions(c_mix_j, EL_pk_j_EL_sk_j, i_aux);
		ballotBoxService.setMixed(bb);

		return new MixDecryptOutput(cAndPi_mix_j, cAndPi_dec_j, EL_pk_bar);
	}
}
