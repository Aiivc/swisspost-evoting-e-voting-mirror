/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;

/**
 * Hashable payload representing the result of a CCR exponentiation proofs verification for a specific chunk.
 * <p>
 * The hashable form includes:
 * <ul>
 *     <li>the verification result (true/false)</li>
 *     <li>the control component code shares payloads for the chunk</li>
 * </ul>
 */
public class CCRExponentiationProofsVerificationResultPayload implements HashableList {

	private final boolean result;
	private final ImmutableList<ControlComponentCodeSharesPayload> controlComponentCodeSharesPayloads;

	/**
	 * Creates a payload from a verification result and the control component code shares payloads.
	 *
	 * @param result                              the verification result.
	 * @param controlComponentCodeSharesPayloads the control component code shares payloads for the chunk. Must be non-null and non-empty.
	 */
	public CCRExponentiationProofsVerificationResultPayload(final boolean result,
			final ImmutableList<ControlComponentCodeSharesPayload> controlComponentCodeSharesPayloads) {
		this.result = result;
		this.controlComponentCodeSharesPayloads = checkNotNull(controlComponentCodeSharesPayloads);
		checkArgument(!controlComponentCodeSharesPayloads.isEmpty(), "The control component code shares payloads must not be empty.");
	}

	public boolean isResult() {
		return result;
	}

	public ImmutableList<ControlComponentCodeSharesPayload> getControlComponentCodeSharesPayloads() {
		return controlComponentCodeSharesPayloads;
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(String.valueOf(result)),
				controlComponentCodeSharesPayloads.stream().collect(toHashableList()));
	}

}
