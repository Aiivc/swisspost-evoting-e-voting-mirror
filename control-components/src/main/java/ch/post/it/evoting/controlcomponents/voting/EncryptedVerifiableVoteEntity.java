/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "ENCRYPTED_VERIFIABLE_VOTE")
@IdClass(EncryptedVerifiableVotePrimaryKey.class)
public class EncryptedVerifiableVoteEntity {

	@Id
	String electionEventId;

	@Id
	private String verificationCardSetId;

	@Id
	private String verificationCardId;

	@Column(name = "CONTEXT_IDS")
	private byte[] contextIds;

	private byte[] encryptedVote;

	private byte[] exponentiatedEncryptedVote;

	private byte[] encryptedPartialChoiceReturnCodes;

	private byte[] exponentiationProof;

	private byte[] plaintextEqualityProof;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	private EncryptedVerifiableVoteEntity(String electionEventId, String verificationCardSetId, String verificationCardId, byte[] contextIds,
			byte[] encryptedVote, byte[] exponentiatedEncryptedVote, byte[] encryptedPartialChoiceReturnCodes, byte[] exponentiationProof,
			byte[] plaintextEqualityProof) {
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardId = verificationCardId;
		this.contextIds = contextIds;
		this.encryptedVote = encryptedVote;
		this.exponentiatedEncryptedVote = exponentiatedEncryptedVote;
		this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodes;
		this.exponentiationProof = exponentiationProof;
		this.plaintextEqualityProof = plaintextEqualityProof;
	}

	public EncryptedVerifiableVoteEntity() {
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public byte[] getEncryptedVote() {
		return encryptedVote;
	}

	public byte[] getExponentiatedEncryptedVote() {
		return exponentiatedEncryptedVote;
	}

	public byte[] getEncryptedPartialChoiceReturnCodes() {
		return encryptedPartialChoiceReturnCodes;
	}

	public byte[] getExponentiationProof() {
		return exponentiationProof;
	}

	public byte[] getPlaintextEqualityProof() {
		return plaintextEqualityProof;
	}

	public byte[] getContextIds() {
		return contextIds;
	}

	public Integer getChangeControlId() {
		return changeControlId;
	}

	public static class Builder {
		private String electionEventId;
		private String verificationCardSetId;
		private String verificationCardId;
		private byte[] contextIds;
		private byte[] encryptedVote;
		private byte[] exponentiatedEncryptedVote;
		private byte[] encryptedPartialChoiceReturnCodes;
		private byte[] exponentiationProof;
		private byte[] plaintextEqualityProof;

		public Builder setElectionEventId(String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardSetId(String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setVerificationCardId(String verificationCardId) {
			this.verificationCardId = verificationCardId;
			return this;
		}

		public Builder setContextIds(byte[] contextIds) {
			this.contextIds = contextIds;
			return this;
		}

		public Builder setEncryptedVote(byte[] encryptedVote) {
			this.encryptedVote = encryptedVote;
			return this;
		}

		public Builder setExponentiatedEncryptedVote(byte[] exponentiatedEncryptedVote) {
			this.exponentiatedEncryptedVote = exponentiatedEncryptedVote;
			return this;
		}

		public Builder setEncryptedPartialChoiceReturnCodes(byte[] encryptedPartialChoiceReturnCodes) {
			this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodes;
			return this;
		}

		public Builder setExponentiationProof(byte[] exponentiationProof) {
			this.exponentiationProof = exponentiationProof;
			return this;
		}

		public Builder setPlaintextEqualityProof(byte[] plaintextEqualityProof) {
			this.plaintextEqualityProof = plaintextEqualityProof;
			return this;
		}

		public EncryptedVerifiableVoteEntity build() {
			return new EncryptedVerifiableVoteEntity(electionEventId, verificationCardSetId, verificationCardId, contextIds, encryptedVote,
					exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes, exponentiationProof, plaintextEqualityProof);
		}
	}
}
