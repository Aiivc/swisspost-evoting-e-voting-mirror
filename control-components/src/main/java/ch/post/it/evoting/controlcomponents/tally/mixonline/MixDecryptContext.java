/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;

public record MixDecryptContext(String electionEventId, String ballotBoxId, int numberOfAllowedWriteInsPlusOne) {

	/**
	 * Constructs a MixDecryptContext object.
	 *
	 * @param electionEventId                ee, the election event Id. Must be a valid UUID.
	 * @param ballotBoxId                    bb, the ballot box Id. Must be a valid UUID
	 * @param numberOfAllowedWriteInsPlusOne delta_hat, the number of allowed write-ins plus one. Must be strictly positive.
	 * @throws NullPointerException      if any of the Ids is null.
	 * @throws IllegalArgumentException  if the number of allowed write-ins plus one is not strictly positive.
	 * @throws FailedValidationException if the election event Id or the ballot box Id are not valid UUIDs.
	 */
	public MixDecryptContext {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkArgument(numberOfAllowedWriteInsPlusOne > 0, "The number of allowed write-ins + 1 must be strictly positive.");
	}

}
