/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;

@Entity
@Table(name = "BALLOT_BOX_STATE")
public class BallotBoxStateEntity {

	@Id
	@Column(name = "BALLOT_BOX_ID")
	private String ballotBoxId;

	@Enumerated(EnumType.STRING)
	private BallotBoxStatus status = BallotBoxStatus.MIXING_NOT_STARTED;

	private LocalDateTime statusDate = LocalDateTimeUtils.now();

	@Version
	private Integer changeControlId;

	protected BallotBoxStateEntity() {
		// Intentionally left blank.
	}

	public BallotBoxStateEntity(final String ballotBoxId) {
		this.ballotBoxId = validateUUID(ballotBoxId);
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public BallotBoxStatus getStatus() {
		return status;
	}

	public LocalDateTime getStatusDate() {
		return statusDate;
	}

	/**
	 * Updates the status to the provided status. Subsequently, this method also updates the status date to {@link LocalDateTimeUtils#now}.
	 * <p>
	 * The update is restricted to the mixing lifecycle statuses ({@link BallotBoxStatus#MIXING}, {@link BallotBoxStatus#MIXED} and
	 * {@link BallotBoxStatus#MIXING_ERROR}), the only transitions this entity currently supports. The other {@link BallotBoxStatus} values are
	 * rejected.
	 *
	 * @param status the status to be set. Must be non-null.
	 * @throws NullPointerException     if the provided status is null.
	 * @throws IllegalArgumentException if the provided status is not one of {@link BallotBoxStatus#MIXING}, {@link BallotBoxStatus#MIXED}, or
	 *                                  {@link BallotBoxStatus#MIXING_ERROR}.
	 */
	public void updateStatus(final BallotBoxStatus status) {
		checkNotNull(status);
		checkArgument(BallotBoxStatus.MIXING.equals(status) || BallotBoxStatus.MIXED.equals(status) || BallotBoxStatus.MIXING_ERROR.equals(status),
				"The ballot box status can only be updated to MIXING, MIXED or MIXING_ERROR. [status: %s]", status);

		this.status = status;
		this.statusDate = LocalDateTimeUtils.now();
	}
}
