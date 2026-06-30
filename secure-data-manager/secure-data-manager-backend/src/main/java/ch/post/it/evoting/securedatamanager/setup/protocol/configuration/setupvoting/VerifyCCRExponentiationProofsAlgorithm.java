/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Implements the VerifyCCRExponentiationProofs algorithm.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class VerifyCCRExponentiationProofsAlgorithm {

	private final VerifyEncryptedPCCExponentiationProofsAlgorithm verifyEncryptedPCCExponentiationProofsAlgorithm;
	private final VerifyEncryptedCKExponentiationProofsAlgorithm verifyEncryptedCKExponentiationProofsAlgorithm;

	public VerifyCCRExponentiationProofsAlgorithm(
			final VerifyEncryptedPCCExponentiationProofsAlgorithm verifyEncryptedPCCExponentiationProofsAlgorithm,
			final VerifyEncryptedCKExponentiationProofsAlgorithm verifyEncryptedCKExponentiationProofsAlgorithm) {
		this.verifyEncryptedPCCExponentiationProofsAlgorithm = verifyEncryptedPCCExponentiationProofsAlgorithm;
		this.verifyEncryptedCKExponentiationProofsAlgorithm = verifyEncryptedCKExponentiationProofsAlgorithm;
	}

	/**
	 * Verifies the control components' exponentiation proofs.
	 *
	 * @param context the {@link VerifyCCRExponentiationProofsContext}. Must be non-null.
	 * @param input   the {@link VerifyCCRExponentiationProofsInput} containing all needed inputs. Must be non-null.
	 * @param proofVerifiedCallback callback invoked after each individual exponentiation proof is verified. Must be non-null.
	 * @return {@code true} if all proofs verify successfully, {@code false} otherwise.
	 * @throws NullPointerException     if the context, input, or callback is null.
	 * @throws IllegalArgumentException if the context and input do not have the same encryption group.
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyCCRExponentiationProofs(final VerifyCCRExponentiationProofsContext context,
			final VerifyCCRExponentiationProofsInput input, final Runnable proofVerifiedCallback) {
		checkNotNull(context);
		checkNotNull(input);
		checkNotNull(proofVerifiedCallback);

		// Cross-group check.
		checkArgument(context.getEncryptionGroup().equals(input.getExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors().getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = context.getEncryptionGroup();
		final String ee = context.getElectionEventId();
		final ImmutableList<String> vc = context.getVerificationCardIds();
		final int n = context.getNumberOfVotingOptions();
		final int N_E = vc.size();

		// Input.
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pCC = input.getEncryptedHashedPartialChoiceReturnCodes();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_ck = input.getEncryptedHashedConfirmationKeys();
		final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> K = input.getVoterChoiceReturnCodeGenerationPublicKeysVectors();
		final GroupVector<GroupVector<ElGamalMultiRecipientPublicKey, GqGroup>, GqGroup> Kc = input.getVoterVoteCastReturnCodeGenerationPublicKeysVectors();
		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> C_expPCC = input.getExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors();
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_expPCC = input.getProofsOfCorrectPartialChoiceReturnCodesExponentiation();
		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> C_expCK = input.getExponentiatedEncryptedHashedConfirmationKeysVectors();
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_expCK = input.getProofsOfCorrectConfirmationKeysExponentiation();

		// Cross-checks.
		checkArgument(C_expPCC.getFirst().getElementSize() == n,
				"The size of each ciphertext in C_expPCC must be equal to the number of voting options.");
		checkArgument(C_expPCC.getElementSize() == N_E,
				"The number of rows of the matrices C_expPCC and C_expCK must be equal to the number of eligible voters.");

		// Operation.
		return ControlComponentNode.ids().stream()
				// for j in [1, 4]
				.allMatch(j -> {
					final VerifyEncryptedExponentiationProofsContext contextJ = new VerifyEncryptedExponentiationProofsContext(p_q_g, j, ee, vc, n);

					final VerifyEncryptedPCCExponentiationProofsInput inputPccJ = new VerifyEncryptedPCCExponentiationProofsInput(c_pCC, K.get(j - 1),
							C_expPCC.get(j - 1), pi_expPCC.get(j - 1)); // Due to zero-indexing.
					final boolean piExpPccVerif_j = verifyEncryptedPCCExponentiationProofsAlgorithm.verifyEncryptedPCCExponentiationProofs(contextJ,
							inputPccJ, proofVerifiedCallback);

					final VerifyEncryptedCKExponentiationProofsInput inputCkJ = new VerifyEncryptedCKExponentiationProofsInput(c_ck, Kc.get(j - 1),
							C_expCK.get(j - 1), pi_expCK.get(j - 1)); // Due to zero-indexing.
					final boolean piExpCkVerif_j = verifyEncryptedCKExponentiationProofsAlgorithm.verifyEncryptedCKExponentiationProofs(contextJ,
							inputCkJ, proofVerifiedCallback);

					return piExpPccVerif_j && piExpCkVerif_j;
				});
	}
}
