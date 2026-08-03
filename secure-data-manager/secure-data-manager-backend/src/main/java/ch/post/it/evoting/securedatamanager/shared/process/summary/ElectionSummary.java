/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateLanguageMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;

public class ElectionSummary {

	private final String electionIdentification;
	private final int electionPosition;
	private final ImmutableMap<String, String> electionDescription;
	private final int electionType;
	private final int primarySecondaryType;
	private final int numberOfMandates;
	private final boolean writeInsAllowed;
	private final int candidateAccumulation;
	private final int numberOfCandidates;
	private final int numberOfNonEmptyLists;
	private final int numberOfUnionLists;

	private ElectionSummary(final String electionIdentification, final int electionPosition, final ImmutableMap<String, String> electionDescription,
			final int electionType, final int primarySecondaryType, final int numberOfMandates, final boolean writeInsAllowed,
			final int candidateAccumulation, final int numberOfCandidates, final int numberOfNonEmptyLists, final int numberOfUnionLists) {
		this.electionIdentification = validateXsToken(electionIdentification);
		checkArgument(electionPosition >= 0, "The election position must be positive.");
		this.electionPosition = electionPosition;
		this.electionDescription = checkNotNull(electionDescription);
		validateLanguageMap(electionDescription.entrySet().stream()
				.collect(ImmutableMap.toImmutableMap(entry -> Language.valueOfInsensitive(entry.key()), ImmutableMap.Entry::value)));
		checkArgument(electionType == 1 || electionType == 2, "The election type must be either 1 or 2.");
		this.electionType = electionType;
		checkArgument(0 <= primarySecondaryType && primarySecondaryType <= 2, "The primary secondary type must be equal to 0, 1 or 2.");
		this.primarySecondaryType = primarySecondaryType;
		checkArgument(numberOfMandates > 0, "The number of mandates must be strictly positive.");
		this.numberOfMandates = numberOfMandates;
		this.writeInsAllowed = writeInsAllowed;
		checkArgument(candidateAccumulation >= 0, "The candidate accumulation must be positive.");
		this.candidateAccumulation = candidateAccumulation;
		checkArgument(numberOfCandidates >= 1, "The number of candidates must be greater or equal to 1.");
		this.numberOfCandidates = numberOfCandidates;
		checkArgument(numberOfNonEmptyLists >= 0, "The number of non-empty lists must be positive.");
		this.numberOfNonEmptyLists = numberOfNonEmptyLists;
		checkArgument(numberOfUnionLists >= 0, "The number of union lists must be positive.");
		this.numberOfUnionLists = numberOfUnionLists;
	}

	public String getElectionIdentification() {
		return electionIdentification;
	}

	public int getElectionPosition() {
		return electionPosition;
	}

	public ImmutableMap<String, String> getElectionDescription() {
		return electionDescription;
	}

	public int getElectionType() {
		return electionType;
	}

	public int getPrimarySecondaryType() {
		return primarySecondaryType;
	}

	public int getNumberOfMandates() {
		return numberOfMandates;
	}

	public boolean isWriteInsAllowed() {
		return writeInsAllowed;
	}

	public int getCandidateAccumulation() {
		return candidateAccumulation;
	}

	public int getNumberOfCandidates() {
		return numberOfCandidates;
	}

	public int getNumberOfNonEmptyLists() {
		return numberOfNonEmptyLists;
	}

	public int getNumberOfUnionLists() {
		return numberOfUnionLists;
	}

	public static class Builder {

		private String electionIdentification;
		private int electionPosition;
		private ImmutableMap<String, String> electionDescription;
		private int electionType;
		private int primarySecondaryType;
		private int numberOfMandates;
		private boolean writeInsAllowed;
		private int candidateAccumulation;
		private int numberOfCandidates;
		private int numberOfNonEmptyLists;
		private int numberOfUnionLists;

		public Builder setElectionIdentification(final String electionIdentification) {
			this.electionIdentification = electionIdentification;
			return this;
		}

		public Builder setElectionPosition(final int position) {
			this.electionPosition = position;
			return this;
		}

		public Builder setElectionDescription(final ImmutableMap<String, String> electionDescription) {
			this.electionDescription = electionDescription;
			return this;
		}

		public Builder setElectionType(final int electionType) {
			this.electionType = electionType;
			return this;
		}

		/**
		 * Sets the primary secondary type.
		 *
		 * @param primarySecondaryType the primary secondary type. 1 if primary, 2 if secondary, 0 if none.
		 */
		public Builder setPrimarySecondaryType(final int primarySecondaryType) {
			this.primarySecondaryType = primarySecondaryType;
			return this;
		}

		public Builder setNumberOfMandates(final int numberOfMandates) {
			this.numberOfMandates = numberOfMandates;
			return this;
		}

		public Builder setWriteInsAllowed(final boolean writeInsAllowed) {
			this.writeInsAllowed = writeInsAllowed;
			return this;
		}

		public Builder setCandidateAccumulation(final int candidateAccumulation) {
			this.candidateAccumulation = candidateAccumulation;
			return this;
		}

		public Builder setNumberOfCandidates(final int numberOfCandidates) {
			this.numberOfCandidates = numberOfCandidates;
			return this;
		}

		public Builder setNumberOfNonEmptyLists(final int numberOfNonEmptyLists) {
			this.numberOfNonEmptyLists = numberOfNonEmptyLists;
			return this;
		}

		public Builder setNumberOfUnionLists(final int numberOfUnionLists) {
			this.numberOfUnionLists = numberOfUnionLists;
			return this;
		}

		public ElectionSummary build() {
			return new ElectionSummary(electionIdentification, electionPosition, electionDescription, electionType, primarySecondaryType,
					numberOfMandates, writeInsAllowed, candidateAccumulation, numberOfCandidates, numberOfNonEmptyLists, numberOfUnionLists);
		}
	}
}
