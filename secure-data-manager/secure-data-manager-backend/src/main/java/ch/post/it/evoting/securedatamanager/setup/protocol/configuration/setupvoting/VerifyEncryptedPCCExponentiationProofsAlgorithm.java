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
public class VerifyEncryptedPCCExponentiationProofsAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyEncryptedPCCExponentiationProofsAlgorithm.class);

	private final ZeroKnowledgeProof zeroKnowledgeProof;

	public VerifyEncryptedPCCExponentiationProofsAlgorithm(final ZeroKnowledgeProof zeroKnowledgeProof) {
		this.zeroKnowledgeProof = zeroKnowledgeProof;
	}

	/**
	 * Verifies the partial Choice Return Codes' exponentiation proofs of a verification card ID.
	 *
	 * @param context               the {@link VerifyEncryptedExponentiationProofsContext}. Must be non-null.
	 * @param input                 the {@link VerifyEncryptedPCCExponentiationProofsInput}. Must be non-null.
	 * @param proofVerifiedCallback callback invoked after each individual exponentiation proof is verified. Must be non-null.
	 * @return true if the proofs are valid for all control components, false otherwise.
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyEncryptedPCCExponentiationProofs(final VerifyEncryptedExponentiationProofsContext context,
			final VerifyEncryptedPCCExponentiationProofsInput input, final Runnable proofVerifiedCallback) {
		checkNotNull(context);
		checkNotNull(input);
		checkNotNull(proofVerifiedCallback);

		// Cross-group check.
		checkArgument(context.encryptionGroup().equals(input.encryptedHashedPartialChoiceReturnCodes().getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = context.encryptionGroup();
		final String ee = context.electionEventId();
		final String vc_id = context.verificationCardId();
		final int n = context.numberOfVotingOptions();

		// Input.
		final ElGamalMultiRecipientCiphertext c_pCC_id = input.encryptedHashedPartialChoiceReturnCodes();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> K_CC_id = input.voterChoiceReturnCodeGenerationPublicKeys();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_expPCC_CC_id = input.exponentiatedEncryptedHashedPartialChoiceReturnCodes();
		final GroupVector<ExponentiationProof, ZqGroup> pi_expPCC_CC_id = input.proofsOfCorrectExponentiation();

		// Cross-size validation.
		checkArgument(c_pCC_id.size() == n, "The size of the exponentiated and encrypted, hashed partial "
				+ "Choice Return Codes must be equal to the number of voting options.");

		// Operation.
		final GroupVector<GqElement, GqGroup> g = Stream.concat(Stream.of(p_q_g.getGenerator()), c_pCC_id.stream())
				.collect(GroupVector.toGroupVector());

		return ControlComponentNode.ids().stream()
				// for j in [1, 4]
				.map(j -> {
					final ElGamalMultiRecipientPublicKey K_j_id = K_CC_id.get(j - 1); // due to zero-indexing
					final ElGamalMultiRecipientCiphertext c_expPCC_j_id = c_expPCC_CC_id.get(j - 1); // due to zero-indexing
					final GroupVector<GqElement, GqGroup> y = Stream.concat(K_j_id.getKeyElements().stream(), c_expPCC_j_id.stream())
							.collect(GroupVector.toGroupVector());

					final AuxiliaryInformation i_aux = AuxiliaryInformation.of(ee, vc_id, "GenEncLongCodeShares", integerToString(j));

					final ExponentiationProof pi_expPCC_j_id = pi_expPCC_CC_id.get(j - 1); // due to zero-indexing
					final boolean exponentiationVerif_j = zeroKnowledgeProof.verifyExponentiation(g, y, pi_expPCC_j_id, i_aux);
					proofVerifiedCallback.run();

					if (exponentiationVerif_j) {
						LOGGER.debug("The partial Choice Return Codes' exponentiation proof is valid. [j: {}, ee: {}, vc_id: {}]", j, ee, vc_id);
					} else {
						LOGGER.error("The partial Choice Return Codes' exponentiation proof is invalid. [j: {}, ee: {}, vc_id: {}]", j, ee,
								vc_id);
					}
					return exponentiationVerif_j;
				})
				.reduce(Boolean::logicalAnd)
				.orElse(Boolean.FALSE);
	}
}
