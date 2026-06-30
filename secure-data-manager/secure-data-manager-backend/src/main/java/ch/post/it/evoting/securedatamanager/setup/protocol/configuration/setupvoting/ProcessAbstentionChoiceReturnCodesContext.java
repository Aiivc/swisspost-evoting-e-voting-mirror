/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.stream.Gatherers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;

/**
 * Context for the {@link ProcessAbstentionChoiceReturnCodesAlgorithm}.
 *
 * @param presentationGroups      pg, the elections mapped to their presentation group; {@code pg.get(j)} is the presentation group index of election j.
 * @param abstentionGroups        ag &isin; Z_2^&eta;, the abstention group vector. ag.get(i) == 1 means that presentation group i allows abstention.
 * @param selectableVotingOptions &Psi;, selectable voting options per election.
 */
public record ProcessAbstentionChoiceReturnCodesContext(
		ImmutableList<Integer> presentationGroups,
		ImmutableList<ZqElement> abstentionGroups,
		ImmutableList<Integer> selectableVotingOptions) {

	public ProcessAbstentionChoiceReturnCodesContext {
		checkNotNull(presentationGroups);
		checkNotNull(abstentionGroups);
		checkNotNull(selectableVotingOptions);

		checkArgument(!presentationGroups.isEmpty(), "presentationGroups must not be empty.");
		checkArgument(!abstentionGroups.isEmpty(), "abstentionGroups must not be empty.");
		checkArgument(!selectableVotingOptions.isEmpty(), "selectableVotingOptions must not be empty.");

		checkArgument(
				presentationGroups.size() == 1 ||
				presentationGroups.stream()
						.gather(Gatherers.windowSliding(2))
						.allMatch(w -> w.getFirst().equals(w.get(1)) || w.getFirst() + 1 == w.get(1)),
				"presentationGroups must be non-decreasing with increments of at most 1.");
		checkArgument(presentationGroups.getFirst() == 0, "The first presentation group must be 0. [first presentation group: %s]",
				presentationGroups.getFirst());
		checkArgument(presentationGroups.getLast() + 1 == abstentionGroups.size(),
				"The length of the abstentionGroup vector must correspond to the last presentation group. [last presentation group: %s, abstentionGroup.size: %s]",
				presentationGroups.getLast(), abstentionGroups.size());
		checkArgument(
				abstentionGroups.stream().allMatch(element -> BigInteger.TWO.equals(element.getGroup().getQ())),
				"All elements of abstentionGroups must belong to Z_2 (q=2).");
		checkArgument(presentationGroups.size() == selectableVotingOptions.size(),
				"There must be as many selectableVotingOptions as there are presentationGroups. [presentationGroups: %s, selectableVotingOptions: %s]",
				presentationGroups.size(), selectableVotingOptions.size());
		checkArgument(selectableVotingOptions.stream().allMatch(selectableVotingOption -> selectableVotingOption > 0),
				"The number of selectableVotingOptions must be strictly positive for each election.");
	}
}
