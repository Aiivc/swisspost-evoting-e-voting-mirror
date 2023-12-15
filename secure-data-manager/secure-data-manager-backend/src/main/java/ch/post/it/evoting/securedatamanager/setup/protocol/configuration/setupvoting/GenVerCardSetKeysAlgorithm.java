/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsContext;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsInput;

/**
 * Implements the GenVerCardSetKeys algorithm.
 */
@Service
public class GenVerCardSetKeysAlgorithm {

	private final ElGamal elGamal;
	private final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm;

	public GenVerCardSetKeysAlgorithm(
			final ElGamal elGamal,
			final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm) {
		this.elGamal = elGamal;
		this.verifyCCSchnorrProofsAlgorithm = verifyCCSchnorrProofsAlgorithm;
	}

	/**
	 * Generates the verification card set keys by combining the CCR<sub>j</sub> Choice Return Codes encryption public keys pk<sub>CCR_j</sub>. Also
	 * verifies the Schnorr proofs associated to each CCR<sub>j</sub> public key.
	 *
	 * @param encryptionGroup                           the encryption group. Must be non-null.
	 * @param electionEventId                           the current election event id. Must be valid and non-null.
	 * @param ccrjChoiceReturnCodesEncryptionPublicKeys the Choice Return Codes encryption public keys (pk<sub>CCR_1</sub>, pk<sub>CCR_2</sub>,
	 *                                                  pk<sub>CCR_3</sub>, pk<sub>CCR_4</sub>) as a {@link GroupVector}. Must be non-null.
	 * @param ccrjSchnorrProofs                         the Schnorr proofs, (&pi;<sub>pkCCR_1</sub>, &pi;<sub>pkCCR_2</sub>, &pi;<sub>pkCCR_3</sub>,
	 *                                                  &pi;<sub>pkCCR_4</sub>) corresponding to the
	 *                                                  {@code ccrjChoiceReturnCodesEncryptionPublicKeys}. Must be non-null.
	 * @throws NullPointerException     if any input is null.
	 * @throws IllegalArgumentException if
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the context and input do not have the same encryption group.</li>
	 *                                      <li>there is not the expected number of CCR_j Choice Return Codes encryption public keys.</li>
	 *                                      <li>there is not the expected number of CCR_j Schnorr proofs.</li>
	 *                                      <li>the CCR_j Choice Return Codes encryption public keys don't have the expected element size.</li>
	 *                                      <li>the CCR_j Schnorr proofs don't have the expected element size.</li>
	 *                                      <li>the CCR_j Choice Return Codes encryption public keys and Schnorr proofs have a different group.</li>
	 *                                  </ul>
	 * @throws IllegalStateException    if the CCRj Schnorr proofs are invalid.
	 */
	@SuppressWarnings("java:S117")
	public ElGamalMultiRecipientPublicKey genVerCardSetKeys(final GqGroup encryptionGroup, final String electionEventId,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrjChoiceReturnCodesEncryptionPublicKeys,
			final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccrjSchnorrProofs) {
		// Context.
		final GqGroup group = checkNotNull(encryptionGroup);
		final String ee = validateUUID(electionEventId);
		final int phi = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;

		// Input.
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCR = checkNotNull(ccrjChoiceReturnCodesEncryptionPublicKeys);
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_pkCCR = checkNotNull(ccrjSchnorrProofs);

		// Cross-checks.
		checkArgument(pk_CCR.getGroup().equals(group), "The context and input do not have the same encryption group.");
		checkArgument(pk_CCR.getGroup().hasSameOrderAs(pi_pkCCR.getGroup()),
				"The CCRj election public keys and the Schnorr proofs must have the same group order.");
		checkArgument(pk_CCR.size() == pi_pkCCR.size(),
				"There must be as many Schnorr proofs as CCRj election public keys.");
		checkArgument(pk_CCR.size() == NODE_IDS.size(), "There must be exactly 4 CCR election public keys.");
		checkArgument(pk_CCR.getElementSize() == phi && pi_pkCCR.getElementSize() == phi,
				"The size of the CCRj Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.");

		// Operation.
		final VerifyCCSchnorrProofsContext verifyCCSchnorrProofsContext = new VerifyCCSchnorrProofsContext(group, ee, NODE_IDS.size(), phi);
		final VerifyCCSchnorrProofsInput verifyCCSchnorrProofsInput = new VerifyCCSchnorrProofsInput(pk_CCR, pi_pkCCR, "GenKeysCCR");
		final boolean verifSch = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyCCSchnorrProofsContext, verifyCCSchnorrProofsInput);

		checkState(verifSch, "The CCRj Schnorr proofs are invalid");

		return elGamal.combinePublicKeys(pk_CCR);
	}

}
