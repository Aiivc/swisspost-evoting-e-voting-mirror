/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the input needed by the ConfirmVoteAgreement algorithm.
 *
 * <ul>
 *     <li>(hlVCC<sub>id, 1</sub>, hlVCC<sub>id, 2</sub>, hlVCC<sub>id, 3</sub>, hlVCC<sub>id, 4</sub>), the ordered list of CCR's hashed long Vote Cast Return Code shares. Not null.</li>
 * </ul>
 */
public record ConfirmVoteAgreementInput(ImmutableList<String> ccrHashedLongVoteCastReturnCodeShares) {

	public ConfirmVoteAgreementInput {
		checkArgument(ccrHashedLongVoteCastReturnCodeShares.size() == ControlComponentNode.ids().size(),
				"There must be as many CCR's hashed long Vote Cast Return Code shares as node ids.");
		checkArgument(ccrHashedLongVoteCastReturnCodeShares.stream().allMatch(hlVCC_id_j -> hlVCC_id_j.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH),
				"The length of the CCR's hashed long Vote Cast Return Code shares elements must be equal to l_HB64. [l_HB64: %s]",
				BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		ccrHashedLongVoteCastReturnCodeShares.forEach(Validations::validateBase64Encoded);
	}
}
