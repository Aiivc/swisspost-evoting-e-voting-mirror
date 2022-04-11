/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import static com.google.common.base.Preconditions.checkNotNull;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "VERIFICATION_CARD_STATE")
@IdClass(VerificationCardStatePrimaryKey.class)
public class VerificationCardStateEntity {

	@Id
	String electionEventId;

	@Id
	private String verificationCardSetId;

	@Id
	private String verificationCardId;

	@Convert(converter = BooleanConverter.class)
	private boolean partiallyDecrypted = false;

	@Convert(converter = BooleanConverter.class)
	private boolean lccShareCreated = false;

	private int confirmationAttempts = 0;

	@Convert(converter = BooleanConverter.class)
	private boolean confirmed = false;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	public VerificationCardStateEntity() {
	}

	public VerificationCardStateEntity(String electionEventId, String verificationCardSetId, String verificationCardId) {
		this.electionEventId = checkNotNull(electionEventId);
		this.verificationCardSetId = checkNotNull(verificationCardSetId);
		this.verificationCardId = checkNotNull(verificationCardId);
		this.partiallyDecrypted = false;
		this.lccShareCreated = false;
		this.confirmationAttempts = 0;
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

	public boolean isPartiallyDecrypted() {
		return partiallyDecrypted;
	}

	public boolean isLccShareCreated() {
		return lccShareCreated;
	}

	public int getConfirmationAttempts() {
		return confirmationAttempts;
	}

	public boolean isConfirmed() {
		return confirmed;
	}

	public void setPartiallyDecrypted(boolean partiallyDecrypted) {
		this.partiallyDecrypted = partiallyDecrypted;
	}

	public void setLccShareCreated(boolean lccShareCreated) {
		this.lccShareCreated = lccShareCreated;
	}

	public void setConfirmationAttempts(int confirmationAttempts) {
		this.confirmationAttempts = confirmationAttempts;
	}

	public void setConfirmed(boolean confirmed) {
		this.confirmed = confirmed;
	}
}
