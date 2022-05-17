/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.votingserver.voteverification.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the ExtractCRC algorithm.
 */
public class ExtractCRCContext {
	private final GqGroup encryptionGroup;
	private final String tenantId;
	private final String electionEventId;
	private final String ballotId;

	/**
	 * @throws NullPointerException      if any of the fields is null.
	 * @throws FailedValidationException if the {@code tenantId}, {@code electionEventId} and {@code ballotId} do not comply the UUID format.
	 */
	public ExtractCRCContext(final GqGroup encryptionGroup, final String tenantId, final String electionEventId, final String ballotId) {
		checkNotNull(encryptionGroup);
		checkNotNull(tenantId);
		validateUUID(electionEventId);
		validateUUID(ballotId);

		this.encryptionGroup = encryptionGroup;
		this.tenantId = tenantId;
		this.electionEventId = electionEventId;
		this.ballotId = ballotId;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getTenantId() {
		return tenantId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getBallotId() {
		return ballotId;
	}

	public static class Builder {
		private GqGroup encryptionGroup;
		private String tenantId;
		private String electionEventId;
		private String ballotId;

		public Builder setEncryptionGroup(final GqGroup encryptionGroup) {
			this.encryptionGroup = encryptionGroup;
			return this;
		}

		public Builder setTenantId(final String tenantId) {
			this.tenantId = tenantId;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setBallotId(final String ballotId) {
			this.ballotId = ballotId;
			return this;
		}

		public ExtractCRCContext build() {
			return new ExtractCRCContext(encryptionGroup, tenantId, electionEventId, ballotId);
		}
	}
}
