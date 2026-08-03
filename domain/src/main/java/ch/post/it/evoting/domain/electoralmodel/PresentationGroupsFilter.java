/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.electoralmodel;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

public final class PresentationGroupsFilter {

	private PresentationGroupsFilter() {
	}

	/**
	 * Filters and re-indexes the given presentation groups and the contained popular votes texts and elections texts by the provided domains of
	 * influence.
	 * <p>
	 * {@link PresentationGroup}s with no eligible popular vote or election are filtered out completely.
	 * <p>
	 * Example: given
	 * <pre>
	 * pg_1 (position 1): election e_1 (doi_1, position 1)
	 * pg_2 (position 2): vote pv_1 (doi_2, position 2), election e_2 (doi_3, position 3), vote pv_2 (doi_3, position 4)
	 * </pre>
	 * invoking this method with {@code domainsOfInfluence = [doi_3]} returns
	 * <pre>
	 * pg_2 (position 1): election e_2 (position 1), vote pv_2 (position 2)
	 * </pre>
	 *
	 * @param presentationGroups presentation groups of the election event. Must be non-null.
	 * @param domainsOfInfluence the verification card set's domains of influence. Must be non-null.
	 * @return the filtered and re-indexed presentation groups.
	 */
	public static ImmutableList<PresentationGroup> filterAndReindexByDomainOfInfluence(final ImmutableList<PresentationGroup> presentationGroups,
			final ImmutableList<String> domainsOfInfluence) {
		checkNotNull(presentationGroups);
		checkNotNull(domainsOfInfluence);

		final List<PresentationGroup> reindexedPresentationGroups = new ArrayList<>();

		int presentationGroupPosition = 1;
		int textPosition = 1;

		// Filter out presentation groups with no eligible popular votes or elections.
		final ImmutableList<InScopePresentationGroup> inScopePresentationGroups = presentationGroups.stream()
				.sorted(Comparator.comparingInt(PresentationGroup::position))
				.map(presentationGroup -> new InScopePresentationGroup(presentationGroup, inScopeTexts(presentationGroup, domainsOfInfluence)))
				.filter(inScopePresentationGroup -> !inScopePresentationGroup.texts().isEmpty())
				.collect(toImmutableList());

		for (final InScopePresentationGroup inScopePresentationGroup : inScopePresentationGroups) {
			final PresentationGroup presentationGroup = inScopePresentationGroup.presentationGroup();

			final List<VoteTexts> reindexedVotesTexts = new ArrayList<>();
			final List<ElectionTexts> reindexedElectionsTexts = new ArrayList<>();

			// Re-index the popular votes and elections
			for (final PositionedText positionedText : inScopePresentationGroup.texts()) {
				if (positionedText.text() instanceof final VoteTexts voteTexts) {
					reindexedVotesTexts.add(new VoteTexts(voteTexts.voteIdentification(), voteTexts.domainOfInfluence(), textPosition,
							voteTexts.voteDescription(), voteTexts.ballots(), voteTexts.abstentionPositions()));
				} else {
					final ElectionTexts electionTexts = (ElectionTexts) positionedText.text();
					reindexedElectionsTexts.add(new ElectionTexts(electionTexts.electionGroupIdentification(), electionTexts.domainOfInfluence(),
							textPosition, electionTexts.electionsInformation()));
				}
				textPosition++;
			}

			// Re-index the presentation group
			reindexedPresentationGroups.add(new PresentationGroup(
					presentationGroup.presentationGroupIdentification(),
					presentationGroup.presentationGroupDescriptions(),
					presentationGroupPosition,
					presentationGroup.abstentionAllowed(),
					reindexedVotesTexts.stream().collect(toImmutableList()),
					reindexedElectionsTexts.stream().collect(toImmutableList())));

			presentationGroupPosition++;
		}

		return reindexedPresentationGroups.stream().collect(toImmutableList());
	}

	/**
	 * The votes texts and elections texts of a presentation group that are within the given domains of influence.
	 */
	private static ImmutableList<PositionedText> inScopeTexts(final PresentationGroup presentationGroup,
			final ImmutableList<String> domainsOfInfluence) {
		return Stream.concat(
						presentationGroup.votesTexts().stream()
								.map(voteTexts -> new PositionedText(voteTexts.votePosition(), voteTexts.domainOfInfluence(), voteTexts)),
						presentationGroup.electionsTexts().stream()
								.map(electionTexts -> new PositionedText(electionTexts.electionGroupPosition(),
										electionTexts.domainOfInfluence(), electionTexts)))
				.filter(positionedText -> domainsOfInfluence.contains(positionedText.domainOfInfluence()))
				.sorted(Comparator.comparingInt(PositionedText::position))
				.collect(toImmutableList());
	}

	private record InScopePresentationGroup(PresentationGroup presentationGroup, ImmutableList<PositionedText> texts) {
	}

	/**
	 * A votes texts or elections texts (see {@code text}), tagged with its original, global position and domain of influence.
	 */
	private record PositionedText(int position, String domainOfInfluence, Object text) {
	}

}
