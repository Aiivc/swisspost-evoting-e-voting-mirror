/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Summary of the pre-configuration step.
 */
public class PreconfigureSummary {

	private final GqGroup encryptionGroup;
	private final String seed;
	private final int maximumNumberOfVotingOptions;
	private final int maximumNumberOfSelections;
	private final int maximumNumberOfWriteInsPlusOne;
	private final List<VerificationCardSetSummary> verificationCardSets;

	/**
	 * @param encryptionGroup                the encryption group.
	 * @param seed                           the seed.
	 * @param maximumNumberOfVotingOptions   the maximum number of voting options.
	 * @param maximumNumberOfSelections      the maximum number of selections.
	 * @param maximumNumberOfWriteInsPlusOne the maximum number of write-ins plus one.
	 * @param verificationCardSets           the verification card sets.
	 */
	private PreconfigureSummary(final GqGroup encryptionGroup, final String seed, final int maximumNumberOfVotingOptions,
			final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne,
			final List<VerificationCardSetSummary> verificationCardSets) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.seed = checkNotNull(seed);
		checkArgument(maximumNumberOfVotingOptions > 0, "The maximum number of voting options must be greater than 0.");
		this.maximumNumberOfVotingOptions = maximumNumberOfVotingOptions;
		checkArgument(maximumNumberOfSelections > 0, "The maximum number of selections must be greater than 0.");
		this.maximumNumberOfSelections = maximumNumberOfSelections;
		checkArgument(maximumNumberOfWriteInsPlusOne > 0, "The maximum number of write-ins plus one must be greater than 0.");
		this.maximumNumberOfWriteInsPlusOne = maximumNumberOfWriteInsPlusOne;
		this.verificationCardSets = checkNotNull(verificationCardSets);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getSeed() {
		return seed;
	}

	public int getMaximumNumberOfVotingOptions() {
		return maximumNumberOfVotingOptions;
	}

	public int getMaximumNumberOfSelections() {
		return maximumNumberOfSelections;
	}

	public int getMaximumNumberOfWriteInsPlusOne() {
		return maximumNumberOfWriteInsPlusOne;
	}

	public List<VerificationCardSetSummary> getVerificationCardSets() {
		return verificationCardSets;
	}

	public static class Builder {
		private GqGroup encryptionGroup;
		private String seed;
		private int maximumNumberOfVotingOptions;
		private int maximumNumberOfSelections;
		private int maximumNumberOfWriteInsPlusOne;
		private List<VerificationCardSetSummary> verificationCardSets;

		public Builder withEncryptionGroup(final GqGroup encryptionGroup) {
			this.encryptionGroup = encryptionGroup;
			return this;
		}

		public Builder withSeed(final String seed) {
			this.seed = seed;
			return this;
		}

		public Builder withMaximumNumberOfVotingOptions(final int maximumNumberOfVotingOptions) {
			this.maximumNumberOfVotingOptions = maximumNumberOfVotingOptions;
			return this;
		}

		public Builder withMaximumNumberOfSelections(final int maximumNumberOfSelections) {
			this.maximumNumberOfSelections = maximumNumberOfSelections;
			return this;
		}

		public Builder withMaximumNumberOfWriteInsPlusOne(final int maximumNumberOfWriteInsPlusOne) {
			this.maximumNumberOfWriteInsPlusOne = maximumNumberOfWriteInsPlusOne;
			return this;
		}

		public Builder withVerificationCardSets(final List<VerificationCardSetSummary> verificationCardSets) {
			this.verificationCardSets = verificationCardSets;
			return this;
		}

		public PreconfigureSummary build() {
			return new PreconfigureSummary(encryptionGroup, seed, maximumNumberOfVotingOptions, maximumNumberOfSelections,
					maximumNumberOfWriteInsPlusOne, verificationCardSets);
		}
	}
}
