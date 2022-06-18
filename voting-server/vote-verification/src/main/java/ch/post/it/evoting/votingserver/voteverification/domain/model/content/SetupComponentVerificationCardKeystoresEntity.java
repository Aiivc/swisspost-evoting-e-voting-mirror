/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.domain.model.content;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.persistence.Version;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES", uniqueConstraints = {
		@UniqueConstraint(name = "SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES_UK1", columnNames = { "ELECTION_EVENT_ID",
				"VERIFICATION_CARD_SET_ID" }) })
public class SetupComponentVerificationCardKeystoresEntity {

	@Id
	@Column(name = "VERIFICATION_CARD_SET_ID")
	private String verificationCardSetId;

	@Column(name = "ELECTION_EVENT_ID")
	@NotNull
	private String electionEventId;

	@Lob
	@Column(name = "SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES")
	@NotNull
	private byte[] setupComponentVerificationCardKeystores;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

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

	public byte[] getSetupComponentVerificationCardKeystores() {
		return setupComponentVerificationCardKeystores;
	}

	public void setSetupComponentVerificationCardKeystores(final byte[] setupComponentVerificationCardKeyStore) {
		this.setupComponentVerificationCardKeystores = setupComponentVerificationCardKeyStore;
	}

	public Integer getChangeControlId() {
		return changeControlId;
	}

	public void setChangeControlId(final Integer changeControlId) {
		this.changeControlId = changeControlId;
	}

}
