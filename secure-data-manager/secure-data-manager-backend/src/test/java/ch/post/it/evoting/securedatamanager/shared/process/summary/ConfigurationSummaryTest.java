/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.common.ExtendedAuthenticationFactorType;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.PreconfigureSummary;

class ConfigurationSummaryTest {

	private String contestId;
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

	@BeforeEach
	void setUp() {
		final SummaryGenerator summaryGenerator = new SummaryGenerator();
		final ConfigurationSummary configurationSummary = summaryGenerator.generateConfigurationSummary();
		contestId = configurationSummary.getContestIdentification();
		contestDescription = configurationSummary.getContestDescription();
		contestDate = configurationSummary.getContestDate();
		electionEventSeed = configurationSummary.getElectionEventSeed();
		evotingFromDate = configurationSummary.getEvotingFromDate();
		evotingToDate = configurationSummary.getEvotingToDate();
		gracePeriod = configurationSummary.getGracePeriod();
		voterTotal = configurationSummary.getVoterTotal();
		extendedAuthenticationFactorType = configurationSummary.getExtendedAuthenticationFactorType();
		electoralBoard = configurationSummary.getElectoralBoard();
		electionGroups = configurationSummary.getElectionGroups();
		votes = configurationSummary.getVotes();
		presentationGroups = configurationSummary.getPresentationGroups();
		authorizations = configurationSummary.getAuthorizations();
		preconfigureSummary = configurationSummary.getPreconfigureSummary();
		configurationSignature = configurationSummary.getConfigurationSignature();
	}

	@Test
	@DisplayName("should create instance with valid inputs")
	void shouldCreateInstanceWithValidInputs() {
		assertDoesNotThrow(() -> new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature)
				.build());
	}

	@Test
	@DisplayName("should create instance with null preconfigure summary")
	void shouldCreateInstanceWithNullPreconfigureSummary() {
		assertDoesNotThrow(() -> new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(null)
				.setConfigurationSignature(configurationSignature)
				.build());
	}

	@Test
	@DisplayName("should throw exception when contestIdentification is null")
	void shouldThrowExceptionWhenContestIdentificationIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(null)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when contestDescription is null")
	void shouldThrowExceptionWhenContestDescriptionIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(null)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when contestDate is null")
	void shouldThrowExceptionWhenContestDateIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(null)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when electionEventSeed is null")
	void shouldThrowExceptionWhenElectionEventSeedIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(null)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when evotingFromDate is null")
	void shouldThrowExceptionWhenEvotingFromDateIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(null)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when evotingToDate is null")
	void shouldThrowExceptionWhenEvotingToDateIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(null)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when evotingFromDate is after evotingToDate")
	void shouldThrowExceptionWhenEvotingFromDateIsAfterEvotingToDate() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingToDate.plusSeconds(1))
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The evotingFromDate must be strictly before the evotingToDate.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when evotingFromDate equals evotingToDate")
	void shouldThrowExceptionWhenEvotingFromDateEqualsEvotingToDate() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingFromDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The evotingFromDate must be strictly before the evotingToDate.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when gracePeriod is negative")
	void shouldThrowExceptionWhenGracePeriodIsNegative() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(-40)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "The grace period must be positive.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when voterTotal is zero")
	void shouldThrowExceptionWhenVoterTotalIsZero() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(0)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "There must be at least one voter.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when voterTotal is negative")
	void shouldThrowExceptionWhenVoterTotalIsNegative() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(-5)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expected = "There must be at least one voter.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when extendedAuthenticationType is null")
	void shouldThrowExceptionWhenExtendedAuthenticationTypeIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(null)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when electoralBoard is null")
	void shouldThrowExceptionWhenElectoralBoardIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(null)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when electionGroups is null")
	void shouldThrowExceptionWhenElectionGroupsIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(null)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when votes is null")
	void shouldThrowExceptionWhenVotesIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(null)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when presentation groups is null")
	void shouldThrowExceptionWhenPresentationGroupsIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(null)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when authorizations is null")
	void shouldThrowExceptionWhenAuthorizationsIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(null)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(configurationSignature);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("should throw exception when configurationSignature is null")
	void shouldThrowExceptionWhenConfigurationSignatureIsNull() {
		final ConfigurationSummary.Builder builder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestId)
				.setContestDescription(contestDescription)
				.setContestDate(contestDate)
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(evotingFromDate)
				.setEvotingToDate(evotingToDate)
				.setGracePeriod(gracePeriod)
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoard)
				.setElectionGroups(electionGroups)
				.setVotes(votes)
				.setPresentationGroups(presentationGroups)
				.setAuthorizations(authorizations)
				.setPreconfigureSummary(preconfigureSummary)
				.setConfigurationSignature(null);
		assertThrows(NullPointerException.class, builder::build);
	}
}
