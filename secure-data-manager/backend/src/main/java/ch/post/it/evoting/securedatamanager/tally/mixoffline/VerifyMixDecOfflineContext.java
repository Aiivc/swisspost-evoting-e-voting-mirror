/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

/**
 * Represents the context of the verification of a mix
 */
public record VerifyMixDecOfflineContext(String electionEventId, String ballotBoxId, int numberOfAllowedWriteInsPlusOne) {
	/**
	 * Constructs the context of the VerifyMixDecOffline algorithm.
	 *
	 * @param electionEventId                ee, an election event ID. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    bb, a ballot box ID. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne delta_hat, the number of allowed write-ins + 1 for the given ballot box. Must be strictly positive.
	 */
	public VerifyMixDecOfflineContext {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkArgument(numberOfAllowedWriteInsPlusOne > 0, "The number of allowed write-ins + 1 must be strictly positive.");
	}

}
