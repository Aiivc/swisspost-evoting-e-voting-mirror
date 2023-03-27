/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration;

import static ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration.BallotContestFactory.createContest;
import static ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration.TranslationsFactory.Translation;
import static ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration.TranslationsFactory.createTranslationsWithoutBallotId;
import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.function.Predicate.not;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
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
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectoralAuthorityType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.LanguageType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.preconfiguration.BallotContestFactory.Contest;

/**
 * Creates the elections_config.json from the configuration-anonymized.xml and generates the election ids.
 */
public class ElectionsConfigFactory {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionsConfigFactory.class);
	private static final String STATUS_LOCKED = "LOCKED";
	private static final String PREFIX_BALLOT = "ballot_";
	private static final String PREFIX_VOTING_CARD_SET = "vcs_";
	private static final String ALIAS_PREFIX_WRITE_IN = "WRITE_IN_";
	private static final String RESOURCE_TYPE_CONFIGURATION = "configuration";

	private static final Random random = RandomFactory.createRandom();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	private ElectionsConfigFactory() {
		// static usage only.
	}

	/**
	 * Creates the elections_config file and generates the election ids.
	 *
	 * @param configuration the {@link Configuration} representing the configuration-anonymized. Must be non-null.
	 * @return the elections_config as a {@link ObjectNode}.
	 */
	public static ObjectNode createElectionsConfig(final Configuration configuration) {
		LOGGER.debug("Creating the elections_config...");
		checkNotNull(configuration);

		final List<AuthorizationType> authorizationTypes = configuration.getAuthorizations().getAuthorization();

		final ObjectNode electionEventId = generateIdObjectFor(JsonConstants.ELECTION_EVENT);
		final ObjectNode electoralAuthorityId = generateIdObjectFor(JsonConstants.ELECTORAL_AUTHORITY);
		final ObjectNode administrationAuthorityId = generateIdObjectFor(JsonConstants.ADMINISTRATION_AUTHORITY);
		final Map<String, AuthorizationTypeIds> authorizationTypeIdsMap = generateAuthorizationTypeIds(authorizationTypes);
		final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap = generateVoteTypeAttributeIdsMap(configuration);
		final Map<String, ElectionTypeAttributeIds> electionTypeAttributeIdsMap = generateElectionTypeAttributeIds(configuration);

		final Map<String, List<Contest>> domainOfInfluenceToContests = createContest(configuration, voteTypeAttributeIdsMap,
				electionTypeAttributeIdsMap);
		final Map<String, List<Translation>> domainOfInfluenceToTranslations = createTranslationsWithoutBallotId(configuration,
				voteTypeAttributeIdsMap, domainOfInfluenceToContests, electionTypeAttributeIdsMap);

		final ArrayNode electionEvents = createElectionEvents(configuration, electionEventId, administrationAuthorityId);
		final ArrayNode settings = createSettings(electionEventId);
		final ArrayNode ballots = createBallots(authorizationTypes, electionEventId, authorizationTypeIdsMap, domainOfInfluenceToContests);
		final ArrayNode ballotBoxes = createBallotBoxes(authorizationTypes, electionEventId, authorizationTypeIdsMap, electoralAuthorityId);
		final ArrayNode votingCardSets = createVotingCardSets(configuration, electionEventId, authorizationTypeIdsMap);
		final ArrayNode electoralAuthorities = createElectoralAuthorities(configuration, electionEventId, electoralAuthorityId);
		final ArrayNode administrationAuthorities = createAdministrationAuthorities(administrationAuthorityId);
		final ArrayNode translations = createTranslations(authorizationTypes, authorizationTypeIdsMap, domainOfInfluenceToTranslations);

		final ObjectNode electionsConfig = createGenericElectionsConfig(electionEvents, settings, ballots, ballotBoxes, votingCardSets,
				electoralAuthorities, administrationAuthorities, translations);

		LOGGER.info("Successfully created the elections_config.");

		return electionsConfig;
	}

	private static Map<String, AuthorizationTypeIds> generateAuthorizationTypeIds(final List<AuthorizationType> authorizationTypes) {
		return authorizationTypes.stream()
				.collect(Collectors.toMap(
						AuthorizationType::getAuthorizationIdentification,
						authorizationType -> {
							final ObjectNode ballotId = generateIdObjectFor(JsonConstants.BALLOT);
							final ObjectNode ballotBoxId = generateIdObjectFor(JsonConstants.BALLOT_BOX);
							final String votingCardSetId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);

							return new AuthorizationTypeIds(ballotId, ballotBoxId, votingCardSetId);
						}));
	}

	private static ObjectNode generateIdObjectFor(final String object) {
		return objectMapper.createObjectNode()
				.set(object, objectMapper.createObjectNode()
						.put(JsonConstants.ID, random.genRandomBase16String(Constants.BASE16_ID_LENGTH)));
	}

	private static Map<String, VoteTypeAttributeIds> generateVoteTypeAttributeIdsMap(final Configuration configuration) {
		return configuration.getContest().getVoteInformation().stream()
				.map(VoteInformationType::getVote)
				.map(VoteType::getBallot)
				.flatMap(List::stream)
				.map(ballotType -> {
					final Map<String, VoteTypeAttributeIds> voteTypeAttributeIdsMap = new HashMap<>();

					final StandardBallotType standardBallot = ballotType.getStandardBallot();
					if (standardBallot != null) {
						voteTypeAttributeIdsMap.putAll(generateVoteTypeAttributeIds(Stream.of(standardBallot),
								StandardBallotType::getQuestionIdentification, StandardBallotType::getAnswer,
								StandardAnswerType::getAnswerIdentification));
					}

					final VariantBallotType variantBallot = ballotType.getVariantBallot();
					if (variantBallot != null) {
						voteTypeAttributeIdsMap.putAll(generateVoteTypeAttributeIds(variantBallot.getStandardQuestion().stream(),
								StandardQuestionType::getQuestionIdentification, StandardQuestionType::getAnswer,
								StandardAnswerType::getAnswerIdentification));

						final List<TieBreakQuestionType> tieBreakQuestion = variantBallot.getTieBreakQuestion();
						if (tieBreakQuestion != null) {
							voteTypeAttributeIdsMap.putAll(generateVoteTypeAttributeIds(variantBallot.getTieBreakQuestion().stream(),
									TieBreakQuestionType::getQuestionIdentification, TieBreakQuestionType::getAnswer,
									TiebreakAnswerType::getAnswerIdentification));
						}
					}

					return voteTypeAttributeIdsMap;
				}).flatMap(map -> map.entrySet().stream())
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
	}

	private static <S, T> Map<String, VoteTypeAttributeIds> generateVoteTypeAttributeIds(final Stream<S> questions,
			final Function<S, String> getQuestionIdentification, final Function<S, List<T>> getAnswer,
			final Function<T, String> getAnswerIdentification) {
		return questions
				.collect(Collectors.toMap(
						getQuestionIdentification,
						question -> {
							final String attributeQuestionId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);
							final Map<String, String> answerTypeAttributeId = getAnswer.apply(question).stream()
									.collect(Collectors.toMap(
											getAnswerIdentification,
											ignored -> random.genRandomBase16String(Constants.BASE16_ID_LENGTH)));
							return new VoteTypeAttributeIds(attributeQuestionId, answerTypeAttributeId);
						}));
	}

	private static Map<String, ElectionTypeAttributeIds> generateElectionTypeAttributeIds(final Configuration configuration) {
		return configuration.getContest().getElectionInformation().stream()
				.collect(Collectors.toMap(
						electionInformationType -> electionInformationType.getElection().getElectionIdentification(),
						electionInformationType -> {
							// generate an attribute id for the attribute candidates
							final String candidatesAttributeId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);

							// generate an attribute id for all candidates
							final Map<String, String> candidateAttributeIdsMap = generateCandidateAttributeIdsMap(electionInformationType);

							// generate an attribute id for the attribute lists if there is at least one non empty list
							final boolean electionWithLists = electionInformationType.getList().stream().anyMatch(not(ListType::isListEmpty));
							final String listsAttributeId = electionWithLists ? random.genRandomBase16String(Constants.BASE16_ID_LENGTH) : null;

							final Map<String, String> listAttributeIdsMap = electionWithLists
									// generate an attribute id for all lists if there is at least one non empty list
									? electionInformationType.getList().stream().collect(Collectors.toMap(
									ListType::getListIdentification,
									ignored -> random.genRandomBase16String(Constants.BASE16_ID_LENGTH)))
									// generate an attribute for all candidate's dummy lists otherwise
									: electionInformationType.getCandidate().stream().collect(Collectors.toMap(
									CandidateType::getCandidateIdentification,
									ignored -> random.genRandomBase16String(Constants.BASE16_ID_LENGTH))
							);

							return new ElectionTypeAttributeIds(candidatesAttributeId, candidateAttributeIdsMap, listsAttributeId,
									listAttributeIdsMap);
						}));
	}

	private static Map<String, String> generateCandidateAttributeIdsMap(final ElectionInformationType electionInformationType) {
		// generate an attribute id for all candidate identifications
		final Map<String, String> candidateAttributeIdsMap = electionInformationType.getCandidate().stream()
				.collect(Collectors.toMap(CandidateType::getCandidateIdentification,
						ignored -> random.genRandomBase16String(Constants.BASE16_ID_LENGTH)));

		// generate an attribute id for all blank candidates, if write-ins allowed generate also for all write-in candidates
		final String blankCandidateAttributeId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);
		final String writeInCandidateAttributeId = random.genRandomBase16String(Constants.BASE16_ID_LENGTH);
		candidateAttributeIdsMap.putAll(electionInformationType.getList().stream()
				.filter(ListType::isListEmpty)
				.map(ListType::getCandidatePosition)
				.flatMap(List::stream)
				.map(CandidatePositionType::getCandidateListIdentification)
				.distinct()
				.map(candidateListIdentification -> {
					final Map<String, String> candidateAttributeIds = new HashMap<>(Map.of(candidateListIdentification, blankCandidateAttributeId));
					if (electionInformationType.getElection().isWriteInsAllowed()) {
						candidateAttributeIds.put(ALIAS_PREFIX_WRITE_IN + candidateListIdentification, writeInCandidateAttributeId);
					}
					return candidateAttributeIds;
				})
				.flatMap(map -> map.entrySet().stream())
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));

		return candidateAttributeIdsMap;
	}

	private static ArrayNode createElectionEvents(final Configuration configuration, final ObjectNode electionEventId,
			final ObjectNode administrationAuthorityId) {
		final ContestType contestType = configuration.getContest();
		final String contestDescription = contestType.getContestDescription().getContestDescriptionInfo().stream()
				.filter(contestDescriptionInfo -> contestDescriptionInfo.getLanguage().equals(LanguageType.DE))
				.map(ContestDescriptionInformationType.ContestDescriptionInfo::getContestDescription)
				.collect(MoreCollectors.onlyElement());
		final String gracePeriod = configuration.getAuthorizations().getAuthorization().get(0).getAuthorizationGracePeriod().toString();

		final ObjectNode electionEvent = objectMapper.createObjectNode()
				.put(JsonConstants.ID, electionEventId.get(JsonConstants.ELECTION_EVENT).get(JsonConstants.ID).asText())
				.put(JsonConstants.DEFAULT_TITLE, contestDescription)
				.put(JsonConstants.DEFAULT_DESCRIPTION, contestDescription)
				.put(JsonConstants.ALIAS, contestType.getContestIdentification())
				.put(JsonConstants.DATE_FROM, contestType.getEvotingFromDate().toXMLFormat())
				.put(JsonConstants.DATE_TO, contestType.getEvotingToDate().toXMLFormat())
				.put(JsonConstants.GRACE_PERIOD, gracePeriod)
				.setAll(administrationAuthorityId);

		return objectMapper.createArrayNode().add(electionEvent);
	}

	private static ArrayNode createSettings(final ObjectNode electionEventId) {
		return objectMapper.createArrayNode()
				.add(objectMapper.createObjectNode()
						.setAll(electionEventId));
	}

	private static ArrayNode createBallots(final List<AuthorizationType> authorizationTypes, final ObjectNode electionEventId,
			final Map<String, AuthorizationTypeIds> authorizationTypeIdsMap, final Map<String, List<Contest>> domainOfInfluenceToContests) {
		return IntStream.range(0, authorizationTypes.size())
				.mapToObj(index -> {
					final AuthorizationType authorizationType = authorizationTypes.get(index);
					final AuthorizationTypeIds authorizationTypeIds = authorizationTypeIdsMap.get(authorizationType.getAuthorizationIdentification());
					final ObjectNode ballotId = authorizationTypeIds.ballotId();
					return createBallot(authorizationType, electionEventId, ballotId, index + 1, domainOfInfluenceToContests);
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ObjectNode createBallot(final AuthorizationType authorizationType, final ObjectNode electionEventId, final ObjectNode ballotId,
			final int index, final Map<String, List<Contest>> domainOfInfluenceToContests) {
		final ObjectNode ballot = objectMapper.createObjectNode()
				.put(JsonConstants.ID, ballotId.get(JsonConstants.BALLOT).get(JsonConstants.ID).asText())
				.put(JsonConstants.DEFAULT_TITLE, PREFIX_BALLOT + authorizationType.getAuthorizationName())
				.put(JsonConstants.DEFAULT_DESCRIPTION, PREFIX_BALLOT + authorizationType.getAuthorizationAlias())
				.put(JsonConstants.ALIAS, PREFIX_BALLOT + index)
				.put(JsonConstants.STATUS, STATUS_LOCKED)
				.setAll(electionEventId);

		final ArrayNode contests = authorizationType.getAuthorizationObject().stream()
				.map(AuthorizationObjectType::getDomainOfInfluence)
				.map(DomainOfInfluenceType::getId)
				.flatMap(domainOfInfluenceType -> checkNotNull(domainOfInfluenceToContests.get(domainOfInfluenceType),
						"The domain of influence id of the authorization object does not exist.").stream())
				.map(Contest::contest)
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);

		return ballot.set(JsonConstants.CONTESTS, contests);
	}

	private static ArrayNode createBallotBoxes(final List<AuthorizationType> authorizationTypes, final ObjectNode electionEventId,
			final Map<String, AuthorizationTypeIds> authorizationTypeIdsMap, final ObjectNode electoralAuthorityId) {
		return authorizationTypes.stream()
				.map(authorizationType -> {
					final AuthorizationTypeIds authorizationTypeIds = authorizationTypeIdsMap.get(authorizationType.getAuthorizationIdentification());
					final ObjectNode ballotId = authorizationTypeIds.ballotId();
					final ObjectNode ballotBoxId = authorizationTypeIds.ballotBoxId();
					return createBallotBox(authorizationType, electionEventId, ballotId, ballotBoxId, electoralAuthorityId);
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ObjectNode createBallotBox(final AuthorizationType authorizationType, final ObjectNode electionEventId,
			final ObjectNode ballotId, final ObjectNode ballotBoxId, final ObjectNode electoralAuthorityId) {
		final ObjectNode ballotBox = objectMapper.createObjectNode()
				.put(JsonConstants.ID, ballotBoxId.get(JsonConstants.BALLOT_BOX).get(JsonConstants.ID).asText())
				.put(JsonConstants.DEFAULT_TITLE, authorizationType.getAuthorizationName())
				.put(JsonConstants.DEFAULT_DESCRIPTION, authorizationType.getAuthorizationAlias())
				.put(JsonConstants.ALIAS, authorizationType.getAuthorizationIdentification())
				.put(JsonConstants.DATE_FROM, authorizationType.getAuthorizationFromDate().toXMLFormat())
				.put(JsonConstants.DATE_TO, authorizationType.getAuthorizationToDate().toXMLFormat())
				.put(JsonConstants.TEST, String.valueOf(authorizationType.isAuthorizationTest()))
				.put(JsonConstants.STATUS, STATUS_LOCKED)
				.put(JsonConstants.GRACE_PERIOD, authorizationType.getAuthorizationGracePeriod().toString());

		ballotBox.setAll(electionEventId);
		ballotBox.setAll(ballotId);
		ballotBox.setAll(electoralAuthorityId);

		return ballotBox;
	}

	private static ArrayNode createVotingCardSets(final Configuration configuration, final ObjectNode electionEventId,
			final Map<String, AuthorizationTypeIds> authorizationTypeIdsMap) {
		return configuration.getAuthorizations().getAuthorization().stream()
				.map(authorizationType -> {
					final AuthorizationTypeIds authorizationTypeIds = authorizationTypeIdsMap.get(authorizationType.getAuthorizationIdentification());
					final ObjectNode ballotBoxId = authorizationTypeIds.ballotBoxId();
					final String votingCardSetId = authorizationTypeIds.votingCardSetId();

					return createVotingCardSet(configuration, authorizationType, electionEventId, ballotBoxId, votingCardSetId);
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ObjectNode createVotingCardSet(final Configuration configuration, final AuthorizationType authorizationType,
			final ObjectNode electionEventId, final ObjectNode ballotBoxId, final String votingCardSetId) {
		final int numberOfVotingCardsToGenerate = (int) configuration.getRegister().getVoter().stream()
				.filter(voterType -> voterType.getAuthorization().equals(authorizationType.getAuthorizationIdentification()))
				.count();

		final ObjectNode votingCardSet = objectMapper.createObjectNode()
				.put(JsonConstants.ID, votingCardSetId)
				.put(JsonConstants.DEFAULT_TITLE, PREFIX_VOTING_CARD_SET + authorizationType.getAuthorizationName())
				.put(JsonConstants.DEFAULT_DESCRIPTION, PREFIX_VOTING_CARD_SET + authorizationType.getAuthorizationAlias())
				.put(JsonConstants.ALIAS, PREFIX_VOTING_CARD_SET + authorizationType.getAuthorizationIdentification())
				.put(JsonConstants.NUMBER_OF_VOTING_CARDS_TO_GENERATE, numberOfVotingCardsToGenerate)
				.put(JsonConstants.VERIFICATION_CARD_SET_ID, random.genRandomBase16String(Constants.BASE16_ID_LENGTH))
				.put(JsonConstants.STATUS, STATUS_LOCKED);

		votingCardSet.setAll(electionEventId);
		votingCardSet.setAll(ballotBoxId);

		return votingCardSet;
	}

	private static ArrayNode createElectoralAuthorities(final Configuration configuration, final ObjectNode electionEventId,
			final ObjectNode electoralAuthorityId) {
		final ElectoralAuthorityType electoralAuthorityType = configuration.getContest().getElectoralAuthority();
		final ArrayNode electoralBoard = electoralAuthorityType.getElectoralAuthorityMembers().getElectoralAuthorityMemberName().stream()
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);

		final ObjectNode electoralAuthority = objectMapper.createObjectNode()
				.put(JsonConstants.ID, electoralAuthorityId.get(JsonConstants.ELECTORAL_AUTHORITY).get(JsonConstants.ID).asText())
				.put(JsonConstants.DEFAULT_TITLE, electoralAuthorityType.getElectoralAuthorityName())
				.put(JsonConstants.DEFAULT_DESCRIPTION, electoralAuthorityType.getElectoralAuthorityDescription())
				.put(JsonConstants.ALIAS, electoralAuthorityType.getElectoralAuthorityIdentification())
				.put(JsonConstants.MIX_DEC_KEY, (String) null)
				.put(JsonConstants.STATUS, STATUS_LOCKED);

		electoralAuthority.set(JsonConstants.ELECTORAL_BOARD, electoralBoard);
		electoralAuthority.setAll(electionEventId);

		return objectMapper.createArrayNode().add(electoralAuthority);
	}

	private static ArrayNode createAdministrationAuthorities(final ObjectNode administrationAuthorityId) {
		// hard coded until admin board information is in configuration-anonymized.
		final String defaultTitle = "Admin Board";
		final String defaultDescription = "AB_DESCRIPTION";
		final String alias = "AB_ALIAS";
		final String minimumThreshold = "1";
		final ArrayNode administrationBoard = objectMapper.createArrayNode();
		administrationBoard.add("AB1");
		administrationBoard.add("AB2");

		final ObjectNode administrationAuthority = objectMapper.createObjectNode()
				.put(JsonConstants.ID, administrationAuthorityId.get(JsonConstants.ADMINISTRATION_AUTHORITY).get(JsonConstants.ID).asText())
				.put(JsonConstants.DEFAULT_TITLE, defaultTitle)
				.put(JsonConstants.DEFAULT_DESCRIPTION, defaultDescription)
				.put(JsonConstants.ALIAS, alias)
				.put(JsonConstants.MINIMUM_THRESHOLD, minimumThreshold)
				.put(JsonConstants.STATUS, STATUS_LOCKED)
				.set(JsonConstants.ADMINISTRATION_BOARD, administrationBoard);

		return objectMapper.createArrayNode().add(administrationAuthority);
	}

	private static ArrayNode createTranslations(final List<AuthorizationType> authorizationTypes,
			final Map<String, AuthorizationTypeIds> authorizationTypeIdsMap, final Map<String, List<Translation>> domainOfInfluenceToTranslations) {
		return authorizationTypes.stream()
				.map(authorizationType -> {
					final AuthorizationTypeIds authorizationTypeIds = authorizationTypeIdsMap.get(authorizationType.getAuthorizationIdentification());
					final ObjectNode ballotId = authorizationTypeIds.ballotId();
					return addBallotIdToTranslations(authorizationType, ballotId, domainOfInfluenceToTranslations);
				})
				.reduce(objectMapper.createArrayNode(), ArrayNode::addAll);
	}

	private static ArrayNode addBallotIdToTranslations(final AuthorizationType authorizationType, final ObjectNode ballotId,
			final Map<String, List<Translation>> domainOfInfluenceToTranslations) {
		// group by locale the translations belonging to the same domain of influence
		final Map<String, List<Translation>> localeToTranslations = authorizationType.getAuthorizationObject().stream()
				.map(AuthorizationObjectType::getDomainOfInfluence)
				.map(DomainOfInfluenceType::getId)
				.flatMap(domainOfInfluenceType -> checkNotNull(domainOfInfluenceToTranslations.get(domainOfInfluenceType),
						"The domain of influence id of the authorization object does not exist.").stream())
				.collect(Collectors.groupingBy(Translation::locale));

		// merge the texts of the translations belonging to the same domain of influence and locale
		return localeToTranslations.keySet().stream()
				.map(locale -> new Translation(locale, localeToTranslations.get(locale).stream()
						.map(Translation::texts)
						.reduce(objectMapper.createObjectNode(), ObjectNode::setAll)))
				.map(translation -> createGenericTranslation(translation.texts(), translation.locale(), ballotId))
				.reduce(objectMapper.createArrayNode(), ArrayNode::add, ArrayNode::addAll);
	}

	private static ObjectNode createGenericTranslation(final ObjectNode texts, final String locale, final ObjectNode ballotId) {
		return ((ObjectNode) objectMapper.createObjectNode()
				.put(JsonConstants.LOCALE, locale)
				.put(JsonConstants.STATUS, STATUS_LOCKED)
				.set(JsonConstants.TEXTS, texts))
				.setAll(ballotId);
	}

	private static ObjectNode createGenericElectionsConfig(final ArrayNode electionEvents, final ArrayNode settings, final ArrayNode ballots,
			final ArrayNode ballotBoxes, final ArrayNode votingCardSets, final ArrayNode electoralAuthorities,
			final ArrayNode administrationAuthorities, final ArrayNode translations) {

		final ObjectNode electionsConfig = objectMapper.createObjectNode();
		electionsConfig.put(JsonConstants.RESOURCE_TYPE, RESOURCE_TYPE_CONFIGURATION);
		electionsConfig.set(JsonConstants.ELECTION_EVENTS, electionEvents);
		electionsConfig.set(JsonConstants.SETTINGS, settings);
		electionsConfig.set(JsonConstants.BALLOTS, ballots);
		electionsConfig.set(JsonConstants.BALLOT_BOXES, ballotBoxes);
		electionsConfig.set(JsonConstants.VOTING_CARD_SETS, votingCardSets);
		electionsConfig.set(JsonConstants.ELECTORAL_AUTHORITIES, electoralAuthorities);
		electionsConfig.set(JsonConstants.ADMINISTRATION_AUTHORITIES, administrationAuthorities);
		electionsConfig.set(JsonConstants.TRANSLATIONS, translations);

		return electionsConfig;
	}

	public record AuthorizationTypeIds(ObjectNode ballotId, ObjectNode ballotBoxId, String votingCardSetId) {

	}

	public record VoteTypeAttributeIds(String attributeQuestionId, Map<String, String> attributeAnswerId) {

	}

	/**
	 * @param listsAttributeId    null if there are no non-empty lists in the election.
	 * @param listAttributeIdsMap null if there are no non-empty lists in the election.
	 */
	public record ElectionTypeAttributeIds(String candidatesAttributeId, Map<String, String> candidateAttributeIdsMap, String listsAttributeId,
										   Map<String, String> listAttributeIdsMap) {

	}
}
