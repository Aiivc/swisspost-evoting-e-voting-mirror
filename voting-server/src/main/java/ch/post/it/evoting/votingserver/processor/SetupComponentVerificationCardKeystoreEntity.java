/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORE")
public class SetupComponentVerificationCardKeystoreEntity {

	@Id
	private String verificationCardId;

	private String electionEventId;

	private String verificationCardSetId;

	private byte[] verificationCardKeystore;

	@Version
	private Integer changeControlId;

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public void setVerificationCardId(final String verificationCardId) {
		this.verificationCardId = verificationCardId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public void setElectionEventId(final String electionEventId) {
		this.electionEventId = electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public void setVerificationCardSetId(final String verificationCardSetId) {
		this.verificationCardSetId = verificationCardSetId;
	}

	public byte[] getVerificationCardKeystore() {
		return verificationCardKeystore;
	}

	public void setVerificationCardKeystore(final byte[] verificationCardKeyStore) {
		this.verificationCardKeystore = verificationCardKeyStore;
	}

	public Integer getChangeControlId() {
		return changeControlId;
	}

	public void setChangeControlId(final Integer changeControlId) {
		this.changeControlId = changeControlId;
	}

}
