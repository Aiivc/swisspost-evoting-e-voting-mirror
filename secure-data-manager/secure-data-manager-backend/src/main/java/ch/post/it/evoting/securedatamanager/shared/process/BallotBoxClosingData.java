/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;

/**
 * The immutable data defining when a ballot box closes for mixing.
 *
 * @param id          the ballot box id. Must be a valid UUID.
 * @param finishTime  the ballot box finish time. Must be non-null.
 * @param test        whether the ballot box is a test ballot box.
 * @param gracePeriod the ballot box grace period in seconds. Must be a valid grace period.
 */
public record BallotBoxClosingData(String id, LocalDateTime finishTime, boolean test, int gracePeriod) {

	public BallotBoxClosingData {
		validateUUID(id);
		checkNotNull(finishTime);
		validate(gracePeriod);
	}

	static BallotBoxClosingData from(final BallotBoxEntity ballotBoxEntity) {
		checkNotNull(ballotBoxEntity);

		return new BallotBoxClosingData(ballotBoxEntity.getBallotBoxId(), ballotBoxEntity.getFinishTime(), ballotBoxEntity.isTest(),
				ballotBoxEntity.getGracePeriod());
	}
}
