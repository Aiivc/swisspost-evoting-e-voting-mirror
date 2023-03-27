/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static java.util.function.Predicate.not;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.LanguageType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration.ElectionsConfigFactory.ElectionTypeAttributeIds;
import ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration.ElectionsConfigFactory.VoteTypeAttributeIds;

/**
 * Creates the ballot contest of the elections_config.json.
 */
public class BallotContestFactory {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotContestFactory.class);
	private static final String LEER = "Leer";
	private static final String EMPTY = "EMPTY";
	private static final String ALIAS_LISTS = "lists";
	private static final String ALIAS_CANDIDATES = "candidates";
	private static final String ALIAS_PREFIX_WRITE_IN = "WRITE_IN_";
	private static final String ALIAS_PREFIX_DUMMY_LIST = "list_for_";
	private static final String TEMPLATE_VOTES = "options";
	private static final String TEMPLATE_ELECTIONS = "listsAndCandidates";
	private static final Random random = RandomFactory.createRandom();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	private BallotContestFactory() {
		// static usage only.
	}

	/**
	 * Creates the ballot contest for all elections and votes.
	 *
	 * @param configuration the {@link Configuration} representing the configuration-anonymized. Must be non-null.
	 * @return the mapping of the domain of influence of the election or vote to the ballot contest.
	 */
	public static Map<String, List<Contest>> createContest(final Configuration configuration,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap,
			final Map<String, ElectionTypeAttributeIds> electionTypeAttributeIdsMap) {
		checkNotNull(configuration);
		checkNotNull(voteTypeAttributeIdsMap);
		checkNotNull(electionTypeAttributeIdsMap);

		// Create ballot contest for all elections
		final Map<String, List<Contest>> electionContest = configuration.getContest().getElectionInformation().stream()
				.collect(Collectors.groupingBy(
						electionInformationType -> electionInformationType.getElection().getDomainOfInfluence(),
						Collectors.mapping(
								electionInformationType -> {
									final ElectionTypeAttributeIds electionTypeAttributeIds = checkNotNull(electionTypeAttributeIdsMap
											.get(electionInformationType.getElection().getElectionIdentification()));
									return createElectionContest(electionInformationType, electionTypeAttributeIds);
								},
								Collectors.toList())
				));

		// Create ballot contest for all votes
		final Map<String, List<Contest>> voteContest = configuration.getContest().getVoteInformation().stream()
				.map(VoteInformationType::getVote)
				.collect(Collectors.groupingBy(
						VoteType::getDomainOfInfluence,
						Collectors.mapping(voteType -> createVoteContest(voteType, voteTypeAttributeIdsMap), Collectors.toList())
				));

		final Map<String, List<Contest>> domainOfInfluenceToContest = Stream.of(electionContest, voteContest)
				.flatMap(map -> map.entrySet().stream())
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						entry -> new ArrayList<>(entry.getValue()),
						(contestsLeft, contestsRight) -> {
							contestsLeft.addAll(contestsRight);
							return contestsLeft;
						})
				);

		LOGGER.info("Successfully created the ballot contest.");

		return domainOfInfluenceToContest;
	}

	private static Contest createElectionContest(final ElectionInformationType electionInformationType,
			final ElectionTypeAttributeIds electionTypeAttributeIds) {
		final ListType emptyListType = electionInformationType.getList().stream()
				.filter(ListType::isListEmpty)
				.collect(MoreCollectors.onlyElement());
		checkArgument(electionInformationType.getElection().getNumberOfMandates().intValue() == emptyListType.getCandidatePosition().size());

		final boolean electionWithLists = electionInformationType.getList().stream().anyMatch(not(ListType::isListEmpty));

		final ElectionType electionType = electionInformationType.getElection();
		final String contestId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);
		final String defaultTitle = electionType.getElectionDescription().getElectionDescriptionInfo().stream()
				.filter(electionDescriptionInfo -> electionDescriptionInfo.getLanguage().equals(LanguageType.DE))
				.map(ElectionDescriptionInformationType.ElectionDescriptionInfo::getElectionDescription)
				.collect(MoreCollectors.onlyElement());

		final ArrayNode options = createElectionContestOptions(electionInformationType, electionTypeAttributeIds, emptyListType, electionWithLists);
		final ArrayNode attributes = createElectionContestAttributes(electionInformationType, electionTypeAttributeIds, emptyListType,
				electionWithLists);
		final ArrayNode questions = createElectionContestQuestions(electionInformationType, electionTypeAttributeIds, emptyListType,
				electionWithLists);
		final ObjectNode contest = createGenericContest(contestId, defaultTitle, electionType.getElectionIdentification(), TEMPLATE_ELECTIONS,
				true, options, attributes, questions);

		return new Contest(contest);
	}

	private static ArrayNode createElectionContestOptions(final ElectionInformationType electionInformationType,
			final ElectionTypeAttributeIds electionTypeAttributeIds, final ListType emptyListType, final boolean electionWithLists) {
		final ArrayNode options = objectMapper.createArrayNode();

		// create an option for all blank candidate positions
		final Map<String, String> candidateAttributeIdsMap = electionTypeAttributeIds.candidateAttributeIdsMap();
		final ElectionType electionType = electionInformationType.getElection();
		options.addAll(emptyListType.getCandidatePosition().stream()
				.map(CandidatePositionType::getCandidateListIdentification)
				.map(candidateListIdentification -> {
					final ArrayNode candidatePositionOptions = objectMapper.createArrayNode()
							.add(createGenericOption(candidateAttributeIdsMap.get(candidateListIdentification)));

					if (electionType.isWriteInsAllowed()) {
						// create an additional option for all candidate positions if write-ins allowed
						candidatePositionOptions.add(
								createGenericOption(candidateAttributeIdsMap.get(ALIAS_PREFIX_WRITE_IN + candidateListIdentification)));
					}
					return candidatePositionOptions;
				}).reduce(objectMapper.createArrayNode(), ArrayNode::addAll));

		// create a candidate option as many times as there are accumulations
		final int accumulations = electionType.getCandidateAccumulation().intValue();
		final List<CandidateType> candidates = electionInformationType.getCandidate();
		if (candidates != null) {
			options.addAll(createGenericElectionContestOptionCandidate(candidates, CandidateType::getCandidateIdentification, accumulations,
					candidateAttributeIdsMap));
		}

		// create an option for all lists if there is at least one non-empty list
		if (electionWithLists) {
			options.addAll(electionInformationType.getList().stream()
					.map(listType -> createGenericOption(electionTypeAttributeIds.listAttributeIdsMap().get(listType.getListIdentification())))
					.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll));
		}

		return options;
	}

	private static <T> ArrayNode createGenericElectionContestOptionCandidate(final List<T> candidates, final Function<T, String> getIdentification,
			final int accumulations, final Map<String, String> candidateAttributeIdsMap) {
		return IntStream.range(0, candidates.size() * accumulations)
				.mapToObj(i -> candidates.get(i / accumulations))
				.map(getIdentification)
				.map(identification -> createGenericOption(candidateAttributeIdsMap.get(identification)))
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ArrayNode createElectionContestAttributes(final ElectionInformationType electionInformationType,
			final ElectionTypeAttributeIds electionTypeAttributeIds, final ListType emptyListType, final boolean electionWithLists) {
		final ArrayNode attributes = objectMapper.createArrayNode();

		// create an attribute for candidates
		final String candidatesAttributeId = electionTypeAttributeIds.candidatesAttributeId();
		attributes.add(createGenericContestAttribute(List.of(), candidatesAttributeId, ALIAS_CANDIDATES, true));

		// create an attribute for all candidate identifications
		attributes.addAll(electionInformationType.getCandidate().stream()
				.map(candidateType -> createElectionContestAttributeCandidate(electionInformationType, candidateType, electionTypeAttributeIds,
						electionWithLists))
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll));

		// create an attribute for one blank candidate position
		final Map<String, String> candidateAttributeIdsMap = electionTypeAttributeIds.candidateAttributeIdsMap();
		final String blankCandidateListIdentification = emptyListType.getCandidatePosition().get(0).getCandidateListIdentification();
		attributes.add(createGenericContestAttribute(List.of(candidatesAttributeId), candidateAttributeIdsMap.get(blankCandidateListIdentification),
				blankCandidateListIdentification, false));

		// create an attribute for one write-in candidate position if write-ins allowed
		if (electionInformationType.getElection().isWriteInsAllowed()) {
			final String writeInCandidateListIdentification = ALIAS_PREFIX_WRITE_IN + blankCandidateListIdentification;
			attributes.add(createGenericContestAttribute(List.of(candidatesAttributeId),
					candidateAttributeIdsMap.get(writeInCandidateListIdentification), writeInCandidateListIdentification, false));
		}

		attributes.addAll(createElectionContestAttributesList(electionInformationType, electionTypeAttributeIds, electionWithLists));

		return attributes;
	}

	private static ArrayNode createElectionContestAttributesList(final ElectionInformationType electionInformationType,
			final ElectionTypeAttributeIds electionTypeAttributeIds, final boolean electionWithLists) {
		final Map<String, String> listAttributeIdsMap = electionTypeAttributeIds.listAttributeIdsMap();
		final String listsAttributeId = electionTypeAttributeIds.listsAttributeId();
		final ArrayNode attributes = objectMapper.createArrayNode();

		// if at least one list is not empty
		if (electionWithLists) {
			//create an attribute for lists
			attributes.add(createGenericContestAttribute(List.of(), listsAttributeId, ALIAS_LISTS, true));

			// create an attribute for all list identifications
			attributes.addAll(electionInformationType.getList().stream()
					.map(listType -> createGenericContestAttribute(List.of(listsAttributeId),
							listAttributeIdsMap.get(listType.getListIdentification()), listType.getListIdentification(), false))
					.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll));
		} else {
			// create an attribute for all candidate's dummy lists
			attributes.addAll(electionInformationType.getCandidate().stream()
					.map(candidateType -> createGenericContestAttribute(List.of(),
							listAttributeIdsMap.get(candidateType.getCandidateIdentification()),
							ALIAS_PREFIX_DUMMY_LIST + candidateType.getCandidateIdentification(), false))
					.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll));
		}

		return attributes;
	}

	private static ObjectNode createElectionContestAttributeCandidate(final ElectionInformationType electionInformationType,
			final CandidateType candidateType, final ElectionTypeAttributeIds electionTypeAttributeIds, final boolean electionWithLists) {
		final String candidateIdentification = candidateType.getCandidateIdentification();
		final String candidateAttributeId = electionTypeAttributeIds.candidateAttributeIdsMap().get(candidateIdentification);
		final Map<String, String> listAttributeIdsMap = electionTypeAttributeIds.listAttributeIdsMap();

		final List<String> related = new ArrayList<>(List.of(electionTypeAttributeIds.candidatesAttributeId()));
		// search all lists where the candidate identification appears at least once
		if (electionWithLists) {
			related.addAll(electionInformationType.getList().stream()
					.filter(not(ListType::isListEmpty))
					.filter(listType -> listType.getCandidatePosition().stream()
							.anyMatch(candidatePositionType -> candidatePositionType.getCandidateIdentification().equals(candidateIdentification)))
					.map(ListType::getListIdentification)
					.map(listAttributeIdsMap::get)
					.toList());
		} else {
			related.add(listAttributeIdsMap.get(candidateIdentification));
		}

		return createGenericContestAttribute(related, candidateAttributeId, candidateIdentification, false);
	}

	private static ArrayNode createElectionContestQuestions(final ElectionInformationType electionInformationType,
			final ElectionTypeAttributeIds electionTypeAttributeIds, final ListType emptyListType, final boolean electionWithLists) {
		final ArrayNode questions = objectMapper.createArrayNode();

		final Map<String, String> candidateAttributeIdsMap = electionTypeAttributeIds.candidateAttributeIdsMap();
		final String candidateListIdentification = emptyListType.getCandidatePosition().get(0).getCandidateListIdentification();

		final ElectionType electionType = electionInformationType.getElection();
		final boolean writeInsAllowed = electionType.isWriteInsAllowed();
		final String writeInAttributeId = writeInsAllowed ?
				candidateAttributeIdsMap.get(ALIAS_PREFIX_WRITE_IN + candidateListIdentification) :
				"false";

		// create a candidate question
		questions.add(createGenericQuestion(random.genRandomBase16String(Constants.BASE16_ID_LENGTH),
				electionType.getNumberOfMandates().intValue(), electionType.getMinimalCandidateSelectionInList().intValue(),
				electionType.getCandidateAccumulation().intValue(), writeInsAllowed, candidateAttributeIdsMap.get(candidateListIdentification),
				writeInAttributeId, electionTypeAttributeIds.candidatesAttributeId(), objectMapper.createArrayNode()));

		// create a list question if at least one list is not empty
		if (electionWithLists) {
			checkState(!writeInsAllowed, "There cannot be write-ins with multiple lists.");
			questions.add(createGenericQuestion(random.genRandomBase16String(Constants.BASE16_ID_LENGTH), 1, 0, 1, false,
					electionTypeAttributeIds.listAttributeIdsMap().get(emptyListType.getListIdentification()), "false",
					electionTypeAttributeIds.listsAttributeId(), objectMapper.createArrayNode()));
		}

		return questions;
	}

	private static Contest createVoteContest(final VoteType voteType, final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		final String contestId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);
		final String defaultTitle = voteType.getVoteDescription().getVoteDescriptionInfo().stream()
				.filter(voteDescriptionInfo -> voteDescriptionInfo.getLanguage().equals(LanguageType.DE))
				.map(VoteDescriptionInformationType.VoteDescriptionInfo::getVoteDescription)
				.collect(MoreCollectors.onlyElement());

		final ArrayNode options = createVoteContestOptions(voteType, voteTypeAttributeIdsMap);
		final ArrayNode attributes = createVoteContestAttributes(voteType, voteTypeAttributeIdsMap);
		final ArrayNode questions = createVoteContestQuestions(voteType, voteTypeAttributeIdsMap);
		final ObjectNode contest = createGenericContest(contestId, defaultTitle, voteType.getVoteIdentification(), TEMPLATE_VOTES, false, options,
				attributes, questions);

		return new Contest(contest);
	}

	private static ArrayNode createVoteContestOptions(final VoteType voteType,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		return voteType.getBallot().stream()
				.map(ballotType -> {
					final ArrayNode options = objectMapper.createArrayNode();

					// create an option for all standard ballot answers
					final StandardBallotType standardBallotType = ballotType.getStandardBallot();
					if (standardBallotType != null) {
						options.addAll(createGenericVoteContestOptions(Stream.of(standardBallotType),
								StandardBallotType::getQuestionIdentification, StandardBallotType::getAnswer,
								StandardAnswerType::getAnswerIdentification,
								voteTypeAttributeIdsMap));
					}

					// create an option for all variant ballot standard answers
					final VariantBallotType variantBallot = ballotType.getVariantBallot();
					if (variantBallot != null) {
						options.addAll(createGenericVoteContestOptions(variantBallot.getStandardQuestion().stream(),
								StandardQuestionType::getQuestionIdentification, StandardQuestionType::getAnswer,
								StandardAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));

						// create an option for all variant ballot tie break answers
						final List<TieBreakQuestionType> tieBreakQuestion = variantBallot.getTieBreakQuestion();
						if (tieBreakQuestion != null) {
							options.addAll(createGenericVoteContestOptions(variantBallot.getTieBreakQuestion().stream(),
									TieBreakQuestionType::getQuestionIdentification, TieBreakQuestionType::getAnswer,
									TiebreakAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));
						}
					}

					return options;
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::addAll);
	}

	private static <S, T> ArrayNode createGenericVoteContestOptions(final Stream<S> questions, final Function<S, String> getQuestionIdentification,
			final Function<S, List<T>> getAnswer, final Function<T, String> getAnswerIdentification,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		return questions
				.flatMap(question -> {
					final VoteTypeAttributeIds attributeIds = voteTypeAttributeIdsMap.get(getQuestionIdentification.apply(question));
					return getAnswer.apply(question).stream()
							.map(answer -> {
								final String attributeAnswerId = attributeIds.attributeAnswerId().get(getAnswerIdentification.apply(answer));
								return createGenericOption(attributeAnswerId);
							});
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ArrayNode createVoteContestAttributes(final VoteType voteType,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		return voteType.getBallot().stream()
				.map(ballotType -> {
					final ArrayNode attributes = objectMapper.createArrayNode();

					// create an attribute for all standard ballot questions and answers
					final StandardBallotType standardBallotType = ballotType.getStandardBallot();
					if (standardBallotType != null) {
						attributes.addAll(createGenericVoteContestAttributes(Stream.of(standardBallotType),
								StandardBallotType::getQuestionIdentification, StandardBallotType::getAnswer,
								StandardAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));
					}

					// create an attribute for all variant ballot standard questions and answers
					final VariantBallotType variantBallot = ballotType.getVariantBallot();
					if (variantBallot != null) {
						attributes.addAll(createGenericVoteContestAttributes(variantBallot.getStandardQuestion().stream(),
								StandardQuestionType::getQuestionIdentification, StandardQuestionType::getAnswer,
								StandardAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));

						// create an attribute for all variant ballot tie break questions and answers
						final List<TieBreakQuestionType> tieBreakQuestion = variantBallot.getTieBreakQuestion();
						if (tieBreakQuestion != null) {
							attributes.addAll(createGenericVoteContestAttributes(variantBallot.getTieBreakQuestion().stream(),
									TieBreakQuestionType::getQuestionIdentification, TieBreakQuestionType::getAnswer,
									TiebreakAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));
						}
					}

					return attributes;
				}).reduce(objectMapper.createArrayNode(), ArrayNode::addAll);
	}

	private static <S, T> ArrayNode createGenericVoteContestAttributes(final Stream<S> questions, final Function<S, String> getQuestionIdentification,
			final Function<S, List<T>> getAnswer, final Function<T, String> getAnswerIdentification,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		return questions
				.map(question -> {
					final String questionIdentification = getQuestionIdentification.apply(question);
					final VoteTypeAttributeIds attributeIds = voteTypeAttributeIdsMap.get(questionIdentification);
					final String attributeQuestionId = attributeIds.attributeQuestionId();
					final ArrayNode attributes = objectMapper.createArrayNode();

					// create an attribute for the question
					final ObjectNode attributeQuestion = createGenericContestAttribute(List.of(), attributeQuestionId, questionIdentification, true);
					attributes.add(attributeQuestion);

					// create an attribute for all answers
					return attributes.addAll(getAnswer.apply(question).stream()
							.map(answer -> {
								final String answerIdentification = getAnswerIdentification.apply(answer);
								final String attributeAnswerId = attributeIds.attributeAnswerId().get(answerIdentification);
								return createGenericContestAttribute(List.of(attributeQuestionId), attributeAnswerId, answerIdentification, false);
							})
							.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll));
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::addAll);
	}

	private static ArrayNode createVoteContestQuestions(final VoteType voteType,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		final Predicate<StandardAnswerType> isBlankStandardAnswer = standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(EMPTY);
		final Predicate<TiebreakAnswerType> isBlankTieBreakAnswer = tiebreakAnswerType -> tiebreakAnswerType.getAnswerInfo().stream()
				.filter(answerInformationType -> answerInformationType.getLanguage().equals(LanguageType.DE))
				.map(AnswerInformationType::getAnswer)
				.allMatch(answer -> answer.equals(LEER));

		return voteType.getBallot().stream()
				.map(ballotType -> {
					final ArrayNode questions = objectMapper.createArrayNode();

					// create a question for all standard ballot questions
					final StandardBallotType standardBallot = ballotType.getStandardBallot();
					if (standardBallot != null) {
						questions.addAll(createGenericVoteContestQuestion(Stream.of(standardBallot),
								StandardBallotType::getQuestionIdentification, StandardBallotType::getAnswer, isBlankStandardAnswer,
								StandardAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));
					}

					// create a question for all variant ballot standard questions
					final VariantBallotType variantBallot = ballotType.getVariantBallot();
					if (variantBallot != null) {
						questions.addAll(createGenericVoteContestQuestion(variantBallot.getStandardQuestion().stream(),
								StandardQuestionType::getQuestionIdentification, StandardQuestionType::getAnswer, isBlankStandardAnswer,
								StandardAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));

						// create a question for all variant ballot tie break questions
						final List<TieBreakQuestionType> tieBreakQuestion = variantBallot.getTieBreakQuestion();
						if (tieBreakQuestion != null) {
							questions.addAll(createGenericVoteContestQuestion(variantBallot.getTieBreakQuestion().stream(),
									TieBreakQuestionType::getQuestionIdentification, TieBreakQuestionType::getAnswer, isBlankTieBreakAnswer,
									TiebreakAnswerType::getAnswerIdentification, voteTypeAttributeIdsMap));
						}
					}

					return questions;
				}).reduce(objectMapper.createArrayNode(), ArrayNode::addAll);
	}

	private static <S, T> ArrayNode createGenericVoteContestQuestion(final Stream<S> questions, final Function<S, String> getQuestionIdentification,
			final Function<S, List<T>> getAnswer, final Predicate<T> isBlankAnswer, final Function<T, String> getAnswerIdentification,
			final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap) {
		return questions
				.map(question -> {
					final String questionIdentification = getQuestionIdentification.apply(question);
					final VoteTypeAttributeIds attributeIds = voteTypeAttributeIdsMap.get(questionIdentification);
					final String attributeQuestionId = attributeIds.attributeQuestionId();

					final T blankAnswer = getAnswer.apply(question).stream()
							.filter(isBlankAnswer)
							.collect(MoreCollectors.onlyElement());
					final String attributeAnswerIdBlank = attributeIds.attributeAnswerId().get(getAnswerIdentification.apply(blankAnswer));
					return createGenericQuestion(random.genRandomBase16String(Constants.BASE16_ID_LENGTH), 1, 0, 1, false,
							attributeAnswerIdBlank, String.valueOf(false), attributeQuestionId, objectMapper.createArrayNode());
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ObjectNode createGenericOption(final String attribute) {
		return objectMapper.createObjectNode()
				.put(JsonConstants.ATTRIBUTE, attribute)
				.put(JsonConstants.ID, random.genRandomBase16String(Constants.BASE16_ID_LENGTH))
				.put(JsonConstants.REPRESENTATION, "1");
	}

	private static ObjectNode createGenericContestAttribute(final List<String> relatedList, final String id, final String alias,
			final boolean correctness) {
		final ArrayNode related = objectMapper.createArrayNode();
		relatedList.forEach(related::add);
		return objectMapper.createObjectNode()
				.put(JsonConstants.ID, id)
				.put(JsonConstants.ALIAS, alias)
				.put(JsonConstants.CORRECTNESS, String.valueOf(correctness))
				.set(JsonConstants.RELATED, related);
	}

	private static ObjectNode createGenericQuestion(final String id, final int max, final int min, final int accumulation, final boolean writeIn,
			final String blankAttribute, final String writeInAttribute, final String attribute, final ArrayNode fusions) {
		return objectMapper.createObjectNode()
				.put(JsonConstants.ID, id)
				.put(JsonConstants.MAX, String.valueOf(max))
				.put(JsonConstants.MIN, String.valueOf(min))
				.put(JsonConstants.ACCUMULATION, String.valueOf(accumulation))
				.put(JsonConstants.WRITE_IN, String.valueOf(writeIn))
				.put(JsonConstants.BLANK_ATTRIBUTE, blankAttribute)
				.put(JsonConstants.WRITE_IN_ATTRIBUTE, writeInAttribute)
				.put(JsonConstants.ATTRIBUTE, attribute)
				.set(JsonConstants.FUSIONS, fusions);
	}

	private static ObjectNode createGenericContest(final String contestId, final String defaultTitle, final String alias, final String template,
			final boolean fullBlank, final ArrayNode options, final ArrayNode attributes, final ArrayNode questions) {
		final ObjectNode contest = objectMapper.createObjectNode()
				.put(JsonConstants.ID, contestId)
				.put(JsonConstants.DEFAULT_TITLE, defaultTitle)
				.put(JsonConstants.DEFAULT_DESCRIPTION, defaultTitle)
				.put(JsonConstants.ALIAS, alias)
				.put(JsonConstants.TEMPLATE, template)
				.put(JsonConstants.FULL_BLANK, String.valueOf(fullBlank));

		contest.set(JsonConstants.OPTIONS, options);
		contest.set(JsonConstants.ATTRIBUTES, attributes);
		contest.set(JsonConstants.QUESTIONS, questions);
		return contest;
	}

	record Contest(ObjectNode contest) {
		String getContestId() {
			return contest.get(JsonConstants.ID).asText();
		}

		String getAlias() {
			return contest.get(JsonConstants.ALIAS).asText();
		}
	}
}
