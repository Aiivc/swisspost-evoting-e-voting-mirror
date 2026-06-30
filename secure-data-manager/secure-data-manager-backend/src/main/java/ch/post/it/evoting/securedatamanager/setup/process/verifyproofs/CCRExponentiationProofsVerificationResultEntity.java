/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * JPA entity storing the result of a CCR exponentiation proofs verification for a specific chunk, together with a hash computed over the result and
 * the control component code shares payloads.
 */
@Entity
@Table(name = "CCR_EXPONENTIATION_PROOFS_VERIFICATION_RESULT")
@IdClass(CCRExponentiationProofsVerificationResultEntityKey.class)
public class CCRExponentiationProofsVerificationResultEntity {

	@Id
	@Column(name = "ELECTION_EVENT_ID", nullable = false)
	private String electionEventId;

	@Id
	@Column(name = "VERIFICATION_CARD_SET_ID", nullable = false)
	private String verificationCardSetId;

	@Id
	@Column(name = "CHUNK_ID", nullable = false)
	private int chunkId;

	@Column(name = "RESULT", nullable = false)
	private boolean result;

	@Column(name = "HASH", nullable = false)
	private String hash;

	@Version
	private int changeControlId;

	public CCRExponentiationProofsVerificationResultEntity() {
	}

	public CCRExponentiationProofsVerificationResultEntity(final String electionEventId, final String verificationCardSetId, final int chunkId,
			final boolean result, final String hash) {
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		checkArgument(chunkId >= 0, "The chunkId must be positive.");
		this.chunkId = chunkId;
		this.result = result;
		this.hash = checkNotNull(hash);
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public int getChunkId() {
		return chunkId;
	}

	public boolean isResult() {
		return result;
	}

	public String getHash() {
		return hash;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final CCRExponentiationProofsVerificationResultEntity that = (CCRExponentiationProofsVerificationResultEntity) o;
		return chunkId == that.chunkId && Objects.equals(electionEventId, that.electionEventId)
				&& Objects.equals(verificationCardSetId, that.verificationCardSetId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, chunkId);
	}
}
