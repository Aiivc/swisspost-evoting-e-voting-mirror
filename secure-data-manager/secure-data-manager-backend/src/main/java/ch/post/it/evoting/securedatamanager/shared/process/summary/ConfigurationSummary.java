/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateLanguageMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.common.ExtendedAuthenticationFactorType;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.PreconfigureSummary;

public class ConfigurationSummary {

	private final String contestIdentification;
	private final ImmutableMap<String, String> contestDescription;
	private final LocalDate contestDate;
	private final String electionEventSeed;
	private final LocalDateTime evotingFromDate;
	private final LocalDateTime evotingToDate;
	private final int gracePeriod;
	private final int voterTotal;
	private final ExtendedAuthenticationFactorType extendedAuthenticationFactorType;
	private final ElectoralBoardSummary electoralBoard;
	private final ImmutableList<ElectionGroupSummary> electionGroups;
	private final ImmutableList<VoteSummary> votes;
	private final ImmutableList<PresentationGroupSummary> presentationGroups;
	private final ImmutableList<AuthorizationSummary> authorizations;
	private final PreconfigureSummary preconfigureSummary;
	private final String configurationSignature;

	private ConfigurationSummary(final String contestIdentification,
			final ImmutableMap<String, String> contestDescription,
			final LocalDate contestDate,
			final String electionEventSeed,
			final LocalDateTime evotingFromDate,
			final LocalDateTime evotingToDate,
			final int gracePeriod,
			final int voterTotal,
			final ExtendedAuthenticationFactorType extendedAuthenticationFactorType,
			final ElectoralBoardSummary electoralBoard,
			final ImmutableList<ElectionGroupSummary> electionGroups,
			final ImmutableList<VoteSummary> votes,
			final ImmutableList<PresentationGroupSummary> presentationGroups,
			final ImmutableList<AuthorizationSummary> authorizations,
			final PreconfigureSummary preconfigureSummary,
			final String configurationSignature) {
		this.contestIdentification = validateXsToken(contestIdentification);
		validateLanguageMap(checkNotNull(contestDescription).entrySet().stream()
				.collect(ImmutableMap.toImmutableMap(entry -> Language.valueOfInsensitive(entry.key()), ImmutableMap.Entry::value)));
		this.contestDescription = contestDescription;
		this.contestDate = checkNotNull(contestDate);
		this.electionEventSeed = validateSeed(electionEventSeed);
		checkNotNull(evotingFromDate);
		checkNotNull(evotingToDate);
		checkArgument(evotingFromDate.isBefore(evotingToDate),
				"The evotingFromDate must be strictly before the evotingToDate.");
		this.evotingFromDate = evotingFromDate;
		this.evotingToDate = evotingToDate;
		checkArgument(gracePeriod >= 0, "The grace period must be positive.");
		this.gracePeriod = gracePeriod;
		checkArgument(voterTotal > 0, "There must be at least one voter.");
		this.voterTotal = voterTotal;
		this.extendedAuthenticationFactorType = checkNotNull(extendedAuthenticationFactorType);
		this.electoralBoard = checkNotNull(electoralBoard);
		this.electionGroups = checkNotNull(electionGroups);
		this.votes = checkNotNull(votes);
		this.presentationGroups = checkNotNull(presentationGroups);
		this.authorizations = checkNotNull(authorizations);
		this.preconfigureSummary = preconfigureSummary;
		this.configurationSignature = checkNotNull(configurationSignature);
	}

	public String getContestIdentification() {
		return contestIdentification;
	}

	public ImmutableMap<String, String> getContestDescription() {
		return contestDescription;
	}

	public LocalDate getContestDate() {
		return contestDate;
	}

	public String getElectionEventSeed() {
		return electionEventSeed;
	}

	public LocalDateTime getEvotingFromDate() {
		return evotingFromDate;
	}

	public LocalDateTime getEvotingToDate() {
		return evotingToDate;
	}

	public int getGracePeriod() {
		return gracePeriod;
	}

	public int getVoterTotal() {
		return voterTotal;
	}

	public ExtendedAuthenticationFactorType getExtendedAuthenticationFactorType() {
		return extendedAuthenticationFactorType;
	}

	public ElectoralBoardSummary getElectoralBoard() {
		return electoralBoard;
	}

	public ImmutableList<ElectionGroupSummary> getElectionGroups() {
		return electionGroups;
	}

	public ImmutableList<VoteSummary> getVotes() {
		return votes;
	}

	public ImmutableList<PresentationGroupSummary> getPresentationGroups() {
		return presentationGroups;
	}

	public ImmutableList<AuthorizationSummary> getAuthorizations() {
		return authorizations;
	}

	public PreconfigureSummary getPreconfigureSummary() {
		return preconfigureSummary;
	}

	public String getConfigurationSignature() {
		return configurationSignature;
	}

	public static class Builder {
		private String contestIdentification;
		private ImmutableMap<String, String> contestDescription;
		private LocalDate contestDate;
		private String electionEventSeed;
		private LocalDateTime evotingFromDate;
		private LocalDateTime evotingToDate;
		private int gracePeriod;
		private int voterTotal;
		private ExtendedAuthenticationFactorType extendedAuthenticationFactorType;
		private ElectoralBoardSummary electoralBoard;
		private ImmutableList<ElectionGroupSummary> electionGroups;
		private ImmutableList<VoteSummary> votes;
		private ImmutableList<PresentationGroupSummary> presentationGroups;
		private ImmutableList<AuthorizationSummary> authorizations;
		private PreconfigureSummary preconfigureSummary;
		private String configurationSignature;

		public Builder setContestIdentification(final String contestIdentification) {
			this.contestIdentification = contestIdentification;
			return this;
		}

		public Builder setContestDescription(final ImmutableMap<String, String> contest) {
			this.contestDescription = contest;
			return this;
		}

		public Builder setContestDate(final LocalDate contestDate) {
			this.contestDate = contestDate;
			return this;
		}

		public Builder setElectionEventSeed(final String electionEventSeed) {
			this.electionEventSeed = electionEventSeed;
			return this;
		}

		public Builder setEvotingFromDate(final LocalDateTime evotingFromDate) {
			this.evotingFromDate = evotingFromDate;
			return this;
		}

		public Builder setEvotingToDate(final LocalDateTime evotingToDate) {
			this.evotingToDate = evotingToDate;
			return this;
		}

		public Builder setGracePeriod(final int gracePeriod) {
			this.gracePeriod = gracePeriod;
			return this;
		}

		public Builder setVoterTotal(final int voterTotal) {
			this.voterTotal = voterTotal;
			return this;
		}

		public Builder setExtendedAuthenticationFactorType(final ExtendedAuthenticationFactorType extendedAuthenticationFactorType) {
			this.extendedAuthenticationFactorType = extendedAuthenticationFactorType;
			return this;
		}

		public Builder setElectoralBoard(final ElectoralBoardSummary electoralBoard) {
			this.electoralBoard = electoralBoard;
			return this;
		}

		public Builder setElectionGroups(final ImmutableList<ElectionGroupSummary> electionGroups) {
			this.electionGroups = electionGroups;
			return this;
		}

		public Builder setVotes(final ImmutableList<VoteSummary> votes) {
			this.votes = votes;
			return this;
		}

		public Builder setPresentationGroups(final ImmutableList<PresentationGroupSummary> presentationGroups) {
			this.presentationGroups = presentationGroups;
			return this;
		}

		public Builder setAuthorizations(final ImmutableList<AuthorizationSummary> authorizations) {
			this.authorizations = authorizations;
			return this;
		}

		public Builder setPreconfigureSummary(final PreconfigureSummary preconfigureSummary) {
			this.preconfigureSummary = preconfigureSummary;
			return this;
		}

		public Builder setConfigurationSignature(final String configurationSignature) {
			this.configurationSignature = configurationSignature;
			return this;
		}

		public ConfigurationSummary build() {
			return new ConfigurationSummary(contestIdentification, contestDescription, contestDate, electionEventSeed, evotingFromDate, evotingToDate,
					gracePeriod, voterTotal, extendedAuthenticationFactorType, electoralBoard, electionGroups, votes, presentationGroups,
					authorizations, preconfigureSummary, configurationSignature);
		}
	}
}
