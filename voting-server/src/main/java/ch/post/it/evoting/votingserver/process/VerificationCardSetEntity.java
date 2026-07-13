/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import ch.post.it.evoting.domain.converters.ElectoralModelContextConverter;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;

@Entity
@Table(name = "VERIFICATION_CARD_SET")
public class VerificationCardSetEntity {

	@Id
	@Column(name = "VERIFICATION_CARD_SET_ID")
	private String verificationCardSetId;

	@ManyToOne
	@JoinColumn(name = "ELECTION_EVENT_FK_ID", referencedColumnName = "ELECTION_EVENT_ID")
	private ElectionEventEntity electionEventEntity;

	@OneToOne(fetch = FetchType.LAZY, mappedBy = "verificationCardSetEntity")
	private BallotBoxEntity ballotBoxEntity;

	private String verificationCardSetAlias;

	private String verificationCardSetDescription;

	@Convert(converter = ElectoralModelContextConverter.class)
	private ElectoralModelContext electoralModelContext;

	@Version
	private Integer changeControlId;

	public VerificationCardSetEntity() {
	}

	private VerificationCardSetEntity(final String verificationCardSetId, final String verificationCardSetAlias,
			final String verificationCardSetDescription, final ElectoralModelContext electoralModelContext,
			final ElectionEventEntity electionEventEntity) {

		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.verificationCardSetAlias = validateXsToken(verificationCardSetAlias);
		this.verificationCardSetDescription = validateNonBlankUCS(verificationCardSetDescription);
		this.electoralModelContext = checkNotNull(electoralModelContext);
		this.electionEventEntity = checkNotNull(electionEventEntity);
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public String getVerificationCardSetAlias() {
		return verificationCardSetAlias;
	}

	public String getVerificationCardSetDescription() {
		return verificationCardSetDescription;
	}

	public ElectionEventEntity getElectionEventEntity() {
		return electionEventEntity;
	}

	public ElectoralModelContext getElectoralModelContext() {
		return electoralModelContext;
	}

	public BallotBoxEntity getBallotBox() {
		return ballotBoxEntity;
	}

	@Override
	public boolean equals(final Object o) {
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final VerificationCardSetEntity that = (VerificationCardSetEntity) o;
		return Objects.equals(verificationCardSetId, that.verificationCardSetId) && Objects.equals(electionEventEntity,
				that.electionEventEntity) && Objects.equals(ballotBoxEntity, that.ballotBoxEntity) && Objects.equals(
				verificationCardSetAlias, that.verificationCardSetAlias) && Objects.equals(verificationCardSetDescription,
				that.verificationCardSetDescription) && Objects.equals(electoralModelContext, that.electoralModelContext)
				&& Objects.equals(changeControlId, that.changeControlId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(verificationCardSetId, electionEventEntity, ballotBoxEntity, verificationCardSetAlias, verificationCardSetDescription,
				electoralModelContext, changeControlId);
	}

	public static class Builder {

		private String verificationCardSetId;
		private String verificationCardSetAlias;
		private String verificationCardSetDescription;
		private ElectoralModelContext electoralModelContext;
		private ElectionEventEntity electionEventEntity;

		public Builder() {
			// Do nothing
		}

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setVerificationCardSetAlias(final String verificationCardSetAlias) {
			this.verificationCardSetAlias = verificationCardSetAlias;
			return this;
		}

		public Builder setVerificationCardSetDescription(final String verificationCardSetDescription) {
			this.verificationCardSetDescription = verificationCardSetDescription;
			return this;
		}

		public Builder setElectionEventEntity(final ElectionEventEntity electionEventEntity) {
			this.electionEventEntity = electionEventEntity;
			return this;
		}

		public Builder setElectoralModelContext(final ElectoralModelContext electoralModelContext) {
			this.electoralModelContext = electoralModelContext;
			return this;
		}

		public VerificationCardSetEntity build() {
			return new VerificationCardSetEntity(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription,
					electoralModelContext, electionEventEntity);
		}
	}
}
