/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

public record VoteCastReturnCodeResponsePayload(String voteCastCode) {
	private static final int VOTE_CAST_RETURN_CODE_LENGTH = 8;

	public VoteCastReturnCodeResponsePayload {
		checkNotNull(voteCastCode);
		checkArgument(voteCastCode.matches("^[0-9]{" + VOTE_CAST_RETURN_CODE_LENGTH + "}$"),
				"The Vote Cast Return Code must be only digits and have a length of " + VOTE_CAST_RETURN_CODE_LENGTH);
	}
}
