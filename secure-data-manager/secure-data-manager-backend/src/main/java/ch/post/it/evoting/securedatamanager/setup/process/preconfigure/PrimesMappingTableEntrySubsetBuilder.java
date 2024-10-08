/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getAnswerActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getCandidateActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getEmptyPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getListActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getWriteInPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getAnswerCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getCandidateCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getEmptyPositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getListCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getWriteInPositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getAnswerSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getCandidateSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getEmptyPositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getListSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getWriteInPositionSemanticInformation;

import java.util.Comparator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType.ListDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.PrimesMappingTableEntrySubset;

public class PrimesMappingTableEntrySubsetBuilder {

	private PrimesMappingTableEntrySubsetBuilder() {
		// static usage only.
	}

	public static ImmutableList<PrimesMappingTableEntrySubset> create(final Configuration configuration,
			final ImmutableList<String> domainsOfInfluence) {
		record VoteElectionGroup(Object voteOrElectionGroup, int position) {}

		// First sort the votes and election groups together by their positions.
		return Stream.concat(
						configuration.getContest().getVoteInformation().stream()
								.filter(voteInformation -> domainsOfInfluence.contains(voteInformation.getVote().getDomainOfInfluence()))
								.map(voteInformation -> new VoteElectionGroup(voteInformation,
										voteInformation.getVote().getVotePosition().intValueExact())),
						configuration.getContest().getElectionGroupBallot().stream()
								.filter(electionGroupBallot -> domainsOfInfluence.contains(electionGroupBallot.getDomainOfInfluence()))
								.map(electionGroupBallot -> new VoteElectionGroup(electionGroupBallot,
										electionGroupBallot.getElectionGroupPosition()))
				)
				.sorted(Comparator.comparingInt(VoteElectionGroup::position))
				// Map each vote or election group to entries.
				.flatMap(voteElectionGroup -> {
					if (voteElectionGroup.voteOrElectionGroup() instanceof final VoteInformationType voteInformationType) {
						return createVoteEntries(voteInformationType.getVote());
					} else {
						return createElectionGroupEntries((ElectionGroupBallotType) voteElectionGroup.voteOrElectionGroup());
					}
				})
				.collect(toImmutableList());
	}

	private static Stream<PrimesMappingTableEntrySubset> createVoteEntries(final VoteType voteType) {
		return voteType.getBallot().stream()
				.sorted(Comparator.comparingInt(BallotType::getBallotPosition))
				.flatMap(ballot -> {
					if (ballot.getStandardBallot() != null) {
						final StandardBallotType standardBallot = ballot.getStandardBallot();
						return createStandardBallotEntries(standardBallot);
					} else {
						final VariantBallotType variantBallot = ballot.getVariantBallot();
						return createVariantBallotEntries(variantBallot);
					}
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createElectionGroupEntries(final ElectionGroupBallotType electionGroupBallotType) {
		return electionGroupBallotType.getElectionInformation().stream()
				.sorted(Comparator.comparingInt(e -> e.getElection().getElectionPosition()))
				.flatMap(electionInformation -> {
					// For election, first lists, then candidates, then empty positions and then write-in candidates.
					if (electionInformation.getList().isEmpty()) {
						return Streams.concat(
								// For election without lists, sort by candidate positions.
								createCandidatesEntries(electionInformation, true),
								createEmptyPositionsEntries(electionInformation),
								createWriteInPositionsEntries(electionInformation)
						);
					} else {
						return Streams.concat(
								createListsEntries(electionInformation),
								createEmptyListEntries(electionInformation),
								// For election with list, position is null so do not sort.
								createCandidatesEntries(electionInformation, false),
								createEmptyPositionsEntries(electionInformation)
						);
					}
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createStandardBallotEntries(final StandardBallotType standardBallotType) {
		final StandardBallotTypeAdapter standardBallot = new StandardBallotTypeAdapter(standardBallotType);
		final String questionIdentifier = standardBallot.getQuestionIdentification();
		final ImmutableList<BallotQuestionInfo> ballotQuestionInfo = standardBallot.getBallotQuestionInfo();

		return standardBallot.getAnswer().stream()
				.map(answer -> {
					final String semanticInformation = getAnswerSemanticInformation(answer.isBlankAnswer(), ballotQuestionInfo,
							BallotQuestionInfo::getBallotQuestion, answer.getAnswerInfo(), AnswerInformationType::getAnswer);

					final String actualVotingOption = getAnswerActualVotingOption(questionIdentifier, answer.getAnswerIdentification());

					final String correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

					return new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createVariantBallotEntries(final VariantBallotType variantBallot) {
		return Stream.concat(
						variantBallot.getStandardQuestion().stream().map(StandardQuestionTypeAdapter::new),
						variantBallot.getTieBreakQuestion().stream().map(TieBreakQuestionTypeAdapter::new)
				)
				.sorted(Comparator.comparingInt(QuestionType::getQuestionPosition))
				.flatMap(question -> {
					final String questionIdentifier = question.getQuestionIdentification();
					final ImmutableList<BallotQuestionInfo> ballotQuestionInfo = question.getBallotQuestionInfo();

					return question.getAnswer().stream()
							.map(answer -> {
								final String actualVotingOption = getAnswerActualVotingOption(questionIdentifier, answer.getAnswerIdentification());

								final String semanticInformation = getAnswerSemanticInformation(answer.isBlankAnswer(), ballotQuestionInfo,
										BallotQuestionInfo::getBallotQuestion, answer.getAnswerInfo(), AnswerInformationType::getAnswer);

								final String correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

								return new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation);
							});
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createCandidatesEntries(final ElectionInformationType electionInformation,
			final boolean sortCandidates) {

		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();
		final int candidateAccumulation = election.getCandidateAccumulation().intValueExact();

		final Stream<CandidateType> candidates;
		if (sortCandidates) {
			candidates = electionInformation.getCandidate().stream()
					.sorted(Comparator.comparingInt(CandidateType::getPosition));
		} else {
			candidates = electionInformation.getCandidate().stream();
		}

		return candidates
				.flatMap(candidate -> {
					final String candidateIdentifier = candidate.getCandidateIdentification();

					final String semanticInformation = getCandidateSemanticInformation(candidate.getFamilyName(), candidate.getCallName(),
							candidate.getDateOfBirth().toXMLFormat());

					final String correctnessInformation = getCandidateCorrectnessInformation(electionIdentifier);

					return IntStream.range(0, candidateAccumulation)
							.mapToObj(i -> {
								final String actualVotingOption = getCandidateActualVotingOption(electionIdentifier, candidateIdentifier, i);

								return new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation);
							});
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createListsEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();

		return electionInformation.getList().stream()
				.sorted(Comparator.comparingInt(ListType::getListOrderOfPrecedence))
				.map(list -> {
					final String actualVotingOption = getListActualVotingOption(electionIdentifier, list.getListIdentification());

					final ImmutableList<ListDescriptionInfo> listDescriptionInfo = list.getListDescription().getListDescriptionInfo().stream()
							.sorted(Comparator.comparing(ListDescriptionInfo::getLanguage))
							.collect(toImmutableList());
					final String semanticInformation = getListSemanticInformation(false, listDescriptionInfo,
							ListDescriptionInfo::getListDescription);

					final String correctnessInformation = getListCorrectnessInformation(electionIdentifier);

					return new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createEmptyListEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();
		final EmptyListType emptyList = electionInformation.getEmptyList();

		final String actualVotingOption = getListActualVotingOption(electionIdentifier, emptyList.getListIdentification());

		final ImmutableList<ListDescriptionInfo> listDescriptionInfo = emptyList.getListDescription().getListDescriptionInfo().stream()
				.sorted(Comparator.comparing(ListDescriptionInfo::getLanguage))
				.collect(toImmutableList());
		final String semanticInformation = getListSemanticInformation(true, listDescriptionInfo, ListDescriptionInfo::getListDescription);

		final String correctnessInformation = getListCorrectnessInformation(electionIdentifier);

		return Stream.of(new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation));
	}

	private static Stream<PrimesMappingTableEntrySubset> createEmptyPositionsEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();
		final EmptyListType emptyList = electionInformation.getEmptyList();

		return emptyList.getEmptyPosition().stream()
				.map(emptyPosition -> {
					final String actualVotingOption = getEmptyPositionActualVotingOption(electionIdentifier,
							emptyPosition.getEmptyPositionIdentification());

					final String semanticInformation = getEmptyPositionSemanticInformation(emptyPosition.getPositionOnList());

					final String correctnessInformation = getEmptyPositionCorrectnessInformation(electionIdentifier);

					return new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

	private static Stream<PrimesMappingTableEntrySubset> createWriteInPositionsEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();

		return electionInformation.getWriteInCandidate().stream()
				.map(writeInCandidate -> {
					final String actualVotingOption = getWriteInPositionActualVotingOption(electionIdentifier,
							writeInCandidate.getWriteInCandidateIdentification());

					final String semanticInformation = getWriteInPositionSemanticInformation(writeInCandidate.getPosition());

					final String correctnessInformation = getWriteInPositionCorrectnessInformation(electionIdentifier);

					return new PrimesMappingTableEntrySubset(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

}
