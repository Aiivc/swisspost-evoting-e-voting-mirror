/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_CONFIGURE;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.xml.datatype.XMLGregorianCalendar;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateUtils;
import ch.post.it.evoting.evotinglibraries.domain.common.ExtendedAuthenticationFactorType;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectoralBoardType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupDescriptionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.PreconfigureSummary;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.VerificationCardSetSummary;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
public class SummaryService {

	private final String electionEventSeed;
	private final WorkflowService workflowService;
	private final EvotingConfigService evotingConfigService;
	private final ElectionEventService electionEventService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;

	public SummaryService(
			@Value("${sdm.election-event-seed}")
			final String electionEventSeed,
			final WorkflowService workflowService,
			final EvotingConfigService evotingConfigService,
			final ElectionEventService electionEventService,
			final ElectionEventContextPayloadService electionEventContextPayloadService) {
		this.electionEventSeed = validateSeed(electionEventSeed);
		this.workflowService = workflowService;
		this.evotingConfigService = evotingConfigService;
		this.electionEventService = electionEventService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
	}

	/**
	 * Builds the {@link ConfigurationSummary} from the given {@code configuration}.
	 *
	 * @param configuration the configuration anonymized file.
	 * @return the configuration summary.
	 * @throws NullPointerException if {@code configuration} is null.
	 */
	public ConfigurationSummary getConfigurationSummary(final Configuration configuration) {
		checkNotNull(configuration);

		return buildConfigurationSummary(configuration);
	}

	/**
	 * Reads the configuration anonymized XML file and builds the {@link ConfigurationSummary}.
	 *
	 * @return the serialized ConfigurationSummary object.
	 */
	public ConfigurationSummary getConfigurationSummary() {
		final Configuration configuration = evotingConfigService.load();

		checkState(configuration.getHeader().getVoterTotal() == configuration.getRegister().getVoter().size(),
				"The counted number of voters in the configuration-anonymized does not equal the voter total.");

		return buildConfigurationSummary(configuration);
	}

	private ConfigurationSummary buildConfigurationSummary(final Configuration configuration) {
		final ContestType contest = configuration.getContest();
		final String contestIdentification = contest.getContestIdentification();
		final ImmutableMap<String, String> contestDescription = contest.getContestDescription().getContestDescriptionInfo().stream()
				.collect(toImmutableMap(
						contestDescriptionInfo -> contestDescriptionInfo.getLanguage().value(),
						ContestDescriptionInformationType.ContestDescriptionInfo::getContestDescription)
				);
		final XMLGregorianCalendar contestDate = contest.getContestDate();
		final XMLGregorianCalendar evotingFromDate = contest.getEvotingFromDate();
		final XMLGregorianCalendar evotingToDate = contest.getEvotingToDate();
		final int voterTotal = configuration.getHeader().getVoterTotal();
		final ExtendedAuthenticationFactorType extendedAuthenticationFactorType = ExtendedAuthenticationFactorType.from(
				contest.getExtendedAuthenticationKeys().getKeyName().getFirst());

		final ElectoralBoardType electoralBoard = contest.getElectoralBoard();
		final ElectoralBoardSummary electoralBoardSummary = new ElectoralBoardSummary.Builder()
				.setElectoralBoardIdentification(electoralBoard.getElectoralBoardIdentification())
				.setElectoralBoardName(electoralBoard.getElectoralBoardName())
				.setElectoralBoardDescription(electoralBoard.getElectoralBoardDescription())
				.setElectoralBoardMembers(ImmutableList.from(electoralBoard.getElectoralBoardMembers().getElectoralBoardMemberName()))
				.build();

		final ImmutableList<AuthorizationType> authorizations = ImmutableList.from(configuration.getAuthorizations().getAuthorization());
		final ImmutableList<AuthorizationSummary> authorizationsList = authorizations.stream()
				.map(authorizationType -> getAuthorizationSummary(authorizationType, configuration.getRegister()))
				.collect(toImmutableList());

		final ImmutableList<ElectionGroupSummary> electionGroupList = contest.getElectionGroup().stream()
				.map(electionGroupType -> getElectionGroupSummary(electionGroupType, authorizationsList)).collect(toImmutableList());

		final ImmutableList<VoteSummary> voteList = contest.getVoteInformation().stream()
				.map(voteInformationType -> getVoteSummary(voteInformationType, authorizationsList))
				.collect(toImmutableList());

		final ImmutableList<PresentationGroupSummary> presentationGroupList = contest.getPresentationGroups().getPresentationGroup().stream()
				.map(this::getPresentationGroupSummary)
				.collect(toImmutableList());

		ConfigurationSummary.Builder configurationSummaryBuilder = new ConfigurationSummary.Builder()
				.setContestIdentification(contestIdentification)
				.setContestDescription(contestDescription)
				.setContestDate(LocalDateUtils.fromXMLGregorianCalendar(contestDate))
				.setElectionEventSeed(electionEventSeed)
				.setEvotingFromDate(LocalDateTimeUtils.fromXMLGregorianCalendar(evotingFromDate))
				.setEvotingToDate(LocalDateTimeUtils.fromXMLGregorianCalendar(evotingToDate))
				.setGracePeriod(authorizations.get(0).getAuthorizationGracePeriod())
				.setVoterTotal(voterTotal)
				.setExtendedAuthenticationFactorType(extendedAuthenticationFactorType)
				.setElectoralBoard(electoralBoardSummary)
				.setElectionGroups(electionGroupList)
				.setVotes(voteList)
				.setPresentationGroups(presentationGroupList)
				.setAuthorizations(authorizationsList)
				.setConfigurationSignature(new String(configuration.getSignature().getSignatureValue().getValue(), StandardCharsets.UTF_8));

		if (workflowService.isStepComplete(PRE_CONFIGURE)) {
			final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(
					electionEventService.findElectionEventId());
			final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
			final ImmutableList<VerificationCardSetSummary> verificationCardSetSummaryList = electionEventContext.verificationCardSetContexts()
					.stream()
					.map(this::getVerificationCardSetSummary)
					.collect(toImmutableList());

			final PreconfigureSummary preconfigureSummary = new PreconfigureSummary.Builder()
					.setEncryptionGroup(electionEventContextPayload.getEncryptionGroup())
					.setMaximumNumberOfVotingOptions(electionEventContext.maximumNumberOfVotingOptions())
					.setMaximumNumberOfSelections(electionEventContext.maximumNumberOfSelections())
					.setMaximumNumberOfWriteInsPlusOne(electionEventContext.maximumNumberOfWriteInsPlusOne())
					.setVerificationCardSets(verificationCardSetSummaryList)
					.build();

			configurationSummaryBuilder = configurationSummaryBuilder.setPreconfigureSummary(preconfigureSummary);
		}

		return configurationSummaryBuilder.build();
	}

	private AuthorizationSummary getAuthorizationSummary(final AuthorizationType authorizationType, final RegisterType registerType) {
		final ImmutableList<AuthorizationObjectType> authorizationObjects = ImmutableList.from(authorizationType.getAuthorizationObject());
		final ImmutableList<String> domainOfInfluenceIdentifications = authorizationObjects.stream()
				.map(AuthorizationObjectType::getDomainOfInfluence)
				.map(DomainOfInfluenceType::getDomainOfInfluenceIdentification)
				.collect(toImmutableList());

		final long voterCount = registerType.getVoter().stream()
				.filter(voterType -> voterType.getAuthorization().equals(authorizationType.getAuthorizationIdentification()))
				.count();

		return new AuthorizationSummary.Builder()
				.setAuthorizationIdentification(authorizationType.getAuthorizationIdentification())
				.setAuthorizationName(authorizationType.getAuthorizationName())
				.setIsTest(authorizationType.isAuthorizationTest())
				.setFromDate(LocalDateTimeUtils.fromXMLGregorianCalendar(authorizationType.getAuthorizationFromDate()))
				.setToDate(LocalDateTimeUtils.fromXMLGregorianCalendar(authorizationType.getAuthorizationToDate()))
				.setNumberOfVoters(voterCount)
				.setDomainOfInfluenceIdentifications(domainOfInfluenceIdentifications)
				.build();
	}

	private ElectionGroupSummary getElectionGroupSummary(final ElectionGroupType electionGroupType,
			final ImmutableList<AuthorizationSummary> authorizations) {
		final String domainOfInfluence = electionGroupType.getDomainOfInfluence();
		final ImmutableList<AuthorizationSummary> electionGroupAuthorizations = authorizations.stream()
				.filter(authorizationSummary -> authorizationSummary.getDomainOfInfluenceIdentifications().stream()
						.anyMatch(domainOfInfluenceIdentification -> domainOfInfluenceIdentification.equals(domainOfInfluence)))
				.collect(toImmutableList());
		return new ElectionGroupSummary(electionGroupType.getElectionGroupIdentification(),
				electionGroupType.getElectionGroupPosition(),
				electionGroupType.getElectionInformation().stream().map(this::getElectionSummary).collect(toImmutableList()),
				electionGroupAuthorizations
		);
	}

	private ElectionSummary getElectionSummary(final ElectionInformationType electionInformationType) {
		final ElectionType election = electionInformationType.getElection();

		final ImmutableMap<String, String> descriptionList = election.getElectionDescription().getElectionDescriptionInfo().stream()
				.collect(toImmutableMap(
						descriptionInfo -> descriptionInfo.getLanguage().value(),
						ElectionDescriptionInformationType.ElectionDescriptionInfo::getElectionDescription)
				);

		final Integer primarySecondaryType = election.getReferencedElection().stream()
				// When the election is primary, the election relation is 2, when it is secondary, the election relation is 1.
				// Therefore, the primarySecondaryType is 1 when the election is primary and 2 when the election is secondary.
				.map(referencedElection -> 3 - referencedElection.getElectionRelation().intValueExact())
				.findFirst()
				.orElse(0);

		return new ElectionSummary.Builder()
				.setElectionIdentification(election.getElectionIdentification())
				.setElectionPosition(election.getElectionPosition())
				.setElectionType(election.getTypeOfElection().intValueExact())
				.setPrimarySecondaryType(primarySecondaryType)
				.setElectionDescription(descriptionList)
				.setNumberOfMandates(election.getNumberOfMandates())
				.setWriteInsAllowed(election.isWriteInsAllowed())
				.setCandidateAccumulation(election.getCandidateAccumulation().intValueExact())
				.setNumberOfCandidates(electionInformationType.getCandidate().size())
				.setNumberOfNonEmptyLists(electionInformationType.getList().size())
				.setNumberOfUnionLists(electionInformationType.getListUnion().size())
				.build();

	}

	private VoteSummary getVoteSummary(final VoteInformationType voteInformationType, final ImmutableList<AuthorizationSummary> authorizations) {
		final VoteType vote = voteInformationType.getVote();
		final ImmutableMap<String, String> voteDescription = vote.getVoteDescription().getVoteDescriptionInfo().stream()
				.collect(toImmutableMap(
						descriptionInfo -> descriptionInfo.getLanguage().value(),
						VoteDescriptionInformationType.VoteDescriptionInfo::getVoteDescription)
				);

		final String domainOfInfluence = vote.getDomainOfInfluence();
		final ImmutableList<AuthorizationSummary> voteAuthorizations = authorizations.stream()
				.filter(authorizationSummary -> authorizationSummary.getDomainOfInfluenceIdentifications().stream()
						.anyMatch(domainOfInfluenceIdentification -> domainOfInfluenceIdentification.equals(domainOfInfluence)))
				.collect(toImmutableList());

		final ImmutableList<BallotSummary> ballots = vote.getBallot().stream().map(this::getBallotSummary).collect(toImmutableList());

		return new VoteSummary(vote.getVoteIdentification(), vote.getVotePosition(), voteDescription, domainOfInfluence, voteAuthorizations, ballots);
	}

	private BallotSummary getBallotSummary(final BallotType ballotType) {
		final String ballotIdentification = ballotType.getBallotIdentification();
		final int ballotPosition = ballotType.getBallotPosition();
		final ImmutableMap<String, String> ballotDescription = ballotType.getBallotDescription().getBallotDescriptionInfo().stream()
				.collect(toImmutableMap(
						descriptionInfo -> descriptionInfo.getLanguage().value(),
						BallotDescriptionInformationType.BallotDescriptionInfo::getBallotDescriptionLong)
				);

		final List<QuestionSummary> questions = new ArrayList<>();
		final StandardBallotType standardBallot = ballotType.getStandardBallot();
		if (standardBallot != null) {
			final ImmutableMap<String, String> questionInfo = getQuestionInfo(standardBallot.getBallotQuestion());
			final ImmutableList<AnswerSummary> answerList = getAnswerSummaries(standardBallot.getAnswer());

			questions.add(new QuestionSummary(1, standardBallot.getQuestionNumber(), questionInfo, answerList));
		}

		final VariantBallotType variantBallot = ballotType.getVariantBallot();
		if (variantBallot != null) {
			variantBallot.getStandardQuestion().forEach(standardQuestionType -> {
				final ImmutableMap<String, String> questionInfo = getQuestionInfo(standardQuestionType.getBallotQuestion());
				final ImmutableList<AnswerSummary> answerList = getAnswerSummaries(standardQuestionType.getAnswer());

				questions.add(new QuestionSummary(standardQuestionType.getQuestionPosition(), standardQuestionType.getQuestionNumber(), questionInfo,
						answerList));
			});
			variantBallot.getTieBreakQuestion().forEach(tieBreakQuestionType -> {
				final ImmutableMap<String, String> questionInfo = getQuestionInfo(tieBreakQuestionType.getBallotQuestion());
				final ImmutableList<AnswerSummary> answerList = tieBreakQuestionType.getAnswer().stream()
						.map(tiebreakAnswerType -> {
							final ImmutableMap<String, String> answers = tiebreakAnswerType.getAnswerInfo().stream()
									.collect(toImmutableMap(
											answerInfo -> answerInfo.getLanguage().value(),
											AnswerInformationType::getAnswer)
									);
							return new AnswerSummary(tiebreakAnswerType.getAnswerPosition(), answers);

						})
						.collect(toImmutableList());

				questions.add(new QuestionSummary(tieBreakQuestionType.getQuestionPosition(), tieBreakQuestionType.getQuestionNumber(), questionInfo,
						answerList));
			});
		}

		return new BallotSummary(ballotIdentification, ballotPosition, ballotDescription, ImmutableList.from(questions));
	}

	private ImmutableMap<String, String> getQuestionInfo(final BallotQuestionType ballotQuestionType) {
		return ballotQuestionType.getBallotQuestionInfo().stream()
				.collect(toImmutableMap(
						descriptionInfo -> descriptionInfo.getLanguage().value(),
						BallotQuestionType.BallotQuestionInfo::getBallotQuestion)
				);
	}

	private ImmutableList<AnswerSummary> getAnswerSummaries(final List<StandardAnswerType> standardAnswers) {
		return standardAnswers.stream()
				.map(standardAnswerType -> {
					final ImmutableMap<String, String> answers = standardAnswerType.getAnswerInfo().stream()
							.collect(toImmutableMap(answerInfo -> answerInfo.getLanguage().value(), AnswerInformationType::getAnswer));
					return new AnswerSummary(standardAnswerType.getAnswerPosition(), answers);
				})
				.collect(toImmutableList());
	}

	private PresentationGroupSummary getPresentationGroupSummary(final PresentationGroupType presentationGroupType) {
		final PresentationGroupSummary.Builder builder = new PresentationGroupSummary.Builder()
				.setPresentationGroupIdentification(presentationGroupType.getPresentationGroupIdentification())
				.setPresentationGroupPosition(presentationGroupType.getPosition())
				.setPresentationGroupDescription(presentationGroupType.getPresentationGroupDescriptions().getPresentationGroupDescription().stream()
						.collect(toImmutableMap(
								descriptionInfo -> descriptionInfo.getLanguage().value(),
								PresentationGroupDescriptionType::getDescription)
						))
				.setAbstentionAllowed(presentationGroupType.isAbstentionAllowed())
				.setVoteIdentifications(
						Objects.nonNull(presentationGroupType.getVotes()) ?
								presentationGroupType.getVotes().getVote().stream()
										.map(PresentationGroupVoteType::getVoteIdentification)
										.collect(toImmutableList()) :
								ImmutableList.emptyList())
				.setElectionGroupIdentifications(
						Objects.nonNull(presentationGroupType.getElectionGroups()) ?
								presentationGroupType.getElectionGroups().getElectionGroup().stream()
										.map(PresentationGroupElectionGroupType::getElectionGroupIdentification)
										.collect(toImmutableList()) :
								ImmutableList.emptyList());

		return builder.build();
	}

	private VerificationCardSetSummary getVerificationCardSetSummary(final VerificationCardSetContext verificationCardSetContext) {
		return new VerificationCardSetSummary.Builder()
				.setVerificationCardSetAlias(verificationCardSetContext.getVerificationCardSetAlias())
				.setTestBallotBox(verificationCardSetContext.isTestBallotBox())
				.setNumberOfEligibleVoters(verificationCardSetContext.getNumberOfEligibleVoters())
				.setNumberOfVotingOptions(verificationCardSetContext.getNumberOfVotingOptions())
				.setGracePeriod(verificationCardSetContext.getGracePeriod())
				.build();
	}
}
