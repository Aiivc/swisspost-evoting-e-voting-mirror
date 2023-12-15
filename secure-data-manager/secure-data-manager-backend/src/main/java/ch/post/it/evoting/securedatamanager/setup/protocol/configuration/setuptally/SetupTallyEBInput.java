/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setuptally;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.validations.PasswordValidation;

/**
 * Regroups the inputs needed by the SetupTallyEB algorithm. The inputs are :
 * <ul>
 * <li>(EL<sub>pk,1</sub>, EL<sub>pk,2</sub>, EL<sub>pk,3</sub>, EL<sub>pk,4</sub>), the CCM election public keys.</li>
 * <li>(π<sub>ELpk,1</sub>, π<sub>ELpk,2</sub>, π<sub>ELpk,3</sub>, π<sub>ELpk,4</sub>), the Schnorr proofs.</li>
 * <li>δ - 1, the maximum number of write-ins in all verification card sets.</li>
 * <li>(PW<sub>0</sub>, ... , PW<sub>k-1</sub>), the passwords of k electoral board members.</li>
 * </ul>
 */
public record SetupTallyEBInput(GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmjElectionPublicKeys,
								GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccmjSchnorrProofs,
								int maxWriteInsInAllVerificationCardSets,
								List<char[]> electoralBoardMembersPasswords) {

	/**
	 * Constructor for a SetupTallyEBInput.
	 *
	 * @param ccmjElectionPublicKeys               (EL<sub>pk,1</sub>, EL<sub>pk,2</sub>, EL<sub>pk,3</sub>, EL<sub>pk,4</sub>), the CCM election
	 *                                             public keys as a {@link GroupVector}. Non-null.
	 * @param ccmjSchnorrProofs                    π<sub>EL<sub>pk, j</sub></sub> , the schnorr proofs as a {@link GroupVector}. Non-null.
	 * @param maxWriteInsInAllVerificationCardSets δ - 1, the maximum number of write-ins in all verification card sets. Non-negative.
	 * @param electoralBoardMembersPasswords       (PW<sub>0</sub>, ... , PW<sub>k-1</sub>), the passwords of k electoral board members. Non-null.
	 *                                             Each password must be at least 12 characters long, must contain at least one upper case letter, one
	 *                                             lower case letter, one special character and one digit.
	 * @throws NullPointerException     if any of the input parameters is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>there are not exactly 4 Control Component public keys.</li>
	 *                                      <li>the Control Component public keys do not contain the expected node ids.</li>
	 *                                      <li>δ - 1 is strictly negative.</li>
	 *                                      <li>k is strictly smaller than 2.</li>
	 *                                      <li>the passwords do not fulfill the policy.</li>
	 *                                  </ul>
	 */
	public SetupTallyEBInput {
		checkNotNull(ccmjElectionPublicKeys);
		checkNotNull(ccmjSchnorrProofs);
		checkArgument(ccmjElectionPublicKeys.getGroup().hasSameOrderAs(ccmjSchnorrProofs.getGroup()),
				"The CCMj election public keys and the Schnorr proofs must have the same group order.");
		checkArgument(ccmjElectionPublicKeys.size() == ccmjSchnorrProofs.size(),
				"There must be as many Schnorr proofs as CCMj election public keys.");
		checkArgument(ccmjElectionPublicKeys.size() == NODE_IDS.size(), "There must be exactly 4 CCM election public keys.");

		checkArgument(maxWriteInsInAllVerificationCardSets >= 0,
				"The maximum number of write-ins in all verification card sets must be a non-negative number.");

		checkNotNull(electoralBoardMembersPasswords).forEach(Preconditions::checkNotNull);
		final List<char[]> passwords = electoralBoardMembersPasswords.stream().map(char[]::clone).toList();
		checkArgument(passwords.size() >= 2, "There must be at least 2 electoral board members.");
		passwords.forEach(pwd -> PasswordValidation.validate(pwd, "electoral board member"));
	}
}
