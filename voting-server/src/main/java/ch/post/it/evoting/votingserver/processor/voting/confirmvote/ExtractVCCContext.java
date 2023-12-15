/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Regroups the context values needed by the ExtractVCC algorithm.
 */
public record ExtractVCCContext(GqGroup encryptionGroup, String electionEventId) {

	/**
	 * @throws NullPointerException      if any of the fields is null.
	 * @throws FailedValidationException if {@code electionEventId} is an invalid UUID.
	 */
	public ExtractVCCContext {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);
	}

}
