/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Strings.getMergedString;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.stream.IntStream;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base10Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.utils.Strings;

/**
 * Implements the ProcessAbstentionChoiceReturnCodes algorithm.
 * <p>
 * For each presentation group where the voter chose to abstain (i.e. {@code abstentionVector[i]} has value 1 in Z_2),
 * the algorithm collects the short Choice Return Codes at the group's indices, merges them using
 * {@link Strings#getMergedString}, and appends the group's suffix to produce a single Abstention Choice Return Code.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class ProcessAbstentionChoiceReturnCodesAlgorithm {

	/**
	 * Computes the Abstention Choice Return Codes for all abstaining presentation groups.
	 *
	 * @param context the election-level context (pg, ag, &Psi;). Must be non-null.
	 * @param input   the voter-specific input (CC, a, s). Must be non-null.
	 * @return the Abstention Choice Return Codes (ACC_i) for each abstaining presentation group.
	 * @throws NullPointerException     if {@code context} or {@code input} is null.
	 * @throws IllegalArgumentException if:
	 *                                  <ul>
	 *                                    <li>the length of {@code abstentionVector} does not match the number of abstention groups</li>
	 *                                    <li>the length of {@code shortChoiceReturnCodes} does not match the sum of the selectable voting options</li>
	 *                                    <li>{@code a_i > ag_i} for some {@code i}</li>
	 *                                    <li>{@code suffixes} contains duplicates</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public ImmutableList<String> processAbstentionChoiceReturnCodes(
			final ProcessAbstentionChoiceReturnCodesContext context,
			final ProcessAbstentionChoiceReturnCodesInput input) {

		checkNotNull(context);
		checkNotNull(input);

		// Context.
		final ImmutableList<Integer> pg = context.presentationGroups();
		final ImmutableList<ZqElement> ag = context.abstentionGroups();
		final ImmutableList<Integer> psi = context.selectableVotingOptions();

		// Input.
		final ImmutableList<String> CC = input.shortChoiceReturnCodes();
		final ImmutableList<ZqElement> a = input.abstentionVector();
		final ImmutableList<String> xi = input.suffixes();

		final int eta = ag.size();

		// Cross-checks.
		checkArgument(a.size() == eta,
				"The abstentionVector must have the same size as the abstention groups. [abstentionVector: %s, abstentionGroups: %s]", a.size(), eta);

		// Require.
		checkArgument(CC.size() == psi.stream().mapToInt(Integer::intValue).sum(),
				"The number of short Choice Return Codes must be equal to the sum of the selectable voting options.");
		checkArgument(
				IntStream.range(0, eta).allMatch(i -> a.get(i).getValue().compareTo(ag.get(i).getValue()) <= 0),
				"For all i in [0, eta), a_i must be smaller than or equal to ag_i.");

		checkArgument(hasNoDuplicates(xi), "All suffixes must be distinct.");

		// Operation.
		return IntStream.range(0, eta)
				.filter(i -> a.get(i).getValue().equals(BigInteger.ONE))
				.mapToObj(i -> {
					final int[] pg_idx = indices(i, pg, psi);
					final ImmutableList<String> pg_CC = CC.subList(pg_idx[0], pg_idx[1]);
					final String mACC = getMergedString(pg_CC, Base10Alphabet.getInstance());
					return mACC + xi.get(i);
				})
				.collect(toImmutableList());
	}

	/**
	 * Returns the start index (inclusive) and end index (exclusive) of presentation group {@code groupIndex}
	 * within the flat short Choice Return Codes list.
	 *
	 * <ul>
	 *   <li>startIndex = &sum;<sub>j : pg[j] &lt; groupIndex</sub> psi[j]</li>
	 *   <li>endIndex   = &sum;<sub>j : pg[j] &le; groupIndex</sub> psi[j]</li>
	 * </ul>
	 */
	private static int[] indices(final int groupIndex, final ImmutableList<Integer> presentationGroups, final ImmutableList<Integer> psi) {
		final int startIndex = IntStream.range(0, presentationGroups.size())
				.filter(j -> presentationGroups.get(j) < groupIndex)
				.map(psi::get)
				.sum();
		final int endIndex = IntStream.range(0, presentationGroups.size())
				.filter(j -> presentationGroups.get(j) <= groupIndex)
				.map(psi::get)
				.sum();
		return new int[] { startIndex, endIndex };
	}
}
