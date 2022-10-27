/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setuptally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the SetupTallyEB algorithm.
 */
@Service
public class SetupTallyEBAlgorithm {

	private static final String SETUP_TALLY_CCM = "SetupTallyCCM";
	private final Hash hash;
	private final ElGamal elGamal;
	private final ZeroKnowledgeProof zeroKnowledgeProof;

	public SetupTallyEBAlgorithm(final Hash hash, final ElGamal elGamal,
			final ZeroKnowledgeProof zeroKnowledgeProof) {
		this.hash = hash;
		this.elGamal = elGamal;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
	}

	/**
	 * Generates the last key pair (electoral board key pair (EB<sub>pk</sub>, EB<sub>sk</sub>)) and combines the CCMs' election public keys to yield
	 * the election public key (EL<sub>pk</sub>).
	 *
	 * @param input           the {@link SetupTallyEBInput} containing all needed inputs. Non-null.
	 * @param electionEventId ee, the identifier of the election event. Must be non-null and a valid UUID.
	 * @return the election public key and the electoral board public key encapsulated in a {@link SetupTallyEBOutput}.
	 * @throws NullPointerException     if the input parameter or the {@code electionEventId} is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>δ is not smaller or equal to μ.</li>
	 *                                      <li>k is not greater or equal to 2.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public SetupTallyEBOutput setupTallyEB(final SetupTallyEBInput input, final String electionEventId) {
		checkNotNull(input);

		// Context.
		final GqGroup group = input.ccmElectionPublicKeys().getGroup();
		final BigInteger q = group.getQ();
		final String ee = validateUUID(electionEventId);

		// Variables.
		final ElGamalMultiRecipientPublicKey EL_pk_1 = input.ccmElectionPublicKeys().get(0);
		final ElGamalMultiRecipientPublicKey EL_pk_2 = input.ccmElectionPublicKeys().get(1);
		final ElGamalMultiRecipientPublicKey EL_pk_3 = input.ccmElectionPublicKeys().get(2);
		final ElGamalMultiRecipientPublicKey EL_pk_4 = input.ccmElectionPublicKeys().get(3);
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_EL_pk = input.schnorrProofs();
		final int delta = input.maxWriteInsInAllVerificationCardSets() + 1;
		final HashableList PW = input.electoralBoardMembersPasswords().stream()
				.map(PW_i -> HashableByteArray.from(StandardCharsets.UTF_8.encode(CharBuffer.wrap(PW_i)).array()))
				.collect(HashableList.toHashableList());
		final int k = PW.toHashableForm().size();
		final int mu = EL_pk_1.getKeyElements().size();

		// Require.
		checkArgument(delta <= mu, "Requires delta <= mu.");
		checkArgument(k >= 2, "Requires k >= 2.");

		// Operation.
		final ElGamalMultiRecipientPublicKey EL_pk_1_prime =
				new ElGamalMultiRecipientPublicKey(GroupVector.from(EL_pk_1.getKeyElements().subList(0, delta)));
		final ElGamalMultiRecipientPublicKey EL_pk_2_prime =
				new ElGamalMultiRecipientPublicKey(GroupVector.from(EL_pk_2.getKeyElements().subList(0, delta)));
		final ElGamalMultiRecipientPublicKey EL_pk_3_prime =
				new ElGamalMultiRecipientPublicKey(GroupVector.from(EL_pk_3.getKeyElements().subList(0, delta)));
		final ElGamalMultiRecipientPublicKey EL_pk_4_prime =
				new ElGamalMultiRecipientPublicKey(GroupVector.from(EL_pk_4.getKeyElements().subList(0, delta)));

		final List<String> i_aux_1 = Arrays.asList(ee, SETUP_TALLY_CCM, integerToString(1));
		final List<String> i_aux_2 = Arrays.asList(ee, SETUP_TALLY_CCM, integerToString(2));
		final List<String> i_aux_3 = Arrays.asList(ee, SETUP_TALLY_CCM, integerToString(3));
		final List<String> i_aux_4 = Arrays.asList(ee, SETUP_TALLY_CCM, integerToString(4));

		final List<String> i_aux_EB = Arrays.asList(ee, "SetupTallyEB");

		final GroupVector<SchnorrProof, ZqGroup> pi_EL_pk_1 = pi_EL_pk.get(0);
		final GroupVector<SchnorrProof, ZqGroup> pi_EL_pk_2 = pi_EL_pk.get(1);
		final GroupVector<SchnorrProof, ZqGroup> pi_EL_pk_3 = pi_EL_pk.get(2);
		final GroupVector<SchnorrProof, ZqGroup> pi_EL_pk_4 = pi_EL_pk.get(3);

		final List<GqElement> EB_pk_elements = new ArrayList<>();
		final List<SchnorrProof> pi_EB_elements = new ArrayList<>();
		for (int i = 0; i < delta; i++) {
			final boolean verifSch_1 = zeroKnowledgeProof.verifySchnorrProof(pi_EL_pk_1.get(i), EL_pk_1_prime.get(i), i_aux_1);
			final boolean verifSch_2 = zeroKnowledgeProof.verifySchnorrProof(pi_EL_pk_2.get(i), EL_pk_2_prime.get(i), i_aux_2);
			final boolean verifSch_3 = zeroKnowledgeProof.verifySchnorrProof(pi_EL_pk_3.get(i), EL_pk_3_prime.get(i), i_aux_3);
			final boolean verifSch_4 = zeroKnowledgeProof.verifySchnorrProof(pi_EL_pk_4.get(i), EL_pk_4_prime.get(i), i_aux_4);

			if (!(verifSch_1 && verifSch_2 && verifSch_3 && verifSch_4)) {
				throw new IllegalStateException(String.format(
						"Schnorr proofs verification failed. [electionEventId: %s, verifSch_1: %s, verifSch_2: %s, verifSch_3: %s, verifSch_4: %s]",
						ee, verifSch_1, verifSch_2, verifSch_3, verifSch_4));
			}

			final ZqElement EB_sk_i = hash.recursiveHashToZq(q,
					(HashableList.of(HashableString.from("ElectoralBoardSecretKey"), HashableString.from(electionEventId),
							HashableBigInteger.from(BigInteger.valueOf(i)), PW)));
			final GqElement EB_pk_i = group.getGenerator().exponentiate(EB_sk_i);
			final SchnorrProof pi_EB_i = zeroKnowledgeProof.genSchnorrProof(EB_sk_i, EB_pk_i, i_aux_EB);

			EB_pk_elements.add(EB_pk_i);
			pi_EB_elements.add(pi_EB_i);
		}

		final ElGamalMultiRecipientPublicKey EB_pk = new ElGamalMultiRecipientPublicKey(GroupVector.from(EB_pk_elements));
		final GroupVector<SchnorrProof, ZqGroup> pi_EB = GroupVector.from(pi_EB_elements);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk_prime_vector_EB_pk = GroupVector.of(EL_pk_1_prime, EL_pk_2_prime,
				EL_pk_3_prime, EL_pk_4_prime, EB_pk);
		final ElGamalMultiRecipientPublicKey EL_pk = elGamal.combinePublicKeys(EL_pk_prime_vector_EB_pk);

		// Wipe the passwords after usage
		PW.toHashableForm().forEach(PW_i -> Arrays.fill((byte[]) PW_i.toHashableForm(), (byte) 0));
		input.electoralBoardMembersPasswords().forEach(PW_i -> Arrays.fill(PW_i, '0'));

		// Output.
		return new SetupTallyEBOutput(EL_pk, EB_pk, pi_EB);
	}
}
