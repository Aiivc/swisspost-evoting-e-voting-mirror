/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

/**
 * Regroups the context values needed by the GetVoterAuthenticationData algorithm.
 *
 * <ul>
 *     <li>ee, the election event id. Non-null and a valid UUID.</li>
 *     <li>N<sub>E</sub>, the number of eligible voters for the verification card set. Strictly positive.</li>
 * </ul>
 */
public record GetVoterAuthenticationDataContext(String electionEventId, int numberOfEligibleVoters) {

	public GetVoterAuthenticationDataContext {
		validateUUID(electionEventId);
		checkArgument(numberOfEligibleVoters > 0, "The number of eligible voters must be strictly greater than 0.");
	}
}
