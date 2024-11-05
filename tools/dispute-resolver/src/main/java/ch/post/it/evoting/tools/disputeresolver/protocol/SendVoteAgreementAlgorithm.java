/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.AuxiliaryInformation;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetHashContextAlgorithm;

@Service
public class SendVoteAgreementAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(SendVoteAgreementAlgorithm.class);

	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final GetHashContextAlgorithm getHashContextAlgorithm;

	public SendVoteAgreementAlgorithm(final ZeroKnowledgeProof zeroKnowledgeProof, final GetHashContextAlgorithm getHashContextAlgorithm) {
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.getHashContextAlgorithm = getHashContextAlgorithm;
	}

	/**
	 * Resolves an inconsistent view of a contested verification card ID.
	 *
	 * @param context the {@link SendVoteAgreementContext}. Must be non-null.
	 * @param input   the {@link SendVoteAgreementInput}. Must be non-null.
	 * @return true if the encrypted vote should be part of the tally (if it was confirmed), false otherwise.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if &psi; > &psi;<sub>max</sub> and/or &delta; > &delta;<sub>max</sub>.
	 */
	@SuppressWarnings("java:S117")
	public boolean sendVoteAgreement(final SendVoteAgreementContext context, final SendVoteAgreementInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(context.getEncryptionGroup().equals(input.getEncryptedVote().getGroup()),
				"The context and input must have the same group.");

		// Context.
		final GqGroup p_q_g = context.getEncryptionGroup();
		final String ee = context.getElectionEventId();
		final String vcs = context.getVerificationCardSetId();
		final String vc_id = context.getVerificationCardId();
		final PrimesMappingTable pTable = context.getPrimesMappingTable();
		final ElGamalMultiRecipientPublicKey EL_pk = context.getElectionPublicKey();
		final ElGamalMultiRecipientPublicKey pk_CCR = context.getChoiceReturnCodesEncryptionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCR_vector = context.getCcrChoiceReturnCodesEncryptionKeys();

		// Input.
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> d = input.getCcrExponentiatedGammaElements();
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_decPCC = input.getCcrExponentiationProofs();
		final ElGamalMultiRecipientCiphertext E1 = input.getEncryptedVote();
		final ElGamalMultiRecipientCiphertext E1_tilde = input.getExponentiatedEncryptedVote();
		final ElGamalMultiRecipientCiphertext E2 = input.getEncryptedPartialChoiceReturnCodes();

		// Cross-checks.
		final int psi = d.getElementSize();
		final int psi_max = pk_CCR.size();
		checkArgument(psi <= psi_max,
				"The size of each CCR's exponentiated gamma elements must be smaller or equal to the size of the Choice Return Codes encryption public key. [psi: %s, psi_max: %s]",
				psi, psi_max);
		final int delta = E1.size();
		final int delta_max = EL_pk.size();
		checkArgument(delta <= delta_max,
				"The size of the encrypted vote must be smaller or equal to the size of the election public key. [delta: %s, delta_max: %s]",
				delta, delta_max);

		// Operation.
		return IntStream.range(0, ControlComponentNode.ids().size())
				.parallel()
				.mapToObj(j -> {
					// The For-loop is equivalent to the system specification's j ∈ [1, 4]. However, since we have zero-indexing in Java, the above
					// implementation is more convenient to work with.

					final GqElement gamma_1_k_id = E1_tilde.getGamma();
					final GqElement Phi_1_0_k_id = E1_tilde.get(0);
					final GqElement gamma_1 = E1.getGamma();
					final GqElement gamma_2 = E2.getGamma();
					final AuxiliaryInformation i_aux = AuxiliaryInformation.from(Streams.concat(
							Stream.of("PartialDecryptPCC", vc_id, getHashContextAlgorithm.getHashContext(p_q_g, ee, vcs, pTable, EL_pk, pk_CCR)),
							Stream.of(integerToString(gamma_1.getValue())), E1.getPhis().stream().map(Phi_1_k -> integerToString(Phi_1_k.getValue())),
							Stream.of(integerToString(gamma_1_k_id.getValue()), integerToString(Phi_1_0_k_id.getValue())),
							Stream.of(integerToString(gamma_2.getValue())), E2.getPhis().stream().map(Phi_2_k -> integerToString(Phi_2_k.getValue())),
							Stream.of(integerToString(BigInteger.valueOf((long) j + 1))) // due to zero-indexing.
					).collect(toImmutableList()));

					final ElGamalMultiRecipientPublicKey pk_CCR_j = pk_CCR_vector.get(j);

					final GroupVector<GqElement, GqGroup> d_j = d.get(j);

					final GroupVector<ExponentiationProof, ZqGroup> pi_decPCC_j = pi_decPCC.get(j);

					final GqElement g = p_q_g.getGenerator();
					return IntStream.range(0, psi).parallel().allMatch(i -> {
								final boolean ExpVerif_j_i = zeroKnowledgeProof.verifyExponentiation(GroupVector.of(g, gamma_2),
										GroupVector.of(pk_CCR_j.get(i), d_j.get(i)), pi_decPCC_j.get(i), i_aux);
								if (!ExpVerif_j_i) {
									LOGGER.error("The verification of the control component's exponentiation proof failed. [j: {}, i: {}]", j, i);
								}
								return ExpVerif_j_i;
							}
					);
				}).reduce(Boolean.TRUE, Boolean::logicalAnd);
	}
}
