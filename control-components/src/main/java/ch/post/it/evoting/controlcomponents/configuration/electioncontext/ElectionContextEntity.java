/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "ELECTION_EVENT_CONTEXT")
public class ElectionContextEntity {

	@Id
	private String electionEventId;

	private byte[] combinedControlComponentPublicKeys;

	private byte[] electoralBoardPublicKey;

	private byte[] electionPublicKey;

	private byte[] choiceReturnCodesEncryptionPublicKey;

	private LocalDateTime startTime;

	private LocalDateTime finishTime;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	public ElectionContextEntity() {

	}

	private ElectionContextEntity(final String electionEventId, final byte[] combinedControlComponentPublicKeys, final byte[] electoralBoardPublicKey,
			final byte[] electionPublicKey, final byte[] choiceReturnCodesEncryptionPublicKey, final LocalDateTime startTime,
			final LocalDateTime finishTime) {
		validateUUID(electionEventId);
		checkNotNull(combinedControlComponentPublicKeys);
		checkNotNull(electoralBoardPublicKey);
		checkNotNull(electionPublicKey);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
		checkNotNull(startTime);
		checkNotNull(finishTime);

		this.electionEventId = electionEventId;
		this.combinedControlComponentPublicKeys = combinedControlComponentPublicKeys;
		this.electoralBoardPublicKey = electoralBoardPublicKey;
		this.electionPublicKey = electionPublicKey;
		this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
		this.startTime = startTime;
		this.finishTime = finishTime;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public byte[] getCombinedControlComponentPublicKeys() {
		return combinedControlComponentPublicKeys;
	}

	public byte[] getElectoralBoardPublicKey() {
		return electoralBoardPublicKey;
	}

	public byte[] getElectionPublicKey() {
		return electionPublicKey;
	}

	public byte[] getChoiceReturnCodesEncryptionPublicKey() {
		return choiceReturnCodesEncryptionPublicKey;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public LocalDateTime getFinishTime() {
		return finishTime;
	}

	public static class Builder {

		private String electionEventId;
		private byte[] combinedControlComponentPublicKeys;
		private byte[] electoralBoardPublicKey;
		private byte[] electionPublicKey;
		private byte[] choiceReturnCodesEncryptionPublicKey;
		private LocalDateTime startTime;
		private LocalDateTime finishTime;

		public Builder() {
			// Do nothing
		}

		public Builder setElectionEventId(final String electionEventId) {
			validateUUID(electionEventId);
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setCombinedControlComponentPublicKey(final byte[] combinedControlComponentPublicKeys) {
			checkNotNull(combinedControlComponentPublicKeys);
			this.combinedControlComponentPublicKeys = combinedControlComponentPublicKeys;
			return this;
		}

		public Builder setElectoralBoardPublicKey(final byte[] electoralBoardPublicKey) {
			checkNotNull(electoralBoardPublicKey);
			this.electoralBoardPublicKey = electoralBoardPublicKey;
			return this;
		}

		public Builder setElectionPublicKey(final byte[] electionPublicKey) {
			checkNotNull(electionPublicKey);
			this.electionPublicKey = electionPublicKey;
			return this;
		}

		public Builder setChoiceReturnCodesEncryptionPublicKey(final byte[] choiceReturnCodesEncryptionPublicKey) {
			checkNotNull(choiceReturnCodesEncryptionPublicKey);
			this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
			return this;
		}

		public Builder setStartTime(final LocalDateTime startTime) {
			checkNotNull(startTime);
			this.startTime = startTime;
			return this;
		}

		public Builder setFinishTime(final LocalDateTime finishTime) {
			checkNotNull(finishTime);
			this.finishTime = finishTime;
			return this;
		}

		public ElectionContextEntity build() {
			return new ElectionContextEntity(electionEventId, combinedControlComponentPublicKeys, electoralBoardPublicKey, electionPublicKey,
					choiceReturnCodesEncryptionPublicKey, startTime, finishTime);
		}
	}
}
