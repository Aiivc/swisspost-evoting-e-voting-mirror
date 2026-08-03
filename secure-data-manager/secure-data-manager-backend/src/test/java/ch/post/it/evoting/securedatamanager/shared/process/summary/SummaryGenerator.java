/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateUtils;
import ch.post.it.evoting.evotinglibraries.domain.common.ExtendedAuthenticationFactorType;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.PreconfigureSummary;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.VerificationCardSetSummary;

public class SummaryGenerator {

	private static final Random random = createRandom();

	public ConfigurationSummary generateConfigurationSummary() {
		final String identification = "contest-id";
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "Wahl",
				Language.FR.name(), "Élection",
				Language.IT.name(), "Elezione",
				Language.RM.name(), "Votaziun"
		);
		final LocalDate contestDate = LocalDateUtils.now();
		final String electionEventSeed = "NE_20241112_TT01";
		final LocalDateTime evotingFromDate = LocalDateTimeUtils.now();
		final LocalDateTime evotingToDate = evotingFromDate.plusSeconds(600);
		final int gracePeriod = 900;
		final int voterTotal = random.genRandomInteger(100) + 1;
		final ExtendedAuthenticationFactorType extendedAuthenticationFactorType = ExtendedAuthenticationFactorType.BIRTH_DATE;
		final ElectoralBoardSummary electoralBoard = generateElectoralBoardSummary();
		final ImmutableList<ElectionGroupSummary> electionGroups = Stream.generate(this::generateElectionGroupSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<VoteSummary> votes = Stream.generate(this::generateVoteSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<PresentationGroupSummary> presentationGroups = Stream.generate(this::generatePresentationGroupSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<AuthorizationSummary> authorizations = Stream.generate(this::generateAuthorizationSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());
		final PreconfigureSummary preconfigureSummary = generatePreconfigureSummary();
		final String configurationSignature = "configuration-signature";

		return new ConfigurationSummary.Builder()
				.setContestIdentification(identification)
				.setContestDescription(description)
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
				.build();
	}

	public ElectoralBoardSummary generateElectoralBoardSummary() {
		final String identification = "electoral-board-id";
		final String electoralBoardName = "electoral board name";
		final String description = "electoral board description";
		final ImmutableList<String> members = IntStream.range(0, random.genRandomInteger(3) + 1)
				.mapToObj(i -> String.format("EB%d", i))
				.collect(ImmutableList.toImmutableList());

		return new ElectoralBoardSummary.Builder()
				.setElectoralBoardIdentification(identification)
				.setElectoralBoardName(electoralBoardName)
				.setElectoralBoardDescription(description)
				.setElectoralBoardMembers(members)
				.build();
	}

	public ElectionGroupSummary generateElectionGroupSummary() {
		final String identification = "election-group-id";
		final int position = random.genRandomInteger(10) + 1;
		final ImmutableList<AuthorizationSummary> authorizations = Stream.generate(this::generateAuthorizationSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<ElectionSummary> elections = Stream.generate(this::generateElectionSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());

		return new ElectionGroupSummary(identification, position, elections, authorizations);
	}

	public AuthorizationSummary generateAuthorizationSummary() {
		final String identification = "authorization-id";
		final String authorizationName = "authorization name";
		final boolean isTest = random.genRandomInteger(10) % 2 == 0;
		final LocalDateTime fromDate = LocalDateTimeUtils.now();
		final LocalDateTime toDate = fromDate.plusSeconds(600);
		final long numberOfVoters = random.genRandomInteger(100) + 1;
		final ImmutableList<String> domainOfInfluenceIdentifications = IntStream.range(0, random.genRandomInteger(3) + 1)
				.mapToObj(i -> String.format("domain-of-influence-%s", i))
				.collect(ImmutableList.toImmutableList());

		return new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(identification)
				.setAuthorizationName(authorizationName)
				.setIsTest(isTest)
				.setFromDate(fromDate)
				.setToDate(toDate)
				.setNumberOfVoters(numberOfVoters)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications)
				.build();
	}

	public ElectionSummary generateElectionSummary() {
		final String identification = "election-id";
		final int position = random.genRandomInteger(10) + 1;
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "Beispielwahl",
				Language.FR.name(), "Election",
				Language.IT.name(), "Elezioni",
				Language.RM.name(), "Elecziuns"
		);
		final int electionType = random.genRandomInteger(2) + 1;
		final int primarySecondaryType = random.genRandomInteger(3);
		final int numberOfMandates = random.genRandomInteger(6) + 1;
		final boolean writeInsAllowed = random.genRandomInteger(10) % 2 == 0;
		final int candidateAccumulation = random.genRandomInteger(2);
		final int numberOfCandidates = random.genRandomInteger(7) + 1;
		final int numberOfNonEmptyLists = random.genRandomInteger(3) + 1;
		final int numberOfUnionLists = random.genRandomInteger(3) + 1;

		return new ElectionSummary.Builder()
				.setElectionIdentification(identification)
				.setElectionPosition(position)
				.setElectionDescription(description)
				.setElectionType(electionType)
				.setPrimarySecondaryType(primarySecondaryType)
				.setNumberOfMandates(numberOfMandates)
				.setWriteInsAllowed(writeInsAllowed)
				.setCandidateAccumulation(candidateAccumulation)
				.setNumberOfCandidates(numberOfCandidates)
				.setNumberOfNonEmptyLists(numberOfNonEmptyLists)
				.setNumberOfUnionLists(numberOfUnionLists)
				.build();
	}

	public VoteSummary generateVoteSummary() {
		final String identification = "vote-id";
		final int position = random.genRandomInteger(5);
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "Abstimmung",
				Language.FR.name(), "Vote",
				Language.IT.name(), "Voto",
				Language.RM.name(), "Votaziun"
		);
		final String domainOfInfluence = "domain-of-influence";
		final ImmutableList<AuthorizationSummary> authorizations = Stream.generate(this::generateAuthorizationSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<BallotSummary> ballots = Stream.generate(this::generateBallotSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());

		return new VoteSummary(identification, position, description, domainOfInfluence, authorizations, ballots);
	}

	public BallotSummary generateBallotSummary() {
		final String identification = "ballot-id";
		final int position = random.genRandomInteger(8) + 1;
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "DE: Ballot",
				Language.FR.name(), "FR: Ballot",
				Language.IT.name(), "IT: Ballot",
				Language.RM.name(), "RM: Ballot"
		);
		final ImmutableList<QuestionSummary> questions = Stream.generate(this::generateQuestionSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());

		return new BallotSummary(identification, position, description, questions);
	}

	public QuestionSummary generateQuestionSummary() {
		final int position = random.genRandomInteger(10) + 1;
		final String questionNumber = String.format("%d)", position);
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "DE: Question",
				Language.FR.name(), "FR: Question",
				Language.IT.name(), "IT: Question",
				Language.RM.name(), "RM: Question"
		);
		final ImmutableList<AnswerSummary> answers = Stream.generate(this::generateAnswerSummary)
				.limit(random.genRandomInteger(3) + 1)
				.collect(ImmutableList.toImmutableList());

		return new QuestionSummary(position, questionNumber, description, answers);
	}

	public AnswerSummary generateAnswerSummary() {
		final int position = random.genRandomInteger(10) + 1;
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "Ja",
				Language.FR.name(), "Oui",
				Language.IT.name(), "Sì",
				Language.RM.name(), "Gea"
		);

		return new AnswerSummary(position, description);
	}

	public PresentationGroupSummary generatePresentationGroupSummary() {
		final String identification = "presentation-group-id";
		final int position = random.genRandomInteger(5) + 1;
		final ImmutableMap<String, String> description = ImmutableMap.of(
				Language.DE.name(), "Präsentationsgruppe",
				Language.FR.name(), "Groupe de présentation",
				Language.IT.name(), "Gruppo di presentazione",
				Language.RM.name(), "Gruppa da preschentaziun"
		);
		final ImmutableList<String> voteIdentifications = IntStream.range(0, random.genRandomInteger(3) + 1)
				.mapToObj(i -> String.format("vote-%d", i))
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<String> electionGroupIdentifications = IntStream.range(0, random.genRandomInteger(3) + 1)
				.mapToObj(i -> String.format("election-group-%d", i))
				.collect(ImmutableList.toImmutableList());

		return new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(identification)
				.setPresentationGroupPosition(position)
				.setPresentationGroupDescription(description)
				.setVoteIdentifications(voteIdentifications)
				.setElectionGroupIdentifications(electionGroupIdentifications)
				.build();
	}

	public PreconfigureSummary generatePreconfigureSummary() {
		final GqGroup gqGroup = GroupTestData.getGqGroup();
		final int maximumNumberOfVotingOptions = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS) + 1; // range [1, n_sup]
		final int maximumNumberOfSelections = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1; // range [1, psi_sup]
		final int maximumNumberOfWriteInsPlusOne = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1) + 1; // range [1, delta_sup]
		final ImmutableList<VerificationCardSetSummary> verificationCardSets = Stream.generate(this::generateVerificationCardSetSummary)
				.limit(random.genRandomInteger(5) + 1)
				.collect(ImmutableList.toImmutableList());

		return new PreconfigureSummary.Builder()
				.setEncryptionGroup(gqGroup)
				.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions)
				.setMaximumNumberOfSelections(maximumNumberOfSelections)
				.setMaximumNumberOfWriteInsPlusOne(maximumNumberOfWriteInsPlusOne)
				.setVerificationCardSets(verificationCardSets)
				.build();
	}

	public VerificationCardSetSummary generateVerificationCardSetSummary() {
		final String verificationCardSetAlias = "verificationCardSetAlias";
		final boolean testBallotBox = random.genRandomInteger(10) % 2 == 0;
		final int numberOfEligibleVoters = random.genRandomInteger(100) + 1;
		final int numberOfVotingOptions = random.genRandomInteger(4) + 1;
		final int gracePeriod = 900;

		return new VerificationCardSetSummary.Builder()
				.setVerificationCardSetAlias(verificationCardSetAlias)
				.setTestBallotBox(testBallotBox)
				.setNumberOfEligibleVoters(numberOfEligibleVoters)
				.setNumberOfVotingOptions(numberOfVotingOptions)
				.setGracePeriod(gracePeriod)
				.build();
	}
}
