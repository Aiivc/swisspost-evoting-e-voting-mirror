/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.converters.PresentationGroupsConverter;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

@Entity
@Table(name = "ELECTION_EVENT_CONTEXT")
public class ElectionEventContextEntity {

	@Id
	private String electionEventId;

	@MapsId
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ELECTION_EVENT_ID", referencedColumnName = "ELECTION_EVENT_ID")
	private ElectionEventEntity electionEventEntity;

	private LocalDateTime startTime;

	private LocalDateTime finishTime;

	private String electionEventAlias;

	private String electionEventDescription;

	@Convert(converter = PresentationGroupsConverter.class)
	private ImmutableList<PresentationGroup> presentationGroups;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	public ElectionEventContextEntity() {
	}

	public ElectionEventContextEntity(final ElectionEventEntity electionEventEntity, final LocalDateTime startTime, final LocalDateTime finishTime,
			final String electionEventAlias, final String electionEventDescription, final ImmutableList<PresentationGroup> presentationGroups) {
		this.electionEventEntity = checkNotNull(electionEventEntity);
		this.startTime = checkNotNull(startTime);
		this.finishTime = checkNotNull(finishTime);
		checkArgument(startTime.isBefore(finishTime) || startTime.equals(finishTime), "The start time must not be after the finish time.");

		this.electionEventAlias = validateXsToken(electionEventAlias);
		this.electionEventDescription = validateNonBlankUCS(electionEventDescription);

		checkNotNull(presentationGroups);
		checkArgument(!presentationGroups.isEmpty(), "There must be at least one presentation group.");
		this.presentationGroups = presentationGroups;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public ElectionEventEntity getElectionEventEntity() {
		return electionEventEntity;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public LocalDateTime getFinishTime() {
		return finishTime;
	}

	public String getElectionEventAlias() {
		return electionEventAlias;
	}

	public String getElectionEventDescription() {
		return electionEventDescription;
	}

	public ImmutableList<PresentationGroup> getPresentationGroups() {
		return presentationGroups;
	}

	public ImmutableList<VoteTexts> getVotesTexts() {
		return presentationGroups.stream()
				.flatMap(presentationGroup -> presentationGroup.votesTexts().stream())
				.collect(ImmutableList.toImmutableList());
	}

	public ImmutableList<ElectionTexts> getElectionsTexts() {
		return presentationGroups.stream()
				.flatMap(presentationGroup -> presentationGroup.electionsTexts().stream())
				.collect(ImmutableList.toImmutableList());
	}

	@Override
	public boolean equals(final Object o) {
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ElectionEventContextEntity that = (ElectionEventContextEntity) o;
		return Objects.equals(electionEventId, that.electionEventId) && Objects.equals(electionEventEntity, that.electionEventEntity)
				&& Objects.equals(startTime, that.startTime) && Objects.equals(finishTime, that.finishTime)
				&& Objects.equals(electionEventAlias, that.electionEventAlias) && Objects.equals(electionEventDescription,
				that.electionEventDescription) && Objects.equals(presentationGroups, that.presentationGroups) && Objects.equals(
				changeControlId, that.changeControlId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, electionEventEntity, startTime, finishTime, electionEventAlias, electionEventDescription,
				presentationGroups, changeControlId);
	}

}
