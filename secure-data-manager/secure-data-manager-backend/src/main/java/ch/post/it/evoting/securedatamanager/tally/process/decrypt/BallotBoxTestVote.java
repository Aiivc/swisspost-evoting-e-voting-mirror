/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.decrypt;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public record BallotBoxTestVote(String id, String name, ImmutableList<ImmutableList<String>> writeIns,
								ImmutableList<ImmutableList<String>> testVotes) {
}
