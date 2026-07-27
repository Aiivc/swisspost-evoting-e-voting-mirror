/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the VerifyEncryptedPCCExponentiationProofs and the VerifyEncryptedCKExponentiationProofs algorithm.
 *
 * <ul>
 *     <li>(p,q,g), the encryption group. Non-null.</li>
 *     <li>ee, the election event ID. Non-null and a valid UUID.</li>
 *     <li>vc_id, the verification card ID. Non-null and a valid UUID.</li>
 *     <li>n, the number of voting options. In range [1, n<sub>sup</sub>]. Only needed for VerifyEncryptedPCCExponentiationProofs.</li>
 * </ul>
 */
public record VerifyEncryptedExponentiationProofsContext(GqGroup encryptionGroup, String electionEventId,
                                                         String verificationCardId, int numberOfVotingOptions) {

	public VerifyEncryptedExponentiationProofsContext(final GqGroup encryptionGroup, final String electionEventId,
			final String verificationCardId, final int numberOfVotingOptions) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardId = validateUUID(verificationCardId);
		this.numberOfVotingOptions = numberOfVotingOptions;

		checkArgument(numberOfVotingOptions > 0, "The number of voting options must be strictly positive. [n: %s]", numberOfVotingOptions);
		checkArgument(numberOfVotingOptions <= MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS,
				"The number of voting options must be smaller or equal to the maximum supported number of voting options. [n: %s, n_sup: %s]",
				numberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
	}
}
