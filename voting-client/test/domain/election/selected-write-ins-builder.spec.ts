/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import authenticateVoterResponseJson from "../../tools/data/authenticate-voter-response.json";
import {ElectionAnswers, VoterAnswers} from "../../../src/domain/electoral-model/voter-answers.types";
import {ElectionTexts} from "../../../src/domain/electoral-model/texts.types";
import {getSelectedWriteIns} from "../../../src/domain/election/selected-write-ins-builder";

describe('Selected write-ins builder', function (): void {

	test('with valid voter answers should build the correct list of write-ins', function (): void {
		const electionsTexts: ElectionTexts[] = authenticateVoterResponseJson.voterMaterial.electionsTexts as ElectionTexts[];
		const electionAnswers: ElectionAnswers[] = electionsTexts.map(electionText => ({
			electionGroupIdentification: electionText.electionGroupIdentification,
			electionsInformation: electionText.electionsInformation.map((electionInformation, electionIndex) => ({
				electionIdentification: electionInformation.election.electionIdentification,
				chosenCandidates: [],
				emptyListIds: {
					listIdentification: electionInformation.emptyList.listIdentification,
					emptyPositionIds: []
				},
				chosenWriteInCandidates: electionInformation.election.writeInsAllowed ?
					// Write-in candidate chosen for the first position of all elections that allow write-ins
					electionInformation.writeInCandidates.map((writeInCandidate, writeInIndex) => ({
							writeInCandidateIdentification: writeInCandidate.writeInCandidateIdentification,
							writeIn: writeInIndex === 0 ? `WriteIn ${electionIndex}` : null
						})
					) : undefined
			}))
		}));

		const voterAnswers: VoterAnswers = {
			voteAnswers: [],
			electionAnswers
		};

		const expectedWriteIns: string[] = electionsTexts.flatMap(electionsTexts => electionsTexts.electionsInformation)
			.filter(electionInformation => electionInformation.election.writeInsAllowed)
			.map((_, electionIndex) => `WriteIn ${electionIndex}`);

		expect(getSelectedWriteIns(voterAnswers).elements()).toStrictEqual(expectedWriteIns);
	});

	test('with no selected write-ins returns an empty list', function (): void {
		const electionsTexts: ElectionTexts[] = authenticateVoterResponseJson.voterMaterial.electionsTexts as ElectionTexts[];
		const electionAnswers: ElectionAnswers[] = electionsTexts.map(electionText => ({
			electionGroupIdentification: electionText.electionGroupIdentification,
			electionsInformation: electionText.electionsInformation.map((electionInformation, electionIndex) => ({
				electionIdentification: electionInformation.election.electionIdentification,
				chosenCandidates: [],
				emptyListIds: {
					listIdentification: electionInformation.emptyList.listIdentification,
					emptyPositionIds: []
				},
				chosenWriteInCandidates: electionInformation.election.writeInsAllowed ?
					// Write-in candidate chosen for the first position of all elections that allow write-ins
					electionInformation.writeInCandidates.map(writeInCandidate => ({
							writeInCandidateIdentification: writeInCandidate.writeInCandidateIdentification,
							writeIn: null
						})
					) : undefined
			}))
		}));

		const voterAnswers: VoterAnswers = {
			voteAnswers: [],
			electionAnswers
		};

		expect(getSelectedWriteIns(voterAnswers).length).toBe(0);
	});
});
