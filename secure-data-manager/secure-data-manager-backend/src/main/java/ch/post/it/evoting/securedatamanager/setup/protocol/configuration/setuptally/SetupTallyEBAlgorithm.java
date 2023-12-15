/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setuptally;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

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
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsContext;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsInput;

/**
 * Implements the SetupTallyEB algorithm.
 */
@Service
public class SetupTallyEBAlgorithm {
	private final Hash hash;
	private final ElGamal elGamal;
	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm;

	public SetupTallyEBAlgorithm(final Hash hash, final ElGamal elGamal, final ZeroKnowledgeProof zeroKnowledgeProof,
			final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm) {
		this.hash = hash;
		this.elGamal = elGamal;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.verifyCCSchnorrProofsAlgorithm = verifyCCSchnorrProofsAlgorithm;
	}

	/**
	 * Generates the last key pair (electoral board key pair (EB<sub>pk</sub>, EB<sub>sk</sub>)) and combines the CCMs' election public keys to yield
	 * the election public key (EL<sub>pk</sub>).
	 *
	 * @param context the {@link SetupTallyEBContext} containing all needed context. Non-null.
	 * @param input   the {@link SetupTallyEBInput} containing all needed inputs. Non-null.
	 * @return the election public key and the electoral board public key encapsulated in a {@link SetupTallyEBOutput}.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the context and input do not have the same encryption group.</li>
	 *                                      <li>the size of the CCMj election public keys and Schnorr proofs must be equal to the maximum number of write-in options + 1.</li>
	 *                                      <li>δ is not smaller or equal to μ.</li>
	 *                                      <li>k is not greater or equal to 2.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public SetupTallyEBOutput setupTallyEB(final SetupTallyEBContext context, final SetupTallyEBInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Context.
		final GqGroup encryptionGroup = context.encryptionGroup();
		final BigInteger q = encryptionGroup.getQ();
		final String ee = context.electionEventId();
		final int mu = MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1;

		// Input.
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk_vector = input.ccmjElectionPublicKeys();
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_ELpk_vector = input.ccmjSchnorrProofs();
		final int delta = input.maxWriteInsInAllVerificationCardSets() + 1;
		final List<HashableByteArray> PW = input.electoralBoardMembersPasswords().stream()
				.map(PW_i -> HashableByteArray.from(StandardCharsets.UTF_8.encode(CharBuffer.wrap(PW_i)).array()))
				.toList();
		final int k = PW.size();

		// Cross-checks.
		checkArgument(EL_pk_vector.getGroup().equals(encryptionGroup),
				"The context and input's public keys must have the same encryption group.");
		checkArgument(EL_pk_vector.getElementSize() == mu && pi_ELpk_vector.getElementSize() == mu,
				"The size of the CCMj election public keys and Schnorr proofs must be equal to the maximum number of write-in options + 1.");

		// Require.
		checkArgument(delta <= mu, "Requires delta <= mu.");
		checkArgument(k >= 2, "Requires k >= 2.");

		// Operation.
		final VerifyCCSchnorrProofsContext verifyCCSchnorrProofsContext = new VerifyCCSchnorrProofsContext(encryptionGroup, ee, NODE_IDS.size(), mu);
		final VerifyCCSchnorrProofsInput verifyCCSchnorrProofsInput = new VerifyCCSchnorrProofsInput(EL_pk_vector, pi_ELpk_vector, "SetupTallyCCM");
		final boolean verifSch = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyCCSchnorrProofsContext, verifyCCSchnorrProofsInput);

		checkState(verifSch, "The CCMj Schnorr proofs are invalid.");

		final List<ElGamalMultiRecipientPublicKey> EL_pk_prime = new ArrayList<>(NODE_IDS.size());
		IntStream.range(0, NODE_IDS.size())
				.forEach(j -> {
					final ElGamalMultiRecipientPublicKey EL_pk_j_prime =
							new ElGamalMultiRecipientPublicKey(GroupVector.from(EL_pk_vector.get(j).getKeyElements().subList(0, delta)));
					EL_pk_prime.add(EL_pk_j_prime);
				});

		final List<String> i_aux_EB = Arrays.asList(ee, "SetupTallyEB");

		final List<GqElement> EB_pk_elements = new ArrayList<>();
		final List<SchnorrProof> pi_EB_elements = new ArrayList<>();
		for (int i = 0; i < delta; i++) {
			final ZqElement EB_sk_i = hash.recursiveHashToZq(q,
					Streams.concat(Stream.of(HashableString.from("ElectoralBoardSecretKey"), HashableString.from(ee),
							HashableBigInteger.from(BigInteger.valueOf(i))), PW.stream()).collect(HashableList.toHashableList()));

			final GqElement EB_pk_i = encryptionGroup.getGenerator().exponentiate(EB_sk_i);

			final SchnorrProof pi_EB_i = zeroKnowledgeProof.genSchnorrProof(EB_sk_i, EB_pk_i, i_aux_EB);

			EB_pk_elements.add(EB_pk_i);
			pi_EB_elements.add(pi_EB_i);
		}

		final ElGamalMultiRecipientPublicKey EB_pk = new ElGamalMultiRecipientPublicKey(GroupVector.from(EB_pk_elements));

		final GroupVector<SchnorrProof, ZqGroup> pi_EB = GroupVector.from(pi_EB_elements);

		// Since we have 0-indexing in Java, the indexes 1-4 become indexes 0-3
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk_prime_vector_EB_pk = GroupVector.of(EL_pk_prime.get(0), EL_pk_prime.get(1),
				EL_pk_prime.get(2), EL_pk_prime.get(3), EB_pk);
		final ElGamalMultiRecipientPublicKey EL_pk = elGamal.combinePublicKeys(EL_pk_prime_vector_EB_pk);

		// Wipe the passwords after usage
		PW.forEach(PW_i -> Arrays.fill(PW_i.toHashableForm(), (byte) 0));
		input.electoralBoardMembersPasswords().forEach(PW_i -> Arrays.fill(PW_i, '0'));

		// Output.
		return new SetupTallyEBOutput(EL_pk, EB_pk, pi_EB);
	}
}
