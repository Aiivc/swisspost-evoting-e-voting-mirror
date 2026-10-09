/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Regroups the input values needed by the VerifyEncryptedCKExponentiationProofs algorithm for a single voter.
 * <ul>
 *     <li>c<sub>ck,id</sub>, the encrypted, hashed Confirmation Key of the voter. Non-null.</li>
 *     <li>Kc<sub>CC,id</sub>, the control components' Voter Vote Cast Return Code Generation public keys. Non-null.</li>
 *     <li>c<sub>expCK,CC,id</sub>, the control components' exponentiated, encrypted, hashed Confirmation Key. Non-null.</li>
 *     <li>&pi;<sub>expCK,CC,id</sub>, the control components' proofs of correct exponentiation. Non-null.</li>
 * </ul>
 */
public record VerifyEncryptedCKExponentiationProofsInput(ElGamalMultiRecipientCiphertext encryptedHashedConfirmationKey,
														 GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterVoteCastReturnCodeGenerationPublicKeys,
														 GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedConfirmationKey,
														 GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation) {

	public VerifyEncryptedCKExponentiationProofsInput(final ElGamalMultiRecipientCiphertext encryptedHashedConfirmationKey,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> voterVoteCastReturnCodeGenerationPublicKeys,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedHashedConfirmationKey,
			final GroupVector<ExponentiationProof, ZqGroup> proofsOfCorrectExponentiation) {
		this.encryptedHashedConfirmationKey = checkNotNull(encryptedHashedConfirmationKey);
		this.voterVoteCastReturnCodeGenerationPublicKeys = checkNotNull(voterVoteCastReturnCodeGenerationPublicKeys);
		this.exponentiatedEncryptedHashedConfirmationKey = checkNotNull(exponentiatedEncryptedHashedConfirmationKey);
		this.proofsOfCorrectExponentiation = checkNotNull(proofsOfCorrectExponentiation);

		// Cross-group checks.
		checkArgument(Stream.of(encryptedHashedConfirmationKey.getGroup(), voterVoteCastReturnCodeGenerationPublicKeys.getGroup(),
						exponentiatedEncryptedHashedConfirmationKey.getGroup()).distinct().count() == 1,
				"All input elements must have the same encryption group.");
		checkArgument(proofsOfCorrectExponentiation.getGroup().hasSameOrderAs(encryptedHashedConfirmationKey.getGroup()),
				"The group of the proofs of correct exponentiation must have the same order as the input's encryption group.");

		// Size checks. The control components' inputs are vectors indexed by the CCR index j in [1, 4].
		checkArgument(Stream.of(voterVoteCastReturnCodeGenerationPublicKeys.size(), exponentiatedEncryptedHashedConfirmationKey.size(),
								proofsOfCorrectExponentiation.size())
						.distinct()
						.count() == 1,
				"All input elements must have the same size.");
		checkArgument(voterVoteCastReturnCodeGenerationPublicKeys.size() == ControlComponentNode.numberOfIds(),
				"The size of each input element must be equal to the number of control components. [expected: %s, actual: %s]",
				ControlComponentNode.numberOfIds(), voterVoteCastReturnCodeGenerationPublicKeys.size());

		checkArgument(exponentiatedEncryptedHashedConfirmationKey.getElementSize() == encryptedHashedConfirmationKey.size(),
				"The exponentiated, encrypted, hashed Confirmation Key must have the same size as the encrypted, hashed Confirmation Key.");
		checkArgument(encryptedHashedConfirmationKey.size() == 1,
				"The encrypted, hashed Confirmation Key and the exponentiated, encrypted, hashed Confirmation Key must have one gamma and one phi.");

		checkArgument(voterVoteCastReturnCodeGenerationPublicKeys.getElementSize() == 1,
				"The Voter Vote Cast Return Code Generation public keys must have 1 element.");
	}
}
