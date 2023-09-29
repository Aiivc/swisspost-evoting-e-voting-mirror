/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetActualVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetEncodedVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetSemanticInformationAlgorithm;

/**
 * Implements the VerifyBallotCCR<sub>j</sub> algorithm.
 */
@Service
public class VerifyBallotCCRAlgorithm {

	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm;
	private final GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm;
	private final GetSemanticInformationAlgorithm getSemanticInformationAlgorithm;

	public VerifyBallotCCRAlgorithm(
			final ZeroKnowledgeProof zeroKnowledgeProof,
			final GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm,
			final GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm,
			final GetSemanticInformationAlgorithm getSemanticInformationAlgorithm) {
		this.zeroKnowledgeProof = checkNotNull(zeroKnowledgeProof);
		this.getEncodedVotingOptionsAlgorithm = checkNotNull(getEncodedVotingOptionsAlgorithm);
		this.getActualVotingOptionsAlgorithm = checkNotNull(getActualVotingOptionsAlgorithm);
		this.getSemanticInformationAlgorithm = checkNotNull(getSemanticInformationAlgorithm);
	}

	/**
	 * Checks the voting client's encrypted vote by verifying the zero-knowledge proofs.
	 * <p>
	 * By contract the context ids are verified prior to calling this method.
	 * </p>
	 *
	 * @param context the {@link VerifyBallotCCRContext} containing necessary ids and group.
	 * @param input   the {@link VerifyBallotCCRInput} containing all needed inputs. Non-null.
	 * @return {@code true} if the verification is successful, {@code false} otherwise.
	 * @throws NullPointerException     if any input parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The context and input do not have the same group.</li>
	 *                                      <li>The encrypted vote size is not equal to numberOfAllowedWriteInsPlusOne.</li>
	 *                                      <li>The encrypted partial Choice Return Codes size is not equal to numberOfSelectableVotingOptions.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyBallotCCR(final VerifyBallotCCRContext context, final VerifyBallotCCRInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Context.
		final GqGroup encryptionGroup = context.encryptionGroup();
		final String ee = context.electionEventId();
		final int psi = context.numberOfSelectableVotingOptions();
		final int delta_hat = context.numberOfAllowedWriteInsPlusOne();
		final PrimesMappingTable pTable = context.primesMappingTable();

		// Input.
		final String vc_id = input.getVerificationCardId();
		final ElGamalMultiRecipientCiphertext E1 = input.getEncryptedVote();
		final ElGamalMultiRecipientCiphertext E1_tilde = input.getExponentiatedEncryptedVote();
		final ElGamalMultiRecipientCiphertext E2 = input.getEncryptedPartialChoiceReturnCodes();
		final GqElement K_id = input.getVerificationCardPublicKey();
		final ElGamalMultiRecipientPublicKey EL_pk = input.getElectionPublicKey();
		final ElGamalMultiRecipientPublicKey pk_CCR = input.getChoiceReturnCodesEncryptionPublicKey();
		final ExponentiationProof pi_Exp = input.getExponentiationProof();
		final PlaintextEqualityProof pi_EqEnc = input.getPlaintextEqualityProof();

		// Cross group check.
		checkArgument(encryptionGroup.equals(K_id.getGroup()), "The context and input must have the same group.");

		// Cross size checks.
		checkArgument(E2.size() == psi,
				"The encrypted partial Choice Return Codes size must be equal to number of selectable voting options. [psi: %s]", psi);
		checkArgument(E1.size() == delta_hat,
				"The encrypted vote size must be equal to the number of allowed write-ins + 1. [delta_hat: %s]", delta_hat);

		// Require.
		// psi <= phi ensured by VerifyBallotCCRInput.
		// delta_hat <= delta ensured by VerifyBallotCCRInput.

		// Operation.
		final GqElement gamma_2 = E2.getGamma();
		final GqElement one_vector = GqElementFactory.fromValue(BigInteger.ONE, encryptionGroup);
		final GqElement Phi_2 = E2.getPhis().stream().reduce(one_vector, GqElement::multiply);
		final ElGamalMultiRecipientCiphertext E2_tilde = ElGamalMultiRecipientCiphertext.create(gamma_2, Collections.singletonList(Phi_2));

		final GqElement pk_CCR_tilde = pk_CCR.stream().sequential().limit(psi).reduce(one_vector, GqElement::multiply);

		final List<String> i_aux = Streams.concat(
				Stream.of("CreateVote"),
				Stream.of(ee, vc_id),
				EL_pk.stream().map(EL_pk_i -> integerToString(EL_pk_i.getValue())),
				E1.getPhis().stream().map(Phi_1_i -> integerToString(Phi_1_i.getValue())),
				Stream.of("EncodedVotingOptions"),
				getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(pTable, List.of()).stream()
						.map(p_i_tilde -> integerToString(p_i_tilde.getValue())),
				Stream.of("ActualVotingOptions"),
				getActualVotingOptionsAlgorithm.getActualVotingOptions(pTable, GroupVector.of()).stream(),
				Stream.of("SemanticInformation"),
				getSemanticInformationAlgorithm.getSemanticInformation(pTable).stream()
		).toList();

		final GqElement g = encryptionGroup.getGenerator();
		final GqElement gamma_1 = E1.getGamma();
		final GqElement Phi_1_0 = E1.get(0);
		final GroupVector<GqElement, GqGroup> bases = GroupVector.of(g, gamma_1, Phi_1_0);

		final GqElement gamma_1_k_id = E1_tilde.getGamma();
		final GqElement Phi_1_0_k_id = E1_tilde.get(0);
		final GroupVector<GqElement, GqGroup> exponentiations = GroupVector.of(K_id, gamma_1_k_id, Phi_1_0_k_id);
		final boolean verifExp = zeroKnowledgeProof.verifyExponentiation(bases, exponentiations, pi_Exp, i_aux);

		final boolean verifEqEnc = zeroKnowledgeProof.verifyPlaintextEquality(E1_tilde, E2_tilde, EL_pk.get(0), pk_CCR_tilde, pi_EqEnc, i_aux);

		return verifExp && verifEqEnc;
	}
}
