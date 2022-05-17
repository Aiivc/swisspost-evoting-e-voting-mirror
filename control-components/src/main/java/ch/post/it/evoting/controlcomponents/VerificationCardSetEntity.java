/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;

@Entity
@Table(name = "VERIFICATION_CARD_SET")
public class VerificationCardSetEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "VERIFICATION_CARD_SET_SEQ_GENERATOR")
	@SequenceGenerator(sequenceName = "VERIFICATION_CARD_SET_SEQ", allocationSize = 1, name = "VERIFICATION_CARD_SET_SEQ_GENERATOR")
	private Long id;

	private String verificationCardSetId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ELECTION_EVENT_FK_ID", referencedColumnName = "ID")
	private ElectionEventEntity electionEventEntity;

	@Convert(converter = AllowListConverter.class)
	private List<String> partialChoiceReturnCodesAllowList;

	@Convert(converter = NullableListConverter.class)
	private List<String> longVoteCastReturnCodesAllowList;

	@Convert(converter = CombinedCorrectnessInformationConverter.class)
	private CombinedCorrectnessInformation combinedCorrectnessInformation;

	@Version
	private Integer changeControlId;

	public VerificationCardSetEntity() {
	}

	public VerificationCardSetEntity(final String verificationCardSetId, final ElectionEventEntity electionEventEntity) {
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.electionEventEntity = checkNotNull(electionEventEntity);
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public ElectionEventEntity getElectionEventEntity() {
		return electionEventEntity;
	}

	public List<String> getPartialChoiceReturnCodesAllowList() {
		return partialChoiceReturnCodesAllowList;
	}

	public void setPartialChoiceReturnCodesAllowList(final List<String> partialChoiceReturnCodesAllowList) {
		this.partialChoiceReturnCodesAllowList = checkNotNull(partialChoiceReturnCodesAllowList);
	}

	public List<String> getLongVoteCastReturnCodesAllowList() {
		return ImmutableList.copyOf(longVoteCastReturnCodesAllowList);
	}

	public void setLongVoteCastReturnCodesAllowList(final List<String> longVoteCastReturnCodesAllowList) {
		if (this.longVoteCastReturnCodesAllowList != null) {
			throw new IllegalStateException(
					String.format("Long vote cast return codes allow list already exists for verification card set. [verificationCardSetId: %s]",
							verificationCardSetId));
		}
		this.longVoteCastReturnCodesAllowList = ImmutableList.copyOf(checkNotNull(longVoteCastReturnCodesAllowList));
	}

	public void setCombinedCorrectnessInformation(final CombinedCorrectnessInformation combinedCorrectnessInformation) {
		this.combinedCorrectnessInformation = checkNotNull(combinedCorrectnessInformation);
	}

	public CombinedCorrectnessInformation getCombinedCorrectnessInformation() {
		return combinedCorrectnessInformation;
	}
}
