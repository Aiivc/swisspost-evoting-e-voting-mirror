/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_CONFIGURE;
import static com.google.common.base.Preconditions.checkState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.xml.datatype.XMLGregorianCalendar;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AdminBoardType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectoralBoardType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.securedatamanager.shared.process.CantonConfigFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.CantonConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.PreconfigureSummary;
import ch.post.it.evoting.securedatamanager.shared.process.summary.preconfigure.VerificationCardSetSummary;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
public class SummaryService {

	private final WorkflowService workflowService;
	private final CantonConfigService cantonConfigService;
	private final CantonConfigFileRepository cantonConfigFileRepository;
	private final ElectionEventService electionEventService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;

	public SummaryService(final WorkflowService workflowService, final CantonConfigService cantonConfigService,
			final CantonConfigFileRepository cantonConfigFileRepository, final ElectionEventService electionEventService,
			final ElectionEventContextPayloadService electionEventContextPayloadService) {
		this.workflowService = workflowService;
		this.cantonConfigService = cantonConfigService;
		this.cantonConfigFileRepository = cantonConfigFileRepository;
		this.electionEventService = electionEventService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
	}

	/**
	 * Reads the configuration anonymized XML file.
	 *
	 * @return the serialized ContestSummary object.
	 */
	public ContestSummary getContestSummary() {
		final Configuration configuration;
		if (workflowService.isStepComplete(PRE_CONFIGURE)) {
			final String electionEventId = electionEventService.findElectionEventId();
			configuration = cantonConfigService.load(electionEventId);
		} else {
			configuration = cantonConfigFileRepository.loadPreConfiguration().orElseThrow(() -> new IllegalArgumentException(
					"A configuration-anonymized.xml file in sdm/input is needed for the election event pre-configuration."));
		}

		checkState(configuration.getHeader().getVoterTotal() == configuration.getRegister().getVoter().size(),
				"The counted number of voters in the configuration-anonymized does not equal the voter total.");

		final ContestType contest = configuration.getContest();
		final String contestIdentification = contest.getContestIdentification();
		final Map<String, String> contestDescription = contest.getContestDescription().getContestDescriptionInfo().stream()
				.collect(Collectors.toMap(contestDescriptionInfo -> contestDescriptionInfo.getLanguage().value(),
						ContestDescriptionInformationType.ContestDescriptionInfo::getContestDescription));
		final XMLGregorianCalendar contestDate = contest.getContestDate();
		final XMLGregorianCalendar evotingFromDate = contest.getEvotingFromDate();
		final XMLGregorianCalendar evotingToDate = contest.getEvotingToDate();
		final int voterTotal = configuration.getHeader().getVoterTotal();
		final List<String> extendedAuthenticationType = contest.getExtendedAuthenticationKeys().getKeyName();

		final AdminBoardType adminBoard = contest.getAdminBoard();
		final AdminBoardSummary adminBoardSummary = new AdminBoardSummary.Builder()
				.adminBoardId(adminBoard.getAdminBoardIdentification())
				.adminBoardName(adminBoard.getAdminBoardName())
				.adminBoardDescription(adminBoard.getAdminBoardDescription())
				.threshold(adminBoard.getAdminBoardThresholdValue())
				.members(adminBoard.getAdminBoardMembers().getAdminBoardMemberName())
				.build();

		final ElectoralBoardType electoralBoard = contest.getElectoralBoard();
		final ElectoralBoardSummary electoralBoardSummary = new ElectoralBoardSummary.Builder()
				.electoralBoardId(electoralBoard.getElectoralBoardIdentification())
				.electoralBoardName(electoralBoard.getElectoralBoardName())
				.electoralBoardDescription(electoralBoard.getElectoralBoardDescription())
				.members(electoralBoard.getElectoralBoardMembers().getElectoralBoardMemberName())
				.build();

		final AuthorizationsType authorizations = configuration.getAuthorizations();
		final List<ElectionGroupSummary> electionGroupList = contest.getElectionGroupBallot().stream()
				.map(electionGroupBallotType -> getElectionGroupSummary(electionGroupBallotType, authorizations.getAuthorization())).toList();

		final List<VoteSummary> voteList = contest.getVoteInformation().stream()
				.map(voteInformationType -> getVoteSummary(voteInformationType, authorizations.getAuthorization()))
				.toList();

		final List<AuthorizationSummary> authorizationsList = authorizations.getAuthorization().stream()
				.map(authorizationType -> getAuthorizationSummary(authorizationType, configuration.getRegister()))
				.toList();

		ContestSummary.Builder contestSummaryBuilder = new ContestSummary.Builder()
				.withContestId(contestIdentification)
				.withContestDescription(contestDescription)
				.withContestDate(contestDate.toGregorianCalendar().getTime())
				.withEvotingFromDate(evotingFromDate.toGregorianCalendar().getTime())
				.withEvotingToDate(evotingToDate.toGregorianCalendar().getTime())
				.withVoterTotal(voterTotal)
				.withExtendedAuthenticationType(extendedAuthenticationType)
				.withAdminBoard(adminBoardSummary)
				.withElectoralBoard(electoralBoardSummary)
				.withElectionGroups(electionGroupList)
				.withVotes(voteList)
				.withAuthorizations(authorizationsList);

		if (workflowService.isStepComplete(PRE_CONFIGURE)) {
			final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(
					electionEventService.findElectionEventId());
			final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
			final List<VerificationCardSetSummary> verificationCardSetSummaryList = electionEventContext.verificationCardSetContexts().stream().map(this::getVerificationCardSetSummary)
					.toList();

			final PreconfigureSummary preconfigureSummary = new PreconfigureSummary.Builder()
					.withEncryptionGroup(electionEventContextPayload.getEncryptionGroup())
					.withSeed(electionEventContextPayload.getSeed())
					.withMaximumNumberOfVotingOptions(electionEventContext.maximumNumberOfVotingOptions())
					.withMaximumNumberOfSelections(electionEventContext.maximumNumberOfSelections())
					.withMaximumNumberOfWriteInsPlusOne(electionEventContext.maximumNumberOfWriteInsPlusOne())
					.withVerificationCardSets(verificationCardSetSummaryList)
					.build();

			contestSummaryBuilder = contestSummaryBuilder.withPreconfigureSummary(preconfigureSummary);
		}

		return contestSummaryBuilder.build();
	}

	private AuthorizationSummary getAuthorizationSummary(final AuthorizationType authorizationType, final RegisterType registerType) {
		final List<AuthorizationObjectType> authorizationObjects = authorizationType.getAuthorizationObject();
		final List<AuthorizationObjectSummary> authorizationObjectList = authorizationObjects.stream()
				.map(authorizationObject -> new AuthorizationObjectSummary.Builder()
						.domainOfInfluenceId(authorizationObject.getDomainOfInfluence().getDomainOfInfluenceIdentification())
						.domainOfInfluenceType(authorizationObject.getDomainOfInfluence().getDomainOfInfluenceType())
						.domainOfInfluenceName(authorizationObject.getDomainOfInfluence().getDomainOfInfluenceName())
						.countingCircleId(authorizationObject.getCountingCircle().getCountingCircleIdentification())
						.countingCircleName(authorizationObject.getCountingCircle().getCountingCircleName())
						.build())
				.toList();

		final long voterCount = registerType.getVoter().stream()
				.filter(voterType -> voterType.getAuthorization().equals(authorizationType.getAuthorizationIdentification()))
				.count();

		return new AuthorizationSummary.Builder()
				.authorizationId(authorizationType.getAuthorizationIdentification())
				.authorization(authorizationType.getAuthorizationName())
				.authorizationAlias(authorizationType.getAuthorizationAlias())
				.isTest(authorizationType.isAuthorizationTest())
				.fromDate(authorizationType.getAuthorizationFromDate().toGregorianCalendar().getTime())
				.toDate(authorizationType.getAuthorizationToDate().toGregorianCalendar().getTime())
				.gracePeriod(authorizationType.getAuthorizationGracePeriod())
				.numberOfVoters(voterCount)
				.authorizationObjects(authorizationObjectList)
				.build();
	}

	private ElectionGroupSummary getElectionGroupSummary(final ElectionGroupBallotType electionGroupBallotType,
			final List<AuthorizationType> authorizations) {
		final String domainOfInfluence = electionGroupBallotType.getDomainOfInfluence();
		final List<String> countingCircles = authorizations.stream().flatMap(authorizationType -> authorizationType.getAuthorizationObject().stream())
				.filter(authorizationObjectType -> authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification()
						.equals(domainOfInfluence))
				.map(authorizationObjectType -> authorizationObjectType.getCountingCircle().getCountingCircleName()).toList();
		final List<Description> descriptionList = electionGroupBallotType.getElectionGroupDescription().getElectionGroupDescriptionInfo().stream()
				.map(electionGroupDescriptionInfo -> new Description(electionGroupDescriptionInfo.getLanguage().value(),
						electionGroupDescriptionInfo.getElectionGroupDescriptionShort(),
						electionGroupDescriptionInfo.getElectionGroupDescription()))
				.toList();
		return new ElectionGroupSummary(electionGroupBallotType.getElectionGroupIdentification(), descriptionList,
				electionGroupBallotType.getElectionGroupPosition(), electionGroupBallotType.getDomainOfInfluence(), countingCircles,
				electionGroupBallotType.getElectionInformation().stream().map(this::getElectionSummary).toList());
	}

	private ElectionSummary getElectionSummary(final ElectionInformationType electionInformationType) {
		final ElectionType election = electionInformationType.getElection();
		final List<CandidateSummary> candidateList = electionInformationType.getCandidate().stream()
				.map(candidateInformationType -> new CandidateSummary.Builder()
						.candidateId(candidateInformationType.getCandidateIdentification())
						.familyName(candidateInformationType.getFamilyName())
						.firstName(candidateInformationType.getFirstName())
						.callName(candidateInformationType.getCallName())
						.dateOfBirth(candidateInformationType.getDateOfBirth().toGregorianCalendar().getTime())
						.isIncumbent(candidateInformationType.getIncumbent().isIncumbent())
						.referenceOnPosition(candidateInformationType.getReferenceOnPosition())
						.eligibility(candidateInformationType.getEligibility().value())
						.build())
				.toList();
		final List<ListSummary> lists = electionInformationType.getList().stream()
				.map(listInformationType -> {
							final List<Description> descriptionList = listInformationType.getListDescription().getListDescriptionInfo().stream()
									.map(listDescriptionInfo -> new Description(listDescriptionInfo.getLanguage().value(),
											listDescriptionInfo.getListDescriptionShort(), listDescriptionInfo.getListDescription()))
									.toList();
							final List<String> candidateIdentifications = listInformationType.getCandidatePosition().stream()
									.map(CandidatePositionType::getCandidateIdentification)
									.toList();
							final List<CandidateSummary> listCandidates = candidateList.stream()
									.filter(candidate -> candidateIdentifications.contains(candidate.getCandidateId())).toList();

							return new ListSummary(listInformationType.getListIdentification(), listInformationType.getListIndentureNumber(), descriptionList,
									listInformationType.getListOrderOfPrecedence(), listInformationType.isListEmpty(), listCandidates);
						}
				)
				.toList();

		final List<Description> descriptionList = election.getElectionDescription().getElectionDescriptionInfo().stream()
				.map(electionDescriptionInfo -> new Description(electionDescriptionInfo.getLanguage().value(),
						electionDescriptionInfo.getElectionDescriptionShort(), electionDescriptionInfo.getElectionDescription()))
				.toList();

		return new ElectionSummary.Builder()
				.electionId(election.getElectionIdentification())
				.electionType(election.getTypeOfElection().intValueExact())
				.electionDescription(descriptionList)
				.numberOfMandates(election.getNumberOfMandates())
				.writeInsAllowed(election.isWriteInsAllowed())
				.candidateAccumulation(election.getCandidateAccumulation().intValueExact())
				.candidates(candidateList)
				.lists(lists)
				.build();

	}

	private VoteSummary getVoteSummary(final VoteInformationType voteInformationType, final List<AuthorizationType> authorizations) {
		final VoteType vote = voteInformationType.getVote();
		final Map<String, String> voteDescription = vote.getVoteDescription().getVoteDescriptionInfo().stream()
				.collect(Collectors.toMap(descriptionInfo -> descriptionInfo.getLanguage().value(),
						VoteDescriptionInformationType.VoteDescriptionInfo::getVoteDescription));

		final String domainOfInfluence = vote.getDomainOfInfluence();
		final List<String> countingCircles = authorizations.stream().flatMap(authorizationType -> authorizationType.getAuthorizationObject().stream())
				.filter(authorizationObjectType -> authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification()
						.equals(domainOfInfluence))
				.map(authorizationObjectType -> authorizationObjectType.getCountingCircle().getCountingCircleName()).toList();

		final List<BallotSummary> ballots = vote.getBallot().stream().map(this::getBallotSummary).toList();

		return new VoteSummary(vote.getVoteIdentification(), voteDescription, domainOfInfluence, countingCircles, ballots);
	}

	private BallotSummary getBallotSummary(final BallotType ballotType) {
		final String ballotIdentification = ballotType.getBallotIdentification();
		final int ballotPosition = ballotType.getBallotPosition();
		final List<Description> ballotDescription = ballotType.getBallotDescription().getBallotDescriptionInfo().stream()
				.map(ballotDescriptionInfo -> new Description(ballotDescriptionInfo.getLanguage().value(),
						ballotDescriptionInfo.getBallotDescriptionShort(), ballotDescriptionInfo.getBallotDescriptionLong()))
				.toList();

		final List<QuestionSummary> questions = new ArrayList<>();
		final StandardBallotType standardBallot = ballotType.getStandardBallot();
		if (standardBallot != null) {
			final List<Description> questionInfo = getQuestionInfo(standardBallot.getBallotQuestion());
			final List<AnswerSummary> answerList = getAnswerSummaries(standardBallot.getAnswer());

			questions.add(new QuestionSummary(standardBallot.getQuestionNumber(), questionInfo, answerList));
		}

		final VariantBallotType variantBallot = ballotType.getVariantBallot();
		if (variantBallot != null) {
			variantBallot.getStandardQuestion().forEach(standardQuestionType -> {
				final List<Description> questionInfo = getQuestionInfo(standardQuestionType.getBallotQuestion());
				final List<AnswerSummary> answerList = getAnswerSummaries(standardQuestionType.getAnswer());

				questions.add(new QuestionSummary(standardQuestionType.getQuestionNumber(), questionInfo, answerList));
			});
			variantBallot.getTieBreakQuestion().forEach(tieBreakQuestionType -> {
				final List<Description> questionInfo = getQuestionInfo(tieBreakQuestionType.getBallotQuestion());
				final List<AnswerSummary> answerList = tieBreakQuestionType.getAnswer().stream()
						.map(tiebreakAnswerType -> {
							final Map<String, String> answers = tiebreakAnswerType.getAnswerInfo().stream()
									.collect(Collectors.toMap(answerInfo -> answerInfo.getLanguage().value(), AnswerInformationType::getAnswer));
							return new AnswerSummary(tiebreakAnswerType.getAnswerPosition(), answers);

						})
						.toList();

				questions.add(new QuestionSummary(tieBreakQuestionType.getQuestionNumber(), questionInfo, answerList));
			});
		}

		return new BallotSummary(ballotIdentification, ballotPosition, ballotDescription, questions);
	}

	private List<Description> getQuestionInfo(final BallotQuestionType ballotQuestionType) {
		return ballotQuestionType.getBallotQuestionInfo().stream()
				.map(ballotQuestionInfo -> new Description(ballotQuestionInfo.getLanguage().value(), ballotQuestionInfo.getBallotQuestionTitle(),
						ballotQuestionInfo.getBallotQuestion()))
				.toList();
	}

	private List<AnswerSummary> getAnswerSummaries(final List<StandardAnswerType> standardAnswers) {
		return standardAnswers.stream()
				.map(standardAnswerType -> {
					final Map<String, String> answers = standardAnswerType.getAnswerInfo().stream()
							.collect(Collectors.toMap(answerInfo -> answerInfo.getLanguage().value(), AnswerInformationType::getAnswer));
					return new AnswerSummary(standardAnswerType.getAnswerPosition(), answers);
				})
				.toList();
	}

	private VerificationCardSetSummary getVerificationCardSetSummary(final VerificationCardSetContext verificationCardSetContext) {
		return new VerificationCardSetSummary.Builder()
				.setVerificationCardSetAlias(verificationCardSetContext.getVerificationCardSetAlias())
				.setTestBallotBox(verificationCardSetContext.isTestBallotBox())
				.setNumberOfVotingCards(verificationCardSetContext.getNumberOfVotingCards())
				.setNumberOfVotingOptions(verificationCardSetContext.getNumberOfVotingOptions())
				.setGracePeriod(verificationCardSetContext.getGracePeriod())
				.build();
	}
}
