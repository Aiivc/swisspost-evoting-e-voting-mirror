/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxEntity;
import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the DecryptPCC<sub>j</sub> algorithm.
 */
@Service
public class DecryptPCCAlgorithm {

	private final int nodeID;
	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final VerificationCardSetService verificationCardSetService;
	private final BallotBoxService ballotBoxService;

	public DecryptPCCAlgorithm(
			@Value("${nodeID}")
			final int nodeID,
			final ZeroKnowledgeProof zeroKnowledgeProof,
			final VerificationCardSetService verificationCardSetService,
			final BallotBoxService ballotBoxService) {
		this.nodeID = nodeID;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.verificationCardSetService = verificationCardSetService;
		this.ballotBoxService = ballotBoxService;
	}

	/**
	 * Decrypts the partial Choice Return Codes.
	 *
	 * @param context the {@link ReturnCodesNodeContext} containing necessary ids and group. Non-null.
	 * @param input   the {@link DecryptPCCInput} containing all needed inputs. Non-null.
	 * @return the decrypted partial choice return codes.
	 * @throws NullPointerException     if any of the parameters is null.
	 * @throws IllegalStateException    if the verification of the other control component's exponentiation proof failed.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the context's encryption group is different from the input's group.</li>
	 *                                      <li>the size of the encrypted vote is different from delta_hat.</li>
	 *                                      <li>the size of the input's encrypted partial choice return codes is different from psi.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public GroupVector<GqElement, GqGroup> decryptPCC(final ReturnCodesNodeContext context, final DecryptPCCInput input) {
		checkNotNull(context);
		checkNotNull(input);
		checkArgument(context.encryptionGroup().equals(input.getGroup()), "The context and input must have the same group.");

		// Context.
		final GqGroup encryptionGroup = context.encryptionGroup();
		final int j = nodeID;
		final List<Integer> j_hat = getOtherCcrIndexes(j);
		final String ee = context.electionEventId();
		final String vcs = context.verificationCardSetId();
		final int psi = getPsi(vcs);
		final int delta_hat = getDeltaHat(vcs);

		// Input.
		final String vc_id = input.getVerificationCardId();
		final GroupVector<GqElement, GqGroup> d_j = input.getExponentiatedGammaElements();
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> d_j_hat = input.getOtherCcrExponentiatedGammaElements();
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_decPCC_j_hat = input.getOtherCcrExponentiationProofs();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCR_j_hat = input.getOtherCcrChoiceReturnCodesEncryptionKeys();
		final ElGamalMultiRecipientCiphertext E1 = input.getEncryptedVote();
		final ElGamalMultiRecipientCiphertext E1_tilde = input.getExponentiatedEncryptedVote();
		final ElGamalMultiRecipientCiphertext E2 = input.getEncryptedPartialChoiceReturnCodes();

		// Cross size checks.
		checkArgument(E1.size() == delta_hat, "The encrypted vote size must be equal to delta_hat. [delta_hat: %s]", delta_hat);
		checkArgument(E2.size() == psi, "The encrypted partial Choice Return Codes size must be equal to psi. [psi: %s]", psi);

		// Requires.
		// delta_hat <= psi <= phi is ensured by DecryptPCCInput.

		// Operations.
		for (int index = 0; index < j_hat.size(); index++) {
			// The For-loop is equivalent to the system specification's k ∈ j_hat. However, since we have 0-indexing in Java, the above implementation
			// is more convenient to work with. The For-loop works in the following way: if the control component's nodeID is 3, we loop over the
			// elements 1, 2, and 4.
			final int k = j_hat.get(index);

			final GqElement gamma_1_k_id = E1_tilde.getGamma();
			final GqElement Phi_1_0_k_id = E1_tilde.get(0);
			final GqElement gamma_1 = E1.getGamma();
			final List<String> i_aux = Streams.concat(
					Stream.of("PartialDecryptPCC", ee, vc_id),
					E2.getPhis().stream().map(Phi_2_k -> integerToString(Phi_2_k.getValue())),
					Stream.of(integerToString(gamma_1_k_id.getValue()), integerToString(Phi_1_0_k_id.getValue()),
							integerToString(gamma_1.getValue())),
					E1.getPhis().stream().map(Phi_1_k -> integerToString(Phi_1_k.getValue())),
					Stream.of(integerToString(BigInteger.valueOf(k)))
			).toList();

			final ElGamalMultiRecipientPublicKey pk_CCR_k = pk_CCR_j_hat.get(index);

			final GroupVector<GqElement, GqGroup> d_k = d_j_hat.get(index);

			final GroupVector<ExponentiationProof, ZqGroup> pi_decPCC_k = pi_decPCC_j_hat.get(index);

			final GqElement g = encryptionGroup.getGenerator();
			final GqElement gamma_2 = E2.getGamma();
			if (IntStream.range(0, psi).parallel().anyMatch(i ->
					!zeroKnowledgeProof.verifyExponentiation(GroupVector.of(g, gamma_2), GroupVector.of(pk_CCR_k.get(i), d_k.get(i)),
							pi_decPCC_k.get(i), i_aux))) {
				throw new IllegalStateException(
						String.format("The verification of the other control component's exponentiation proof failed [control component: %d]", k));
			}
		}

		final GroupVector<GqElement, GqGroup> d = IntStream.range(0, psi)
				.mapToObj(i -> d_j.get(i).multiply(d_j_hat.get(0).get(i)).multiply(d_j_hat.get(1).get(i)).multiply(d_j_hat.get(2).get(i)))
				.collect(GroupVector.toGroupVector());

		final GroupVector<GqElement, GqGroup> Phi_2 = E2.getPhis();
		return IntStream.range(0, psi)
				.mapToObj(i -> Phi_2.get(i).multiply(d.get(i).invert()))
				.collect(GroupVector.toGroupVector());
	}

	/**
	 * Returns a list containing the indexes of the other control components.
	 *
	 * @param j the index of this control component.
	 * @return a list with indexes 1 to 4 not containing j.
	 */
	private List<Integer> getOtherCcrIndexes(final int j) {
		return IntStream.rangeClosed(1, 4)
				.boxed()
				.filter(i -> !i.equals(j))
				.toList();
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
