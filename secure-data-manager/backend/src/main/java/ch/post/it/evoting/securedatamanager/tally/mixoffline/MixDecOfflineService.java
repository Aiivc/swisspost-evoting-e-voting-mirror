/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.securedatamanager.ElectoralBoardPasswordValidation;

@Service
public class MixDecOfflineService {

	private static final String MIX_DEC_OFFLINE = "MixDecOffline";
	private final Mixnet mixnet;
	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final HashService hashService;

	public MixDecOfflineService(final Mixnet mixnet, final ZeroKnowledgeProof zeroKnowledgeProof, final HashService hashService) {
		this.mixnet = mixnet;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.hashService = hashService;
	}

	/**
	 * @param electionEventId                ee, the election event identifier. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    bb, the ballot box identifier. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne delta_hat. Must be strictly positive.
	 * @param partiallyDecryptedVotes        c<sub>dec,4</sub>, a vector of ciphertexts. Must be non-null.
	 * @param electoralBoardMembersPasswords (PW<sub>0</sub>, ... , PW<sub>k-1</sub>), the passwords of k electoral board members. Must be non-null.
	 * @return the result of the computations containing a verifiable shuffle and a verifiable plaintext decryption.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>there are less than 2 votes.</li>
	 *                                       <li>the partially encrypted votes do not have exactly number of allowed write-ins + 1 elements</li>
	 *                                       <li>the partially encrypted votes have more elements than the electoral board keys</li>
	 *                                       <li>the passwords of the electoral board members are not valid.</li>
	 *                                       <li>there is less than 2 electoral board members.</li>
	 *                                   </ul>
	 */
	@SuppressWarnings("java:S117")
	public MixDecOfflineOutput mixDecOffline(final String electionEventId, final String ballotBoxId, final int numberOfAllowedWriteInsPlusOne,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> partiallyDecryptedVotes, final List<char[]> electoralBoardMembersPasswords) {
		checkNotNull(partiallyDecryptedVotes);
		final ImmutableList<char[]> immutablePasswords = ImmutableList.copyOf(
				checkNotNull(electoralBoardMembersPasswords).stream().map(char[]::clone).toList());
		immutablePasswords.forEach(Preconditions::checkNotNull);
		immutablePasswords.forEach(ElectoralBoardPasswordValidation::validate);

		// Context
		final GqGroup group = partiallyDecryptedVotes.getGroup();
		final BigInteger q = group.getQ();
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);
		checkArgument(numberOfAllowedWriteInsPlusOne > 0, "The number of allowed write-ins + 1 must be strictly greater than 0. [delta_hat: %s]",
				numberOfAllowedWriteInsPlusOne);
		final int delta_hat = numberOfAllowedWriteInsPlusOne;

		// Input
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_4 = partiallyDecryptedVotes;
		final HashableList PW = immutablePasswords.stream()
				.map(PW_i -> HashableByteArray.from(StandardCharsets.UTF_8.encode(CharBuffer.wrap(PW_i)).array()))
				.collect(HashableList.toHashableList());

		// Requires
		final int N_c_hat = c_dec_4.size();
		final int l = c_dec_4.getElementSize();
		final int k = PW.toHashableForm().size();
		checkArgument(N_c_hat >= 2, "There must be at least 2 partially decrypted votes. [N_c_hat: %s]", N_c_hat);
		checkArgument(l == delta_hat,
				"The number of elements in the partially decrypted votes must correspond to the number of allowed write-ins + 1. [l: %s, delta_hat: %s]",
				l, delta_hat);
		// l <= delta is obtained because the electoral board keys have delta_hat elements.
		checkArgument(k >= 2, "There must be at least 2 electoral board members. [k: %s]", k);

		// Operation
		final List<ZqElement> secretKeyElements = new ArrayList<>();
		for (int i = 0; i < delta_hat; i++) {
			final ZqElement EB_sk_i = hashService.recursiveHashToZq(q,
					(HashableList.of(HashableString.from("ElectoralBoardSecretKey"), HashableString.from(electionEventId),
							HashableBigInteger.from(BigInteger.valueOf(i)), PW)));
			secretKeyElements.add(EB_sk_i);
			// EB_pk is computed during the generation of the key pair (EB_pk, EB_sk).
		}
		final ElGamalMultiRecipientPrivateKey EB_sk = new ElGamalMultiRecipientPrivateKey(secretKeyElements);
		final ElGamalMultiRecipientKeyPair EB_pk_EB_sk = ElGamalMultiRecipientKeyPair.from(EB_sk, group.getGenerator());
		final ElGamalMultiRecipientPublicKey EB_pk = EB_pk_EB_sk.getPublicKey();

		final ImmutableList<String> i_aux = Stream.of(ee, bb, MIX_DEC_OFFLINE).collect(ImmutableList.toImmutableList());
		final VerifiableShuffle c_mix_5_pi_mix_5 = mixnet.genVerifiableShuffle(c_dec_4, EB_pk);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_5 = c_mix_5_pi_mix_5.getShuffledCiphertexts();
		final VerifiableDecryptions c_dec_5_pi_dec_5 = zeroKnowledgeProof.genVerifiableDecryptions(c_mix_5, EB_pk_EB_sk, i_aux);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_5 = c_dec_5_pi_dec_5.getCiphertexts();
		final GroupVector<DecryptionProof, ZqGroup> pi_dec_5 = c_dec_5_pi_dec_5.getDecryptionProofs();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = c_dec_5.stream()
				.map(c_dec_5_i -> new ElGamalMultiRecipientMessage(c_dec_5_i.getPhi()))
				.collect(GroupVector.toGroupVector());

		PW.toHashableForm().forEach(PW_i -> Arrays.fill((byte[]) PW_i.toHashableForm(), (byte) 0));
		immutablePasswords.forEach(PW_i -> Arrays.fill(PW_i, '0'));

		return new MixDecOfflineOutput(c_mix_5_pi_mix_5, m, pi_dec_5);
	}
}
