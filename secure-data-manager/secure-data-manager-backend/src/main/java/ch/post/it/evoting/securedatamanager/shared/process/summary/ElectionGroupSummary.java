/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public record ElectionGroupSummary(String electionGroupIdentification, int electionGroupPosition, ImmutableList<ElectionSummary> elections,
                                   ImmutableList<AuthorizationSummary> authorizations
) {

	public ElectionGroupSummary {
		validateXsToken(electionGroupIdentification);
		checkArgument(electionGroupPosition >= 1, "The election group position must be strictly positive.");
		checkNotNull(elections);
		checkNotNull(authorizations);
	}
}
