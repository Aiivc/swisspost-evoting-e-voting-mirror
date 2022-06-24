/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;

/**
 * Regroups the context values needed by the VerifyVotingClientProofs algorithm.
 *
 * <ul>
 * <li>ee, the election event id. Not null.</li>
 * <li>psi, the number of selectable voting options. In range [1, 120].</li>
 * <li>delta_hat, the number of allowed write-ins + 1. Strictly positive.</li>
 * </ul>
 */
public class VerifyVotingClientProofsContext {

	private final String electionEventId;
	private final int numberOfSelectableVotingOptions;
	private final int numberOfAllowedWriteInsPlusOne;

	private VerifyVotingClientProofsContext(final String electionEventId, final int numberOfSelectableVotingOptions,
			final int numberOfAllowedWriteInsPlusOne) {
		this.electionEventId = electionEventId;
		this.numberOfSelectableVotingOptions = numberOfSelectableVotingOptions;
		this.numberOfAllowedWriteInsPlusOne = numberOfAllowedWriteInsPlusOne;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public int getNumberOfSelectableVotingOptions() {
		return numberOfSelectableVotingOptions;
	}

	public int getNumberOfAllowedWriteInsPlusOne() {
		return numberOfAllowedWriteInsPlusOne;
	}

	public static class Builder {

		private String electionEventId;
		private int numberOfSelectableVotingOptions;
		private int numberOfAllowedWriteInsPlusOne;

		public VerifyVotingClientProofsContext.Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public VerifyVotingClientProofsContext.Builder setNumberOfSelectableVotingOptions(final int numberOfSelectableVotingOptions) {
			this.numberOfSelectableVotingOptions = numberOfSelectableVotingOptions;
			return this;
		}

		public VerifyVotingClientProofsContext.Builder setNumberOfAllowedWriteInsPlusOne(final int numberOfAllowedWriteInsPlusOne) {
			this.numberOfAllowedWriteInsPlusOne = numberOfAllowedWriteInsPlusOne;
			return this;
		}

		/**
		 * Creates a VerifyVotingClientProofsContext object.
		 *
		 * @throws NullPointerException      if the election event id is null.
		 * @throws FailedValidationException if the election event id is not a valid UUID.
		 * @throws IllegalArgumentException  if
		 *                                   <ul>
		 *                                       <li>the number of selectable voting options is not in the range [1, 120].</li>
		 *                                       <li>the number of allowed write-ins + 1 is smaller or equal to 0.</li>
		 *                                   </ul>
		 */
		public VerifyVotingClientProofsContext build() {
			validateUUID(electionEventId);

			final int psi = numberOfSelectableVotingOptions;
			final int delta_hat = numberOfAllowedWriteInsPlusOne;

			checkArgument(psi >= 1, "The number of selectable voting options should be greater or equal to one. [psi: %s]", psi);
			checkArgument(psi <= MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS,
					"The number of selectable voting options should be smaller or equal to %s. [psi: %s]",
					MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS, psi);
			checkArgument(0 < delta_hat, "The number of allowed write ins plus one must be a strictly positive number. [delta_hat: %s]", delta_hat);

			return new VerifyVotingClientProofsContext(electionEventId, numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne);
		}
	}

}
