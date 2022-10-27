/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static org.swisspush.supermachine.BeanScanner.from;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.ElectionAttributes;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTable;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.cryptoprimitives.domain.election.Question;
import ch.post.it.evoting.domain.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.domain.xmlns.evotingconfig.DomainOfInfluenceType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.domain.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.domain.xmlns.evotingprint.AnswerType;
import ch.post.it.evoting.domain.xmlns.evotingprint.CandidateListType;
import ch.post.it.evoting.domain.xmlns.evotingprint.CandidateType;
import ch.post.it.evoting.domain.xmlns.evotingprint.ContestType;
import ch.post.it.evoting.domain.xmlns.evotingprint.ElectionType;
import ch.post.it.evoting.domain.xmlns.evotingprint.ListType;
import ch.post.it.evoting.domain.xmlns.evotingprint.QuestionType;
import ch.post.it.evoting.domain.xmlns.evotingprint.VoteType;
import ch.post.it.evoting.domain.xmlns.evotingprint.VotingCardList;
import ch.post.it.evoting.domain.xmlns.evotingprint.VotingCardType;

/**
 * Maps to {@link VotingCardList}.
 */
public class VotingCardListMapper {

	private VotingCardListMapper() {
		// static usage only.
	}

	/**
	 * Returns the voting card list to be outputed in evoting-print.
	 *
	 * @param configuration         the configuration of the event.
	 * @param printingDataLines     the list of voter printing data.
	 * @param primesMappingTableMap the map of verificationCardSetId and primes mapping table.
	 * @param ballotMap             the map of verificationCardSetId and ballot.
	 * @return the root object VotingCardList of the evoting-print file.
	 * @throws NullPointerException if any input is null.
	 */
	public static VotingCardList toVotingCardList(final Configuration configuration, final List<VoterPrintingData> printingDataLines,
			final Map<String, PrimesMappingTable> primesMappingTableMap, final Map<String, Ballot> ballotMap) {

		checkNotNull(configuration);
		checkNotNull(printingDataLines);
		checkNotNull(primesMappingTableMap);
		checkNotNull(ballotMap);

		final List<VotingCardType> votingCardTypesList = configuration.getRegister().getVoter().stream().parallel()
				.map(voterType -> {
					final List<String> domainOfInfluenceList = from(configuration)
							.find(AuthorizationType.class)
							.filter(authorizationType -> authorizationType.getAuthorizationIdentification().equals(voterType.getAuthorization()))
							.find(DomainOfInfluenceType.class).stream()
							.map(DomainOfInfluenceType::getId).toList();

					final String voterIdentification = voterType.getVoterIdentification();
					final VoterPrintingData voterPrintingData = getVoterPrintingData(printingDataLines, voterIdentification);
					final PrimesMappingTable primesMappingTable = primesMappingTableMap.get(voterPrintingData.verificationCardSetId());
					final Ballot ballot = ballotMap.get(voterPrintingData.verificationCardSetId());

					// Votes
					final List<VoteType> voteTypes = toVotes(configuration, domainOfInfluenceList, primesMappingTable,
							voterPrintingData.encodedVotingOptionToChoiceCodeMap());

					// Elections
					final List<ElectionType> electionTypes = toElections(configuration, domainOfInfluenceList, primesMappingTable,
							voterPrintingData.encodedVotingOptionToChoiceCodeMap(), ballot);

					final VotingCardType votingCard = new VotingCardType();
					votingCard.setVoterIdentification(voterIdentification);
					votingCard.setVotingCardId(voterPrintingData.votingCardId());
					votingCard.setStartVotingKey(voterPrintingData.startVotingKey());
					votingCard.setBallotCastingKey(voterPrintingData.ballotCastingKey());
					votingCard.setVoteCastCode(voterPrintingData.voteCastCode());

					if (!voteTypes.isEmpty()) {
						votingCard.setVote(voteTypes);
					}
					if (!electionTypes.isEmpty()) {
						votingCard.setElection(electionTypes);
					}

					return votingCard;
				})
				.toList();

		final ContestType contest = new ContestType();
		contest.setContestIdentification(configuration.getContest().getContestIdentification());
		contest.setVotingCard(votingCardTypesList);

		final VotingCardList votingCardList = new VotingCardList();
		votingCardList.setContest(contest);

		return votingCardList;
	}

	private static VoterPrintingData getVoterPrintingData(final List<VoterPrintingData> voterPrintingDataList, final String voterId) {
		return voterPrintingDataList
				.stream()
				.filter(voterPrintingData -> voterPrintingData.voterId().equals(voterId))
				.collect(MoreCollectors.onlyElement());
	}

	private static List<VoteType> toVotes(final Configuration configuration, final List<String> domainOfInfluenceList,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configuration)
				.find(ch.post.it.evoting.domain.xmlns.evotingconfig.VoteType.class)
				.filter(configurationVoteType -> domainOfInfluenceList.contains(configurationVoteType.getDomainOfInfluence()))
				.stream().parallel()
				.map(configurationVoteType -> {
					final VoteType voteType = new VoteType();
					voteType.setVoteIdentification(configurationVoteType.getVoteIdentification());

					// StandardBallot
					voteType.getQuestion()
							.addAll(toStandardBallotQuestions(configurationVoteType, primesMappingTable, encodedVotingOptionToChoiceCodeMap));

					// VariantBallot -> StandardQuestion && VariantBallot -> TieBreakQuestion
					voteType.getQuestion()
							.addAll(toVariantBallotStandardQuestions(configurationVoteType, primesMappingTable, encodedVotingOptionToChoiceCodeMap));
					voteType.getQuestion()
							.addAll(toVariantBallotTieBreakQuestions(configurationVoteType, primesMappingTable, encodedVotingOptionToChoiceCodeMap));

					return voteType;
				})
				.toList();
	}

	private static List<QuestionType> toStandardBallotQuestions(final ch.post.it.evoting.domain.xmlns.evotingconfig.VoteType configurationVoteType,
			final PrimesMappingTable primesMappingTable,
			final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configurationVoteType)
				.find(StandardBallotType.class)
				.stream()
				.map(standardBallotType -> {
					final List<AnswerType> answers = standardBallotType.getAnswer().stream()
							.map(standardAnswerType -> {
								final String choiceCode = getChoiceCodeFromActualVotingOption(standardAnswerType.getAnswerIdentification(),
										primesMappingTable, encodedVotingOptionToChoiceCodeMap)
										.orElseThrow(() -> new IllegalStateException("Standard ballot answer choice code must not be null"));

								return new AnswerType()
										.withAnswerIdentification(standardAnswerType.getAnswerIdentification())
										.withChoiceCode(choiceCode);
							})
							.toList();

					return new QuestionType()
							.withQuestionIdentification(standardBallotType.getQuestionIdentification())
							.withAnswer(answers);
				})
				.toList();
	}

	private static List<QuestionType> toVariantBallotStandardQuestions(
			final ch.post.it.evoting.domain.xmlns.evotingconfig.VoteType configurationVoteType, final PrimesMappingTable primesMappingTable,
			final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configurationVoteType)
				.find(VariantBallotType.class)
				.find(StandardQuestionType.class)
				.stream()
				.map(standardQuestionType -> {
					final List<AnswerType> answers = standardQuestionType.getAnswer().stream()
							.map(standardAnswerType -> {
								final String choiceCode = getChoiceCodeFromActualVotingOption(standardAnswerType.getAnswerIdentification(),
										primesMappingTable, encodedVotingOptionToChoiceCodeMap)
										.orElseThrow(() -> new IllegalStateException("Variant ballot standard answer choice code must not be null"));

								return new AnswerType()
										.withAnswerIdentification(standardAnswerType.getAnswerIdentification())
										.withChoiceCode(choiceCode);
							})
							.toList();

					return new QuestionType()
							.withQuestionIdentification(standardQuestionType.getQuestionIdentification())
							.withAnswer(answers);
				})
				.toList();
	}

	private static List<QuestionType> toVariantBallotTieBreakQuestions(
			final ch.post.it.evoting.domain.xmlns.evotingconfig.VoteType configurationVoteType, final PrimesMappingTable primesMappingTable,
			final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configurationVoteType)
				.find(VariantBallotType.class)
				.find(TieBreakQuestionType.class)
				.stream()
				.map(tieBreakQuestionType -> {
					final List<AnswerType> answers = tieBreakQuestionType.getAnswer().stream()
							.map(tiebreakAnswerType -> {
								final String choiceCode = getChoiceCodeFromActualVotingOption(tiebreakAnswerType.getAnswerIdentification(),
										primesMappingTable, encodedVotingOptionToChoiceCodeMap)
										.orElseThrow(() -> new IllegalStateException("Variant ballot tiebreak answer choice code must not be null"));

								return new AnswerType()
										.withAnswerIdentification(tiebreakAnswerType.getAnswerIdentification())
										.withChoiceCode(choiceCode);
							})
							.toList();

					return new QuestionType()
							.withQuestionIdentification(tieBreakQuestionType.getQuestionIdentification())
							.withAnswer(answers);
				})
				.toList();
	}

	private static List<ElectionType> toElections(final Configuration configuration, final List<String> domainOfInfluenceList,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap, final Ballot ballot) {
		return from(configuration)
				.find(ElectionInformationType.class)
				.filter(configurationElectionInformationType -> domainOfInfluenceList.contains(
						configurationElectionInformationType.getElection().getDomainOfInfluence()))
				.stream().parallel()
				.map(configurationElectionInformationType -> {
					final ElectionType electionType = new ElectionType();
					electionType.setElectionIdentification(configurationElectionInformationType.getElection().getElectionIdentification());

					// Candidates
					// Only for elections without defined lists
					if (configurationElectionInformationType.getList().stream()
							.allMatch(ch.post.it.evoting.domain.xmlns.evotingconfig.ListType::isListEmpty)) {
						electionType.getCandidate()
								.addAll(toCandidates(configurationElectionInformationType, primesMappingTable, encodedVotingOptionToChoiceCodeMap));
					}

					// Lists
					electionType.getList()
							.addAll(toLists(configurationElectionInformationType, primesMappingTable, encodedVotingOptionToChoiceCodeMap));

					// Write-ins
					if (configurationElectionInformationType.getElection().isWriteInsAllowed()) {
						electionType.getWriteInsChoiceCode()
								.addAll(toWriteInsChoiceCodes(configurationElectionInformationType, primesMappingTable,
										encodedVotingOptionToChoiceCodeMap, ballot));
					}

					return electionType;
				})
				.toList();
	}

	private static List<CandidateType> toCandidates(final ElectionInformationType configurationElectionInformationType,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configurationElectionInformationType)
				.find(ch.post.it.evoting.domain.xmlns.evotingconfig.CandidateType.class)
				.stream()
				.map(configurationCandidateType -> {
					final List<String> choiceCodeList = getChoiceCodeListFromActualVotingOption(
							configurationCandidateType.getCandidateIdentification(), primesMappingTable, encodedVotingOptionToChoiceCodeMap);

					checkState(!choiceCodeList.isEmpty(), "Candidate choice code list must not be empty");

					return new CandidateType()
							.withCandidateIdentification(configurationCandidateType.getCandidateIdentification())
							.withChoiceCode(choiceCodeList);
				})
				.filter(candidateType -> !candidateType.getChoiceCode().isEmpty())
				.toList();
	}

	private static List<ListType> toLists(final ElectionInformationType configurationElectionInformationType,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configurationElectionInformationType)
				.find(ch.post.it.evoting.domain.xmlns.evotingconfig.ListType.class)
				.stream()
				.map(configListType -> {
					final String choiceCode = getChoiceCodeFromActualVotingOption(configListType.getListIdentification(), primesMappingTable,
							encodedVotingOptionToChoiceCodeMap)
							.orElse(null);
					final List<CandidateListType> candidateListTypes;

					if (!configListType.isListEmpty()) {
						candidateListTypes = toCandidateLists(configListType, primesMappingTable, encodedVotingOptionToChoiceCodeMap);
					} else {
						final BigInteger candidateAccumulation = configurationElectionInformationType.getElection().getCandidateAccumulation();
						candidateListTypes = toCandidateEmptyLists(configListType, primesMappingTable, encodedVotingOptionToChoiceCodeMap,
								candidateAccumulation);
					}

					return new ListType()
							.withListIdentification(configListType.getListIdentification())
							.withChoiceCode(choiceCode)
							.withCandidate(candidateListTypes);
				})
				.toList();
	}

	private static List<String> toWriteInsChoiceCodes(final ElectionInformationType configurationElectionInformationType,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap, final Ballot ballot) {

		final String alias = ballot.contests().stream()
				.filter(contest -> contest.alias().equals(configurationElectionInformationType.getElection().getElectionIdentification()))
				.map(contest -> contest.questions().stream()
						.filter(Question::isWriteIn)
						.map(Question::writeInAttribute)
						.findFirst()
						.map(writeInAttribute -> contest.attributes().stream()
								.filter(electionAttributes -> electionAttributes.getId().equals(writeInAttribute))
								.map(ElectionAttributes::getAlias)
								.collect(MoreCollectors.onlyElement()))
						.orElse(null))
				.collect(MoreCollectors.onlyElement());

		if (alias != null) {
			return getChoiceCodeListFromActualVotingOption(alias, primesMappingTable, encodedVotingOptionToChoiceCodeMap);
		} else {
			return List.of();
		}
	}

	private static List<CandidateListType> toCandidateLists(final ch.post.it.evoting.domain.xmlns.evotingconfig.ListType configListType,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		return from(configListType)
				.find(CandidatePositionType.class)
				.stream()
				.map(candidatePositionType -> {
					final List<String> choiceCodeList = getChoiceCodeListFromActualVotingOption(
							candidatePositionType.getCandidateListIdentification(), primesMappingTable, encodedVotingOptionToChoiceCodeMap);

					checkState(!choiceCodeList.isEmpty(), "CandidateList choice code list must not be empty");

					return new CandidateListType()
							.withCandidateListIdentification(candidatePositionType.getCandidateListIdentification())
							.withChoiceCode(choiceCodeList);
				})
				.toList();
	}

	private static List<CandidateListType> toCandidateEmptyLists(final ch.post.it.evoting.domain.xmlns.evotingconfig.ListType configListType,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap,
			final BigInteger candidateAccumulation) {

		final List<CandidatePositionType> candidatePositionTypeList = from(configListType)
				.find(CandidatePositionType.class).stream()
				.toList();

		final List<String> choiceCodesList = getChoiceCodeListFromActualVotingOption(
				candidatePositionTypeList.get(0).getCandidateListIdentification(), primesMappingTable, encodedVotingOptionToChoiceCodeMap);

		return IntStream.range(0, candidatePositionTypeList.size())
				.mapToObj(i -> {
							final int fromIndex = i * candidateAccumulation.intValue();
							final int toIndex = (i + 1) * candidateAccumulation.intValue();
							return new CandidateListType()
									.withCandidateListIdentification(candidatePositionTypeList.get(i).getCandidateListIdentification())
									.withChoiceCode(choiceCodesList.subList(fromIndex, toIndex));
						}
				)
				.toList();
	}

	private static Optional<String> getChoiceCodeFromActualVotingOption(final String actualVotingOption, final PrimesMappingTable primesMappingTable,
			final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {
		final List<String> choiceCodes = primesMappingTable.getPTable()
				.stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.actualVotingOption().equals(actualVotingOption))
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.map(encodedVotingOption -> encodedVotingOptionToChoiceCodeMap.get(encodedVotingOption.getValueAsInt()))
				.toList();

		if (choiceCodes.size() > 1) {
			throw new IllegalStateException(
					String.format("Unexpected number of choice code. [expectedNumber: 1, actualNumber: %s, actualVotingOption: %s]",
							choiceCodes.size(), actualVotingOption));
		}

		if (choiceCodes.isEmpty()) {
			return Optional.empty();
		}

		return Optional.of(choiceCodes.get(0));
	}

	private static List<String> getChoiceCodeListFromActualVotingOption(final String actualVotingOption,
			final PrimesMappingTable primesMappingTable, final Map<Integer, String> encodedVotingOptionToChoiceCodeMap) {

		return primesMappingTable.getPTable()
				.stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.actualVotingOption().equals(actualVotingOption))
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.map(encodedVotingOption -> encodedVotingOptionToChoiceCodeMap.get(encodedVotingOption.getValueAsInt()))
				.toList();
	}

}
