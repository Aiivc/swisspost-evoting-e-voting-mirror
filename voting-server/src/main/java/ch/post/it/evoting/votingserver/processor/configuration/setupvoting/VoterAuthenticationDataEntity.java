/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "VOTER_AUTHENTICATION_DATA")
public class VoterAuthenticationDataEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "VOTER_AUTHENTICATION_DATA_SEQ_GENERATOR")
	@SequenceGenerator(sequenceName = "VOTER_AUTHENTICATION_DATA_SEQ", allocationSize = 1, name = "VOTER_AUTHENTICATION_DATA_SEQ_GENERATOR")
	private Long id;

	private String electionEventId;

	private String verificationCardSetId;

	private String votingCardSetId;

	private String ballotBoxId;

	private String ballotId;

	private String verificationCardId;

	private String votingCardId;

	private String credentialId;

	@Version
	private Integer changeControlId;

	public VoterAuthenticationDataEntity() {
	}

	public VoterAuthenticationDataEntity(final String electionEventId, final String verificationCardSetId, final String votingCardSetId,
			final String ballotBoxId, final String ballotId, final String verificationCardId, final String votingCardId, final String credentialId) {

		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.votingCardSetId = validateUUID(votingCardSetId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.ballotId = validateUUID(ballotId);
		this.verificationCardId = validateUUID(verificationCardId);
		this.votingCardId = validateUUID(votingCardId);
		this.credentialId = validateUUID(credentialId);
	}

	public Long getId() {
		return id;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public String getVotingCardSetId() {
		return votingCardSetId;
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public String getBallotId() {
		return ballotId;
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public String getVotingCardId() {
		return votingCardId;
	}

	public String getCredentialId() {
		return credentialId;
	}

}
