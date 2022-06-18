/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.voting.sendvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.collect.ImmutableList;

/**
 * Regroups the output of the ExtractCRC algorithm.
 */
public class ExtractCRCOutput {
	private static final int L_CC = ExtractCRCService.CHOICE_RETURN_CODES_LENGTH;
	private final ImmutableList<String> shortChoiceReturnCodes;

	/**
	 * @param shortChoiceReturnCodes CC<sub>id</sub> ∈ ((A<sub>10</sub>)<sup>L<sub>CC</sup></sup>)<sup>&#x1D713;</sup>, short Choice Return Codes.
	 * @param psi                    size of the {@code shortChoiceReturnCodes} list.
	 * @throws NullPointerException     if {@code shortChoiceReturnCodes} is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The {@code shortChoiceReturnCodes} size is not psi.</li>
	 *                                      <li>The {@code shortChoiceReturnCodes} is not decimal and values length are not L_CC.</li>
	 *                                  </ul>
	 */
	public ExtractCRCOutput(final List<String> shortChoiceReturnCodes, final int psi) {
		checkNotNull(shortChoiceReturnCodes);

		final ImmutableList<String> shortChoiceReturnCodesCopy = ImmutableList.copyOf(shortChoiceReturnCodes);

		checkArgument(shortChoiceReturnCodesCopy.size() == psi, "Short Choice Return Codes must have size of " + psi);

		checkArgument(shortChoiceReturnCodesCopy.stream().allMatch(cc -> cc.matches("^[0-9]{" + L_CC + "}$")),
				"Short Choice Return Codes values must be only digits and have a length of " + L_CC);

		this.shortChoiceReturnCodes = shortChoiceReturnCodesCopy;
	}

	public List<String> getShortChoiceReturnCodes() {
		return shortChoiceReturnCodes;
	}
}
