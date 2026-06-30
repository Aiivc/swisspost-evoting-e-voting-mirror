/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	getSelectedActualVotingOptions,
	sortSelectedActualVotingOptionsByPosition
} from "../../../src/domain/election/selected-actual-voting-options-builder";
import {PresentationGroupAnswers} from "e-voting-libraries-ui-kit";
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
import presentationGroupAnswersJson from "../../tools/data/presentation-group-answers.json";
import {createPresentationGroupAnswers} from "../mocks/mock-voter-answers";

describe('Selected actual voting options builder', function (): void {
	const presentationGroupAnswers: PresentationGroupAnswers[] = createPresentationGroupAnswers();

	test('with valid voter answers file should not throw', function (): void {
		const primesMappingTable: PrimesMappingTable = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		).primesMappingTable;

		expect(() => getSelectedActualVotingOptions(presentationGroupAnswersJson, primesMappingTable)).not.toThrow();
	});

	test('with valid voter answers should build valid actual voting options', function (): void {
		const primesMappingTable: PrimesMappingTable = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		).primesMappingTable;

		expect(() => getSelectedActualVotingOptions(presentationGroupAnswers, primesMappingTable)).not.toThrow();
	});

	test('with wrong order voter answers should build sorted actual voting options', function (): void {
		const primesMappingTable: PrimesMappingTable = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		).primesMappingTable;

		const wrongOrderPresentationGroupAnswers: PresentationGroupAnswers[] = presentationGroupAnswers.map((presentationGroupAnswers: PresentationGroupAnswers) => ({
			presentationGroupIdentification: presentationGroupAnswers.presentationGroupIdentification,
			position: presentationGroupAnswers.position,
			abstention: presentationGroupAnswers.abstention,
			voteAnswers: [...presentationGroupAnswers.voteAnswers].reverse(),
			electionAnswers: [...presentationGroupAnswers.electionAnswers].reverse()
		}));

		const selectedActualVotingOptions: ImmutableArray<string> = getSelectedActualVotingOptions(wrongOrderPresentationGroupAnswers, primesMappingTable);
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
});
