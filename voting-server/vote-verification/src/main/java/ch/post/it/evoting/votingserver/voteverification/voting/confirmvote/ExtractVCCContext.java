/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.votingserver.voteverification.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the ExtractVCC algorithm.
 */
public class ExtractVCCContext {
	private final GqGroup encryptionGroup;
	private final String electionEventId;

	/**
	 * @throws NullPointerException      if any of the fields is null.
	 * @throws FailedValidationException if the {@code electionEventId} do not comply the UUID format.
	 */
	public ExtractVCCContext(final GqGroup encryptionGroup, final String electionEventId) {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);

		this.encryptionGroup = encryptionGroup;
		this.electionEventId = electionEventId;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}
}
