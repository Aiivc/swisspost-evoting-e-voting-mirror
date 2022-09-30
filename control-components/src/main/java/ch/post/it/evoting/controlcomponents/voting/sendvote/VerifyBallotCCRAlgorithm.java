/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxEntity;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the VerifyBallotCCR_j algorithm.
 */
@Service
public class VerifyBallotCCRAlgorithm {

	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final VerificationCardSetService verificationCardSetService;
	private final BallotBoxService ballotBoxService;

	public VerifyBallotCCRAlgorithm(
			final ZeroKnowledgeProof zeroKnowledgeProof,
			final VerificationCardSetService verificationCardSetService,
			final BallotBoxService ballotBoxService) {
		this.zeroKnowledgeProof = checkNotNull(zeroKnowledgeProof);
		this.verificationCardSetService = verificationCardSetService;
		this.ballotBoxService = ballotBoxService;
	}

	/**
	 * Checks the voting client's encrypted vote by verifying the zero-knowledge proofs.
	 *
	 * @param context the {@link ReturnCodesNodeContext} containing necessary ids and group.
	 * @param input   the {@link VerifyBallotCCRInput} containing all needed inputs. Non-null.
	 * @return {@code true} if the verification is successful, {@code false} otherwise.
	 * @throws NullPointerException     if any input parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The context and input do not have the same group.</li>
	 *                                      <li>The encrypted vote size is not equal to delta_hat.</li>
	 *                                      <li>The encrypted partial Choice Return Codes size is not equal to psi.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyBallotCCR(final VerifyBallotCCRContext context, final VerifyBallotCCRInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross group check.
		checkArgument(context.getEncryptionGroup().equals(input.getGroup()), "The context and input must have the same group.");

		// Context.
		final GqGroup encryptionGroup = context.getEncryptionGroup();
		final String ee = context.electionEventId();
		final String vcs = context.verificationCardSetId();
		final int psi = getPsi(vcs);
		final int delta_hat = getDeltaHat(vcs);
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = context.primesMappingTable().getPTable();
		final List<String> v_tilde = pTable.stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.toList();
		final GroupVector<PrimeGqElement, GqGroup> p_tilde = pTable.stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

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

		// Cross size checks.
		checkArgument(E1.size() == delta_hat, "The encrypted vote size must be equal to delta_hat. [delta_hat: %s]", delta_hat);
		checkArgument(E2.size() == psi, "The encrypted partial Choice Return Codes size must be equal to psi. [psi: %s]", psi);

		// Requires.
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
				p_tilde.stream().map(p_tilde_i -> integerToString(p_tilde_i.getValue())),
				Stream.of("VotingOptions"),
				v_tilde.stream()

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

	private int getPsi(final String verificationCardSetId) {
		final VerificationCardSetEntity verificationCardSet = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		return verificationCardSet.getCombinedCorrectnessInformation().getTotalNumberOfSelections();
	}

	private int getDeltaHat(final String verificationCardSetId) {
		final VerificationCardSetEntity verificationCardSet = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		final BallotBoxEntity ballotBox = ballotBoxService.getBallotBox(verificationCardSet);
		return ballotBox.getNumberOfWriteInsPlusOne();
	}
}
