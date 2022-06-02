/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setuptally;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;

/**
 * Regroups the outputs of the SetupTallyEB algorithm. The outputs are :
 * <ul>
 * <li>EL<sub>pk</sub>, the election public key.</li>
 * <li>EB<sub>pk</sub>, the electoral board public key.</li>
 * </ul>
 */
public class SetupTallyEBOutput {

	private final ElGamalMultiRecipientPublicKey electionPublicKey;
	private final ElGamalMultiRecipientPublicKey electoralBoardPublicKey;

	/**
	 * Constructor for a SetupTallyEBOutput.
	 *
	 * @param electionPublicKey       EL<sub>pk</sub>, the election public key. Non-null.
	 * @param electoralBoardPublicKey EB<sub>pk</sub>, the electoral board public key. Non-null.
	 * @throws NullPointerException     if any of the input parameters is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the election public key has not the same size as the electoral board keys.</li>
	 *                                      <li>the election public key has not the same group as the electoral board keys.</li>
	 *                                  </ul>
	 */
	SetupTallyEBOutput(final ElGamalMultiRecipientPublicKey electionPublicKey, final ElGamalMultiRecipientPublicKey electoralBoardPublicKey) {
		checkNotNull(electionPublicKey);
		checkNotNull(electoralBoardPublicKey);
		checkArgument(electionPublicKey.size() == electoralBoardPublicKey.size(),
				"The election public key and the electoral board keys must be of same size.");
		checkArgument(electionPublicKey.getGroup().equals(electoralBoardPublicKey.getGroup()),
				"The election public key and the electoral board keys must have the same group.");

		this.electionPublicKey = electionPublicKey;
		this.electoralBoardPublicKey = electoralBoardPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey() {
		return this.electionPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey() {
		return this.electoralBoardPublicKey;
	}
}