/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.election.AbstentionGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the context values needed by the GenCMTable algorithm.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Non-null.</li>
 *     <li>ee, the election event ID. Non-null and a valid UUID.</li>
 *     <li>vc, the vector of verification card ids. Non-null and a list of valid UUIDs.</li>
 *     <li>&tau;, the list of correctness information. Non-null.</li>
 *     <li>n<sub>max</sub>, the maximum number of voting options. In range [1, n<sub>sup</sub>].</li>
 *     <li>pg, the presentation groups mapping (elections &rarr; group index). Non-null.</li>
 *     <li>ag, the abstention groups vector. Non-null.</li>
 *     <li>pTable, the primes mapping table. Non-null.</li>
 * </ul>
 */
public class GenCMTableContext {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final ImmutableList<String> verificationCardIds;
	private final ImmutableList<CorrectnessInformation> correctnessInformation;
	private final int maximumNumberOfVotingOptions;
	private final PresentationGroupsVector presentationGroups;
	private final AbstentionGroupsVector abstentionGroups;
	private final PrimesMappingTable primesMappingTable;

	private GenCMTableContext(final GqGroup encryptionGroup, final String electionEventId, final ImmutableList<String> verificationCardIds,
			final ImmutableList<CorrectnessInformation> correctnessInformation, final int maximumNumberOfVotingOptions,
			final PresentationGroupsVector presentationGroups, final AbstentionGroupsVector abstentionGroups,
			final PrimesMappingTable primesMappingTable) {
		this.encryptionGroup = encryptionGroup;
		this.electionEventId = electionEventId;
		this.verificationCardIds = verificationCardIds;
		this.correctnessInformation = correctnessInformation;
		this.maximumNumberOfVotingOptions = maximumNumberOfVotingOptions;
		this.presentationGroups = presentationGroups;
		this.abstentionGroups = abstentionGroups;
		this.primesMappingTable = primesMappingTable;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public ImmutableList<String> getVerificationCardIds() {
		return verificationCardIds;
	}

	public ImmutableList<CorrectnessInformation> getCorrectnessInformation() {
		return correctnessInformation;
	}

	public int getMaximumNumberOfVotingOptions() {
		return maximumNumberOfVotingOptions;
	}

	public PresentationGroupsVector getPresentationGroups() {
		return presentationGroups;
	}

	public AbstentionGroupsVector getAbstentionGroups() {
		return abstentionGroups;
	}

	public PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final GenCMTableContext that = (GenCMTableContext) o;
		return maximumNumberOfVotingOptions == that.maximumNumberOfVotingOptions && encryptionGroup.equals(that.encryptionGroup)
				&& electionEventId.equals(that.electionEventId) && verificationCardIds.equals(that.verificationCardIds)
				&& correctnessInformation.equals(that.correctnessInformation) && presentationGroups.equals(that.presentationGroups)
				&& abstentionGroups.equals(that.abstentionGroups) && primesMappingTable.equals(that.primesMappingTable);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, verificationCardIds, correctnessInformation, maximumNumberOfVotingOptions,
				presentationGroups, abstentionGroups, primesMappingTable);
	}

	public static class Builder {

		private GqGroup encryptionGroup;
		private String electionEventId;
		private ImmutableList<String> verificationCardIds;
		private ImmutableList<CorrectnessInformation> correctnessInformation;
		private int maximumNumberOfVotingOptions;
		private PresentationGroupsVector presentationGroups;
		private AbstentionGroupsVector abstentionGroups;
		private PrimesMappingTable primesMappingTable;

		public Builder setEncryptionGroup(final GqGroup encryptionGroup) {
			this.encryptionGroup = encryptionGroup;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardIds(final ImmutableList<String> verificationCardIds) {
			this.verificationCardIds = verificationCardIds;
			return this;
		}

		public Builder setCorrectnessInformation(final ImmutableList<CorrectnessInformation> correctnessInformation) {
			this.correctnessInformation = correctnessInformation;
			return this;
		}

		public Builder setMaximumNumberOfVotingOptions(final int maximumNumberOfVotingOptions) {
			this.maximumNumberOfVotingOptions = maximumNumberOfVotingOptions;
			return this;
		}

		public Builder setPresentationGroups(final PresentationGroupsVector presentationGroups) {
			this.presentationGroups = presentationGroups;
			return this;
		}

		public Builder setAbstentionGroups(final AbstentionGroupsVector abstentionGroups) {
			this.abstentionGroups = abstentionGroups;
			return this;
		}

		public Builder setPrimesMappingTable(final PrimesMappingTable primesMappingTable) {
			this.primesMappingTable = primesMappingTable;
			return this;
		}

		/**
		 * Creates the GenCMTableContext. All fields must have been set and be non-null.
		 *
		 * @throws NullPointerException      if any of the fields is null or {@code correctnessInformation} contains any null.
		 * @throws IllegalArgumentException  if
		 *                                   <ul>
		 *                                       <li>The {@code encryptionGroup} and {@code setupSecretKey} do not have the same group order.</li>
		 *                                       <li>The {@code correctnessInformation} is not in range [1, {@value Constants#MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS}].</li>
		 *                                       <li>The {@code maximumNumberOfVotingOptions} is not in range [1, {@value Constants#MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS}].</li>
		 *                                   </ul>
		 * @throws FailedValidationException if the {@code electionEventId} or {@code verificationCardIds} do not comply with the UUID format.
		 */
		public GenCMTableContext build() {
			checkNotNull(encryptionGroup);
			validateUUID(electionEventId);
			checkNotNull(verificationCardIds).forEach(Validations::validateUUID);
			checkArgument(hasNoDuplicates(verificationCardIds), "All verificationCardIds must be unique.");
			checkArgument(!verificationCardIds.isEmpty(), "The vector of verification card Ids must have at least one element.");

			checkNotNull(correctnessInformation);
			checkArgument(!correctnessInformation.isEmpty(), "The correctness information must not be empty.");
			checkArgument(correctnessInformation.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS,
					"The correctness information must be smaller or equal to the maximum supported number of voting options. [n: %s, n_sup: %s]",
					correctnessInformation.size(), MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);

			checkArgument(maximumNumberOfVotingOptions > 0, "The maximum number of voting options must be strictly positive.");
			checkArgument(maximumNumberOfVotingOptions <= MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS,
					"The maximum number of voting options must be smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
					maximumNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);

			checkNotNull(presentationGroups);
			checkNotNull(abstentionGroups);
			checkNotNull(primesMappingTable);

			return new GenCMTableContext(encryptionGroup, electionEventId, verificationCardIds, correctnessInformation, maximumNumberOfVotingOptions,
					presentationGroups, abstentionGroups, primesMappingTable);
		}
	}
}
