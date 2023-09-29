/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SHORT_VOTE_CAST_RETURN_CODE_LENGTH;

/**
 * Response to the voting-client containing the short Vote Cast Return Code.
 *
 * @param shortVoteCastReturnCode the short Vote Cast Return code. Must be non.null.
 */
record ConfirmVoteResponsePayload(String shortVoteCastReturnCode) {

	/**
	 * @throws NullPointerException     if {@code shortVoteCastReturnCode} is null.
	 * @throws IllegalArgumentException if {@code shortVoteCastReturnCode} is not digits of length {@value SHORT_VOTE_CAST_RETURN_CODE_LENGTH}.
	 */
	ConfirmVoteResponsePayload {
		checkNotNull(shortVoteCastReturnCode);
		checkArgument(shortVoteCastReturnCode.matches("^[0-9]{" + SHORT_VOTE_CAST_RETURN_CODE_LENGTH + "}$"),
				"The short Vote Cast Return Code must be only digits and have a length of " + SHORT_VOTE_CAST_RETURN_CODE_LENGTH);
	}

}
