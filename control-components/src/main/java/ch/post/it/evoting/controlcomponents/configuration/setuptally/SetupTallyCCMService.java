/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setuptally;

import static ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair.genKeyPair;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the SetupTallyCCM<sub>j</sub> algorithm.
 */
@SuppressWarnings("java:S117")
@Service
public class SetupTallyCCMService {
	private static final int MU = VotingOptionsConstants.MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1;
	private static final String SETUP_TALLY_CCM = "SetupTallyCCM";

	private final RandomService randomService;
	private final ZeroKnowledgeProof zeroKnowledgeProofService;

	public SetupTallyCCMService(final RandomService randomService, final ZeroKnowledgeProof zeroKnowledgeProofService) {
		this.randomService = randomService;
		this.zeroKnowledgeProofService = zeroKnowledgeProofService;
	}

	/**
	 * Generates the CCM<sub>j</sub> election key pair (EL<sub>pk,j</sub>, EL<sub>sk,j</sub>).
	 *
	 * @param context the {@link SetupTallyCCMContext} containing necessary ids, keys and group. Non-null.
	 * @return the output of a elGamal multiRecipient keyPair and Schnoor proofs.
	 * @throws NullPointerException     if the provided context is null.
	 * @throws IllegalArgumentException if μ, the maximum number of write-ins + 1, is not strictly positive.
	 */
	public SetupTallyCCMOutput setupTallyCCM(final SetupTallyCCMContext context) {
		checkNotNull(context);
		checkArgument(MU > 0, "Mu must be strictly positive.");

		// Context
		final GqGroup group = context.getGqGroup();
		final String ee = context.getElectionEventId();
		final int j = context.getNodeId();

		// Operation.
		final ElGamalMultiRecipientKeyPair ccmjElectionKeyPair = genKeyPair(group, MU, randomService);

		final ElGamalMultiRecipientPrivateKey EL_sk_j = ccmjElectionKeyPair.getPrivateKey();
		final ElGamalMultiRecipientPublicKey EL_pk_j = ccmjElectionKeyPair.getPublicKey();
		final List<String> i_aux = Arrays.asList(ee, SETUP_TALLY_CCM, integerToString(j));

		final GroupVector<SchnorrProof, ZqGroup> schnorrProofs = IntStream.range(0, MU).mapToObj(i -> {
			final ZqElement EL_sk_j_i = EL_sk_j.get(i);
			final GqElement EL_pk_j_i = EL_pk_j.get(i);
			return zeroKnowledgeProofService.genSchnorrProof(EL_sk_j_i, EL_pk_j_i, i_aux);
		}).collect(toGroupVector());

		return new SetupTallyCCMOutput.Builder()
				.setSchnorrProofs(schnorrProofs)
				.setElGamalMultiRecipientKeyPair(ccmjElectionKeyPair)
				.build();
	}
}
