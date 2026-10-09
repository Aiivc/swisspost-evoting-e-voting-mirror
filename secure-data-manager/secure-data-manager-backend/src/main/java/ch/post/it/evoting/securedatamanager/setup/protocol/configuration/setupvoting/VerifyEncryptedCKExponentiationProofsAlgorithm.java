/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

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

@Service
@ConditionalOnProperty("role.isSetup")
public class VerifyEncryptedCKExponentiationProofsAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyEncryptedCKExponentiationProofsAlgorithm.class);

	private final ZeroKnowledgeProof zeroKnowledgeProof;

	public VerifyEncryptedCKExponentiationProofsAlgorithm(final ZeroKnowledgeProof zeroKnowledgeProof) {
		this.zeroKnowledgeProof = zeroKnowledgeProof;
	}

	/**
	 * Verifies the Confirmation Key's exponentiation proofs of a verification card ID.
	 *
	 * @param context the {@link VerifyEncryptedExponentiationProofsContext}. Must be non-null.
	 * @param input   the {@link VerifyEncryptedCKExponentiationProofsInput}. Must be non-null.
	 * @param proofVerifiedCallback callback invoked after each individual exponentiation proof is verified. Must be non-null.
	 * @return true if the proofs are valid for all control components, false otherwise.
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyEncryptedCKExponentiationProofs(final VerifyEncryptedExponentiationProofsContext context,
			final VerifyEncryptedCKExponentiationProofsInput input, final Runnable proofVerifiedCallback) {
		checkNotNull(context);
		checkNotNull(input);
		checkNotNull(proofVerifiedCallback);

		// Cross-group check.
		checkArgument(context.encryptionGroup().equals(input.encryptedHashedConfirmationKey().getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = context.encryptionGroup();
		final String ee = context.electionEventId();
		final String vc_id = context.verificationCardId();

		// Input.
		final ElGamalMultiRecipientCiphertext c_ck_id = input.encryptedHashedConfirmationKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> Kc_CC_id = input.voterVoteCastReturnCodeGenerationPublicKeys();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_expCK_CC_id = input.exponentiatedEncryptedHashedConfirmationKey();
		final GroupVector<ExponentiationProof, ZqGroup> pi_expCK_CC_id = input.proofsOfCorrectExponentiation();

		// Operation.
		final GroupVector<GqElement, GqGroup> g = Stream.concat(Stream.of(p_q_g.getGenerator()), c_ck_id.stream())
				.collect(GroupVector.toGroupVector());

		return ControlComponentNode.ids().stream()
				// for j in [1, 4]
				.map(j -> {
					final ElGamalMultiRecipientPublicKey Kc_j_id = Kc_CC_id.get(j - 1); // due to zero-indexing
					final ElGamalMultiRecipientCiphertext c_expCK_j_id = c_expCK_CC_id.get(j - 1); // due to zero-indexing
					final GroupVector<GqElement, GqGroup> y = Stream.concat(Kc_j_id.getKeyElements().stream(), c_expCK_j_id.stream())
							.collect(GroupVector.toGroupVector());

					final AuxiliaryInformation i_aux = AuxiliaryInformation.of(ee, vc_id, "GenEncLongCodeShares", integerToString(j));

					final ExponentiationProof pi_expCK_j_id = pi_expCK_CC_id.get(j - 1); // due to zero-indexing
					final boolean exponentiationVerif_j = zeroKnowledgeProof.verifyExponentiation(g, y, pi_expCK_j_id, i_aux);
					proofVerifiedCallback.run();

					if (exponentiationVerif_j) {
						LOGGER.debug("The Confirmation Key's exponentiation proof is valid. [ee: {}, j: {}, vc_id: {}]", ee, j, vc_id);
					} else {
						LOGGER.error("The Confirmation Key's exponentiation proof is invalid. [ee: {}, j: {}, vc_id: {}]", ee, j, vc_id);
					}
					return exponentiationVerif_j;
				})
				.reduce(Boolean::logicalAnd)
				.orElse(Boolean.FALSE);
	}
}
