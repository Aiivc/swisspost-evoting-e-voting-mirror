/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

/**
 * Summary of the election group.
 *
 * @param electionGroupId          the election group identifier.
 * @param electionGroupDescription the election group description.
 * @param authorizations           the list of authorizations.
 * @param elections                the list of elections.
 */
public record ElectionGroupSummary(String electionGroupId, ImmutableList<Description> electionGroupDescription, int electionGroupPosition,
								   ImmutableList<AuthorizationSummary> authorizations, ImmutableList<ElectionSummary> elections) {

}
