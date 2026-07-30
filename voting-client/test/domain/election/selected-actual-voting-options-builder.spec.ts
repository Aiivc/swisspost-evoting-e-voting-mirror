/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {
	getSelectedActualVotingOptions,
	sortSelectedActualVotingOptionsByPosition
} from "../../../src/domain/election/selected-actual-voting-options-builder";
import {Ballot, ElectionAnswers, ElectionTexts, StandardBallot, VoteAnswers, VoterAnswers, VoteTexts} from "e-voting-libraries-ui-kit";
import {PrimesMappingTable} from "../../../src/domain/election/primes-mapping-table";
import {parsePrimitivesParams} from "../../../src/domain/primitives-params-parser";
import {
	getBlankCorrectnessInformation
} from "../../../src/protocol/preliminaries/electoral-model/primes-mapping-table/get-blank-correctness-information.algorithm";
import {
	getCorrectnessInformation
} from "../../../src/protocol/preliminaries/electoral-model/primes-mapping-table/get-correctness-information.algorithm";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";

import authenticateVoterResponseJson from "../../tools/data/authenticate-voter-response.json";
import voterAnswersJson from "../../tools/data/voter-answers.json";

describe('Selected actual voting options builder', function (): void {
	const voterAnswers: VoterAnswers = {
		voteAnswers: createVoteAnswers(),
		electionAnswers: createElectionAnswers()
	};

	test('with valid voter answers file should not throw', function (): void {
		const primesMappingTable: PrimesMappingTable = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		).primesMappingTable;

		expect(() => getSelectedActualVotingOptions(voterAnswersJson, primesMappingTable)).not.toThrow();
	});

	test('with valid voter answers should build valid actual voting options', function (): void {
		const primesMappingTable: PrimesMappingTable = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		).primesMappingTable;

		expect(() => getSelectedActualVotingOptions(voterAnswers, primesMappingTable)).not.toThrow();
	});

	test('with wrong order voter answers should build sorted actual voting options', function (): void {
		const primesMappingTable: PrimesMappingTable = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		).primesMappingTable;

		const wrongOrderVoterAnswers: VoterAnswers = {
			voteAnswers: createVoteAnswers().reverse(),
			electionAnswers: createElectionAnswers().reverse()
		}

		const selectedActualVotingOptions: ImmutableArray<string> = getSelectedActualVotingOptions(wrongOrderVoterAnswers, primesMappingTable);
		expect(JSON.stringify(getCorrectnessInformation(primesMappingTable, selectedActualVotingOptions)))
			.toStrictEqual(JSON.stringify(getBlankCorrectnessInformation(primesMappingTable)))
	});

	describe('sorting by position', function (): void {
		test('with more than 10 votes and election groups should not do lexicographical sorting', function (): void {

				const selectedActualVotingOptionsCandidatesAndLists: Record<number, ImmutableArray<string>> = {};
				// Positions 1 and 2: 2 election groups with 1 election each (with lists, no write-ins, no accumulation and 2 number of mandates).
				for (let i = 1; i <= 2; i++) {
					selectedActualVotingOptionsCandidatesAndLists[i] = ImmutableArray.from([`election-group-${i}-E1|L1`, `election-group-${i}-E1|C1|0`, `election-group-${i}-E1|C2|0`]);
				}
				const selectedActualVotingOptionsAnswers: Record<number, ImmutableArray<string>> = {};
				// Positions 3 to 6: 3 votes with 1 question each.
				for (let i = 3; i <= 6; i++) {
					selectedActualVotingOptionsAnswers[i] = ImmutableArray.from([`vote-${i}-Q1|A1`]);
				}
				// Positions 7 and 8: 2 election groups with 2 election each (with write-ins, no lists, no accumulation and 1 number of mandates).
				for (let i = 7; i <= 8; i++) {
					selectedActualVotingOptionsCandidatesAndLists[i] = ImmutableArray.from([`election-group-${i}-E1|WI1`, `election-group-${i}-E2|C1|0`]);
				}
				// Positions 9 to 15: 12 votes with 2 questions each.
				for (let i = 9; i <= 15; i++) {
					selectedActualVotingOptionsAnswers[i] = ImmutableArray.from([`vote-${i}-Q1|A1`, `vote-${i}-Q2|A2`]);
				}

				const selectedActualVotingOptions: Record<number, ImmutableArray<string>> = {
					...selectedActualVotingOptionsAnswers,
					...selectedActualVotingOptionsCandidatesAndLists
				};


				expect(JSON.stringify(sortSelectedActualVotingOptionsByPosition(selectedActualVotingOptions)))
					.toStrictEqual(JSON.stringify(ImmutableArray.of(
						'election-group-1-E1|L1', 'election-group-1-E1|C1|0', 'election-group-1-E1|C2|0',
						'election-group-2-E1|L1', 'election-group-2-E1|C1|0', 'election-group-2-E1|C2|0',
						'vote-3-Q1|A1',
						'vote-4-Q1|A1',
						'vote-5-Q1|A1',
						'vote-6-Q1|A1',
						'election-group-7-E1|WI1', 'election-group-7-E2|C1|0',
						'election-group-8-E1|WI1', 'election-group-8-E2|C1|0',
						'vote-9-Q1|A1', 'vote-9-Q2|A2',
						'vote-10-Q1|A1', 'vote-10-Q2|A2',
						'vote-11-Q1|A1', 'vote-11-Q2|A2',
						'vote-12-Q1|A1', 'vote-12-Q2|A2',
						'vote-13-Q1|A1', 'vote-13-Q2|A2',
						'vote-14-Q1|A1', 'vote-14-Q2|A2',
						'vote-15-Q1|A1', 'vote-15-Q2|A2'
					)));
			}
		);
	});

	function createVoteAnswers(): VoteAnswers[] {
		return (authenticateVoterResponseJson.voterMaterial.votesTexts as VoteTexts[]).map(voteText => ({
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
			})
		}));
	}

	function createElectionAnswers(): ElectionAnswers[] {
		return (authenticateVoterResponseJson.voterMaterial.electionsTexts as ElectionTexts[]).map(electionText => ({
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
					) : undefined
			}))
		}));
	}
})
;

function isStandardBallot(ballot: Ballot): ballot is StandardBallot {
	return !!(ballot as StandardBallot).questionIdentification;
}
