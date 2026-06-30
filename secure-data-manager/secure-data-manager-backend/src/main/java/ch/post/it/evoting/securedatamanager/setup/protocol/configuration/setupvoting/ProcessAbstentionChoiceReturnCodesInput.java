/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;

/**
 * Input for the {@link ProcessAbstentionChoiceReturnCodesAlgorithm}.
 *
 * @param shortChoiceReturnCodes CC, the full vector of short Choice Return Codes.
 * @param abstentionVector       a &isin; Z_2^&eta;, 1 if the voter abstains from that group, 0 otherwise.
 * @param suffixes               (&xi;_0, ..., &xi;_{&eta;-1}), two-digit decimal suffix per presentation group.
 */
public record ProcessAbstentionChoiceReturnCodesInput(
		ImmutableList<String> shortChoiceReturnCodes,
		ImmutableList<ZqElement> abstentionVector,
		ImmutableList<String> suffixes) {

	public ProcessAbstentionChoiceReturnCodesInput {
		checkNotNull(shortChoiceReturnCodes);
		checkNotNull(abstentionVector);
		checkNotNull(suffixes);

		checkArgument(!suffixes.isEmpty(), "suffixes must not be empty.");
		checkArgument(!abstentionVector.isEmpty(), "abstentionVector must not be empty.");

		checkArgument(shortChoiceReturnCodes.stream()
						.allMatch(shortChoiceReturnCode -> shortChoiceReturnCode.matches("\\d{%d}".formatted(Constants.SHORT_CHOICE_RETURN_CODE_LENGTH))),
				"The shortChoiceReturnCodes must be base10 strings of length 4.");
		checkArgument(suffixes.stream().allMatch(suffix -> suffix.matches("\\d{2}")), "The suffixes must be base10 strings of length 2.");

		checkArgument(
				abstentionVector.stream().allMatch(element -> BigInteger.TWO.equals(element.getGroup().getQ())),
				"All elements of abstentionVector must belong to Z_2 (q=2).");
		checkArgument(abstentionVector.size() == suffixes.size(),
				"The abstentionVector and the suffixes vector must have the same size. [abstentionVector: %s, suffixes: %s]", abstentionVector.size(),
				suffixes.size());
	}
}
