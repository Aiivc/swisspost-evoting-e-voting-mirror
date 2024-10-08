/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

/**
 * The vote summary.
 *
 * @param voteId            the vote id.
 * @param votePosition      the vote position.
 * @param voteDescription   the vote description.
 * @param domainOfInfluence the domain of influence.
 * @param authorizations    the authorizations.
 * @param ballots           the ballots.
 */
public record VoteSummary(String voteId, int votePosition, ImmutableMap<String, String> voteDescription, String domainOfInfluence,
						  ImmutableList<AuthorizationSummary> authorizations, ImmutableList<BallotSummary> ballots) {
}
