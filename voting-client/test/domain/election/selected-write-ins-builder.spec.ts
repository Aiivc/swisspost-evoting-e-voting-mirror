/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {ElectionAnswers, ElectionTexts, PresentationGroupAnswers} from "e-voting-libraries-ui-kit";
import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import {LATIN_ALPHABET} from "../../../src/domain/latin-alphabet";
import {getSelectedWriteIns} from "../../../src/domain/election/selected-write-ins-builder";

import authenticateVoterResponseJson from "../../tools/data/authenticate-voter-response.json";
import presentationGroupAnswersJson from "../../tools/data/presentation-group-answers.json";

describe('Selected write-ins builder', function (): void {

	test('with valid voter answers file should not throw', function (): void {
		expect(() => getSelectedWriteIns(presentationGroupAnswersJson)).not.toThrow();
	});

	test('with valid voter answers should build the correct list of write-ins', function (): void {
		const electionsTexts: ElectionTexts[] = authenticateVoterResponseJson.voterMaterial.presentationGroups.flatMap(presentationGroup => presentationGroup.electionsTexts) as ElectionTexts[];
		const electionAnswers: ElectionAnswers[] = electionsTexts.map(electionText => ({
			electionGroupIdentification: electionText.electionGroupIdentification,
			electionGroupPosition: electionText.electionGroupPosition,
			electionsInformation: electionText.electionsInformation.map((electionInformation, electionIndex) => ({
				electionIdentification: electionInformation.election.electionIdentification,
				chosenCandidates: [],
				emptyListIds: {
					listIdentification: electionInformation.emptyList.listIdentification,
					emptyPositionIds: []
				},
				chosenWriteIns: electionInformation.election.writeInsAllowed ?
					// Write-in chosen for the first position of all elections that allow write-ins
					electionInformation.writeInPositions.map((writeInPosition, writeInIndex) => ({
							writeInPositionIdentification: writeInPosition.writeInPositionIdentification,
							writeIn: writeInIndex === 0 ? `WriteIn ${electionIndex}` : null
						})
					) : undefined
			}))
		}));

		const presentationGroupAnswers: PresentationGroupAnswers[] = [{
			presentationGroupIdentification: "presentationGroupIdentification",
			position: 1,
			abstention: false,
			voteAnswers: [],
			electionAnswers: electionAnswers
		}];

		const expectedWriteIns: string[] = electionsTexts.flatMap(electionsTexts => electionsTexts.electionsInformation)
			.filter(electionInformation => electionInformation.election.writeInsAllowed)
			.map((_, electionIndex) => `WriteIn ${electionIndex}`);

		expect(getSelectedWriteIns(presentationGroupAnswers).elements()).toStrictEqual(expectedWriteIns);
	});

	test('with no selected write-ins returns an empty list', function (): void {
		const electionsTexts: ElectionTexts[] = authenticateVoterResponseJson.voterMaterial.presentationGroups.flatMap(presentationGroup => presentationGroup.electionsTexts) as ElectionTexts[];
		const electionAnswers: ElectionAnswers[] = electionsTexts.map(electionText => ({
			electionGroupIdentification: electionText.electionGroupIdentification,
			electionGroupPosition: electionText.electionGroupPosition,
			electionsInformation: electionText.electionsInformation.map((electionInformation, electionIndex) => ({
				electionIdentification: electionInformation.election.electionIdentification,
				chosenCandidates: [],
				emptyListIds: {
					listIdentification: electionInformation.emptyList.listIdentification,
					emptyPositionIds: []
				},
				chosenWriteIns: electionInformation.election.writeInsAllowed ?
					// Write-in chosen for the first position of all elections that allow write-ins
					electionInformation.writeInPositions.map(writeInPosition => ({
							writeInPositionIdentification: writeInPosition.writeInPositionIdentification,
							writeIn: null
						})
					) : undefined
			}))
		}));

		const presentationGroupAnswers: PresentationGroupAnswers[] = [{
			presentationGroupIdentification: "presentationGroupIdentification",
			position: 1,
			abstention: false,
			voteAnswers: [],
			electionAnswers: electionAnswers
		}];

		expect(getSelectedWriteIns(presentationGroupAnswers).length).toBe(0);
	});

	test('with a selected write-in containing the rank 0 character should throw', function (): void {
		const presentationGroupAnswers: PresentationGroupAnswers[] = [{
			presentationGroupIdentification: "presentationGroupIdentification",
			position: 1,
			abstention: false,
			voteAnswers: [],
			electionAnswers: [{
				electionGroupIdentification: "electionGroupIdentification",
				electionGroupPosition: 1,
				electionsInformation: [{
					electionIdentification: "electionIdentification",
					chosenCandidates: [],
					emptyListIds: {listIdentification: "listIdentification", emptyPositionIds: []},
					chosenWriteIns: [{
						writeInPositionIdentification: "writeInPositionIdentification",
						writeIn: `${LATIN_ALPHABET.get(0)}InvalidWriteIn`
					}]
				}]
			}]
		}];

		expect(() => getSelectedWriteIns(presentationGroupAnswers)).toThrow(IllegalArgumentError);
	});

	test('with a selected write-in containing a character outside the latin alphabet should throw', function (): void {
		const presentationGroupAnswers: PresentationGroupAnswers[] = [{
			presentationGroupIdentification: "presentationGroupIdentification",
			position: 1,
			abstention: false,
			voteAnswers: [],
			electionAnswers: [{
				electionGroupIdentification: "electionGroupIdentification",
				electionGroupPosition: 1,
				electionsInformation: [{
					electionIdentification: "electionIdentification",
					chosenCandidates: [],
					emptyListIds: {listIdentification: "listIdentification", emptyPositionIds: []},
					chosenWriteIns: [{
						writeInPositionIdentification: "writeInPositionIdentification",
						writeIn: "WriteIn\u00F7" // U+00F7 (division sign) is not part of LATIN_ALPHABET
					}]
				}]
			}]
		}];

		expect(() => getSelectedWriteIns(presentationGroupAnswers)).toThrow(IllegalArgumentError);
	});
});
