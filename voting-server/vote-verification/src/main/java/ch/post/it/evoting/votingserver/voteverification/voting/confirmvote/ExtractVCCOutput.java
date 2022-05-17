/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.votingserver.voteverification.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Regroups the output of the ExtractVCC algorithm.
 */
public class ExtractVCCOutput {
	private static final int L_VCC = 8;
	private final String shortVoteCastReturnCode;

	/**
	 * @param shortVoteCastReturnCode CC<sub>id</sub> ∈ ((A<sub>10</sub>)<sup>L<sub>CC</sup></sup>)<sup>&#x1D713;</sup>, short Choice Return Codes.
	 * @throws NullPointerException     if {@code shortVoteCastReturnCode} is null.
	 * @throws IllegalArgumentException if {@code shortVoteCastReturnCode} is not decimal and value length is not L_VCC.
	 */
	public ExtractVCCOutput(final String shortVoteCastReturnCode) {
		checkNotNull(shortVoteCastReturnCode);
		checkArgument(shortVoteCastReturnCode.matches("^[0-9]{" + L_VCC + "}$"),
				"Short Vote Cast Return Code value must be only digits and have a length of " + L_VCC);

		this.shortVoteCastReturnCode = shortVoteCastReturnCode;
	}

	public String getShortVoteCastReturnCode() {
		return shortVoteCastReturnCode;
	}
}
