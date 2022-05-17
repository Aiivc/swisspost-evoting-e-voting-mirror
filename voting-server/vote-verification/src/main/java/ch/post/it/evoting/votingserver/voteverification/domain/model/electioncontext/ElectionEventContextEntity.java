/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "ELECTION_EVENT_CONTEXT")
public class ElectionEventContextEntity {

	@Id
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@MapsId
	@JoinColumn(name = "ELECTION_EVENT_FK_ID")
	private ElectionEventEntity electionEventEntity;

	@Lob
	@Column(name = "COMBINED_CONTROL_COMPONENT_PUBLIC_KEYS")
	@NotNull
	private byte[] combinedControlComponentPublicKeys;

	@Lob
	@Column(name = "ELECTORAL_BOARD_PUBLIC_KEY")
	@NotNull
	private byte[] electoralBoardPublicKey;

	@Lob
	@Column(name = "ELECTION_PUBLIC_KEY")
	@NotNull
	private byte[] electionPublicKey;

	@Lob
	@Column(name = "CHOICE_RETURN_CODES_ENCRYPTION_PUBLIC_KEY")
	@NotNull
	private byte[] choiceReturnCodesEncryptionPublicKey;

	@Column(name = "START_TIME")
	@NotNull
	private LocalDateTime startTime;

	@Column(name = "FINISH_TIME")
	@NotNull
	private LocalDateTime finishTime;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	@NotNull
	private Integer changeControlId;

	public ElectionEventEntity getElectionEventEntity() {
		return electionEventEntity;
	}

	public void setElectionEventEntity(
			final ElectionEventEntity electionEventEntity) {
		this.electionEventEntity = electionEventEntity;
	}

	public byte[] getCombinedControlComponentPublicKeys() {
		return combinedControlComponentPublicKeys;
	}

	public void setCombinedControlComponentPublicKeys(final byte[] combinedControlComponentPublicKeys) {
		this.combinedControlComponentPublicKeys = combinedControlComponentPublicKeys;
	}

	public byte[] getElectoralBoardPublicKey() {
		return electoralBoardPublicKey;
	}

	public void setElectoralBoardPublicKey(final byte[] electoralBoardPublicKey) {
		this.electoralBoardPublicKey = electoralBoardPublicKey;
	}

	public byte[] getElectionPublicKey() {
		return electionPublicKey;
	}

	public void setElectionPublicKey(final byte[] electionPublicKey) {
		this.electionPublicKey = electionPublicKey;
	}

	public byte[] getChoiceReturnCodesEncryptionPublicKey() {
		return choiceReturnCodesEncryptionPublicKey;
	}

	public void setChoiceReturnCodesEncryptionPublicKey(final byte[] choiceReturnCodesEncryptionPublicKey) {
		this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(final LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getFinishTime() {
		return finishTime;
	}

	public void setFinishTime(final LocalDateTime finishTime) {
		this.finishTime = finishTime;
	}

	public Integer getChangeControlId() {
		return changeControlId;
	}

	public void setChangeControlId(final Integer changeControlId) {
		this.changeControlId = changeControlId;
	}
}
