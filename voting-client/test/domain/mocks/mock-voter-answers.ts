/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	Ballot,
	ElectionAnswers,
	ElectionTexts,
	PresentationGroup,
	PresentationGroupAnswers,
	StandardBallot,
	VoteAnswers,
	VoteTexts
} from "e-voting-libraries-ui-kit";

import authenticateVoterResponseJson from "../../tools/data/authenticate-voter-response.json";

export function createPresentationGroupAnswers(): PresentationGroupAnswers[] {
	const presentationGroups: PresentationGroup[] = authenticateVoterResponseJson.voterMaterial.presentationGroups as PresentationGroup[];
	return presentationGroups.map(presentationGroup => ({
		presentationGroupIdentification: presentationGroup.presentationGroupIdentification,
		position: presentationGroup.position,
		abstention: presentationGroup.position % 2 == 0,
		voteAnswers: createVoteAnswers(presentationGroup.votesTexts),
		electionAnswers: createElectionAnswers(presentationGroup.electionsTexts),
	})) as PresentationGroupAnswers[];
}

function createVoteAnswers(votesTexts: VoteTexts[]): VoteAnswers[] {
	return votesTexts.map(voteText => ({
		voteIdentification: voteText.voteIdentification,
		votePosition: voteText.votePosition,
		chosenAnswers: voteText.ballots.flatMap(ballot => {
			if (isStandardBallot(ballot)) {
				// First answer chosen for all standard ballots
				return [{
					ballotIdentification: ballot.ballotIdentification,
					questionIdentification: ballot.questionIdentification,
					answerIdentification: ballot.answers[0].answerIdentification
				}];
			} else {
				// Second answer chosen for all standard questions of the variant ballots
				const standardQuestionsChosenAnswers = ballot.standardQuestions.flatMap(question => ({
					ballotIdentification: ballot.ballotIdentification,
					questionIdentification: question.questionIdentification,
					answerIdentification: question.answers[1].answerIdentification
				}));
				// First answer chosen for all tie-break questions of the variant ballots
				const tieBreakQuestionsChosenAnswers = ballot.tieBreakQuestions?.flatMap(question => ({
					ballotIdentification: ballot.ballotIdentification,
					questionIdentification: question.questionIdentification,
					answerIdentification: question.answers[0].answerIdentification
				}));
				return [...standardQuestionsChosenAnswers, ...tieBreakQuestionsChosenAnswers];
			}
		}),
		abstentionPositions: voteText.abstentionPositions
	}));
}

function createElectionAnswers(electionsTexts: ElectionTexts[]): ElectionAnswers[] {
	return electionsTexts.map(electionText => ({
		electionGroupIdentification: electionText.electionGroupIdentification,
		electionGroupPosition: electionText.electionGroupPosition,
		electionsInformation: electionText.electionsInformation.map((electionInformation, electionIndex) => ({
			electionIdentification: electionInformation.election.electionIdentification,
			// First candidate chosen for the second position of all elections
			chosenCandidates: electionInformation.emptyList.emptyPositions.map((_, candidateIndex) => ({
				candidateIdentification: candidateIndex === 1 ? electionInformation.candidates[candidateIndex].candidateIdentification : null,
			})),
			// First list chosen for the first election, empty list chosen for the rest
			chosenList: electionInformation.lists.length > 0 ? {
				listIdentification: electionIndex === 0 ? electionInformation.lists[0].listIdentification : electionInformation.emptyList.listIdentification
			} : undefined,
			emptyListIds: {
				listIdentification: electionInformation.emptyList.listIdentification,
				// Empty position chosen for the third and following positions of all elections
				emptyPositionIds: electionInformation.emptyList.emptyPositions.map(emptyPosition => ({
					emptyPositionIdentification: emptyPosition.emptyPositionIdentification
				}))
			},
			chosenWriteIns: electionInformation.election.writeInsAllowed ?
				// Write-in chosen for the first position of all elections that allow write-ins
				electionInformation.writeInPositions.map((writeInPosition, writeInIndex) => ({
						writeInPositionIdentification: writeInPosition.writeInPositionIdentification,
						writeIn: writeInIndex === 0 ? 'WriteIn' : null
					})
				) : undefined,
			abstentionPositions: electionInformation.abstentionPositions
		}))
	}));
}

function isStandardBallot(ballot: Ballot): ballot is StandardBallot {
	return !!(ballot as StandardBallot).questionIdentification;
}