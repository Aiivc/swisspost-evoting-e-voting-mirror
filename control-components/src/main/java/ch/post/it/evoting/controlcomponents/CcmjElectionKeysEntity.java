/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static com.google.common.base.Preconditions.checkNotNull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "CCM_ELECTION_KEY")
public class CcmjElectionKeysEntity {

	@Id
	private String electionEventId;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	private byte[] ccmjElectionKeyPair;

	public CcmjElectionKeysEntity() {
		// Needed by the repository.
	}

	public CcmjElectionKeysEntity(final String electionEventId, final byte[] ccmjElectionKeyPair) {
		this.electionEventId = checkNotNull(electionEventId);
		this.ccmjElectionKeyPair = checkNotNull(ccmjElectionKeyPair);
	}

	public byte[] getCcmjElectionKeyPair() {
		return ccmjElectionKeyPair;
	}
}
