/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure;

public class VerificationCardSetSummary {

	private final String verificationCardSetAlias;
	private final boolean testBallotBox;
	private final int numberOfEligibleVoters;
	private final int numberOfVotingOptions;
	private final int gracePeriod;

	private VerificationCardSetSummary(final String verificationCardSetAlias, final boolean testBallotBox, final int numberOfEligibleVoters,
			final int numberOfVotingOptions, final int gracePeriod) {
		this.verificationCardSetAlias = verificationCardSetAlias;
		this.testBallotBox = testBallotBox;
		this.numberOfEligibleVoters = numberOfEligibleVoters;
		this.numberOfVotingOptions = numberOfVotingOptions;
		this.gracePeriod = gracePeriod;
	}

	public String getVerificationCardSetAlias() {
		return verificationCardSetAlias;
	}

	public boolean isTestBallotBox() {
		return testBallotBox;
	}

	public int getNumberOfEligibleVoters() {
		return numberOfEligibleVoters;
	}

	public int getNumberOfVotingOptions() {
		return numberOfVotingOptions;
	}

	public int getGracePeriod() {
		return gracePeriod;
	}

	public static class Builder {
		private String verificationCardSetAlias;
		private boolean testBallotBox;
		private int numberOfEligibleVoters;
		private int numberOfVotingOptions;
		private int gracePeriod;

		public Builder setVerificationCardSetAlias(final String verificationCardSetAlias) {
			this.verificationCardSetAlias = verificationCardSetAlias;
			return this;
		}

		public Builder setTestBallotBox(final boolean testBallotBox) {
			this.testBallotBox = testBallotBox;
			return this;
		}

		public Builder setNumberOfEligibleVoters(final int numberOfEligibleVoters) {
			this.numberOfEligibleVoters = numberOfEligibleVoters;
			return this;
		}

		public Builder setNumberOfVotingOptions(final int numberOfVotingOptions) {
			this.numberOfVotingOptions = numberOfVotingOptions;
			return this;
		}

		public Builder setGracePeriod(final int gracePeriod) {
			this.gracePeriod = gracePeriod;
			return this;
		}

		public VerificationCardSetSummary build() {
			return new VerificationCardSetSummary(verificationCardSetAlias, testBallotBox, numberOfEligibleVoters, numberOfVotingOptions,
					gracePeriod);
		}
	}
}
