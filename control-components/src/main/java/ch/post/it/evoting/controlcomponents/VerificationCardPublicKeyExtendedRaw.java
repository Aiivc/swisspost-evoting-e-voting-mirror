/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.persistence.Version;

import ch.post.it.evoting.controlcomponents.domain.primarykey.VerificationCardPublicKeyExtendedRawPrimaryKey;

@Entity
@Table(name = "VERIFICATION_CARD_PUBLIC_KEY")
@IdClass(VerificationCardPublicKeyExtendedRawPrimaryKey.class)
class VerificationCardPublicKeyExtendedRaw {

	@Id
	private String electionEventId;

	@Id
	private String verificationCardSetId;

	@Id
	private String verificationCardId;

	private byte[] verificationCardPublicKey;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	public VerificationCardPublicKeyExtendedRaw() {
		// Needed by the repository.
	}

	public VerificationCardPublicKeyExtendedRaw(final String electionEventId, final String verificationCardId, final String verificationCardSetId,
			final byte[] verificationCardPublicKey) {
		validateUUID(electionEventId);
		validateUUID(verificationCardId);
		validateUUID(verificationCardSetId);
		checkNotNull(verificationCardPublicKey);

		this.electionEventId = electionEventId;
		this.verificationCardId = verificationCardId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardPublicKey = verificationCardPublicKey;
	}

	public String getElectionEventId() {
		return this.electionEventId;
	}

	public String getVerificationCardId() {
		return this.verificationCardId;
	}

	public String getVerificationCardSetId() {
		return this.verificationCardSetId;
	}

	public byte[] getVerificationCardPublicKey() {
		return this.verificationCardPublicKey;
	}
}
