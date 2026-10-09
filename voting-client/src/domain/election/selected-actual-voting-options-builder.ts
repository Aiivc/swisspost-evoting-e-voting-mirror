/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AbstentionPosition,
	ChosenAnswer,
	ChosenCandidate,
	ElectionAnswers,
	ElectionInformationAnswers,
	PresentationGroupAnswers,
	VoteAnswers
} from "e-voting-libraries-ui-kit";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {ACTUAL_VOTING_OPTION_DELIMITER} from "../constants";
import {PrimesMappingTable} from "./primes-mapping-table";
import {checkArgument} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {
	getBlankCorrectnessInformation
} from "../../protocol/preliminaries/electoral-model/primes-mapping-table/get-blank-correctness-information.algorithm";
import {getCorrectnessInformation} from "../../protocol/preliminaries/electoral-model/primes-mapping-table/get-correctness-information.algorithm";

/**
 * Gets and validates the selected actual voting options from the voter's answers.
 *
 * @param {PresentationGroupAnswers[]} presentationGroupsAnswers - the voter's answers by presentation groups.
 * @param {PrimesMappingTable} primesMappingTable - the primes mapping table.
 *
 * @returns {ImmutableArray<string>} - the list of selected actual voting options.
 */
export function getSelectedActualVotingOptions(presentationGroupsAnswers: PresentationGroupAnswers[], primesMappingTable: PrimesMappingTable): ImmutableArray<string> {

	const selectedActualVotingOptions: Record<number, ImmutableArray<string>> = presentationGroupsAnswers
		.reduce((acc: Record<number, ImmutableArray<string>>, presentationGroupAnswers: PresentationGroupAnswers) => {
			const selectedActualVotingOptionsByPresentationGroupAnswers: Record<number, ImmutableArray<string>> = {
				...getSelectedActualVotingOptionsAnswers(presentationGroupAnswers),
				...getSelectedActualVotingOptionsCandidatesAndLists(presentationGroupAnswers)
			};
			return {...acc, ...selectedActualVotingOptionsByPresentationGroupAnswers};
		}, {});

	const sortedSelectedActualVotingOptions: ImmutableArray<string> = sortSelectedActualVotingOptionsByPosition(selectedActualVotingOptions);

	checkArgument(JSON.stringify(getBlankCorrectnessInformation(primesMappingTable)) ===
		JSON.stringify(getCorrectnessInformation(primesMappingTable, sortedSelectedActualVotingOptions)),
		"The sorted selected actual voting options contain an invalid combination of actual voting options.");

	return sortedSelectedActualVotingOptions;
}

/**
 * Sorts the selected actual voting options by vote and election group position.
 *
 * @param {Record<number, ImmutableArray<string>>} selectedActualVotingOptions - the selected actual voting options by vote and election group position.
 *
 * @returns {ImmutableArray<string>} - the sorted selected actual voting options.
 */
export function sortSelectedActualVotingOptionsByPosition(selectedActualVotingOptions: Record<number, ImmutableArray<string>>): ImmutableArray<string> {
	return ImmutableArray.from(
		[...Object.keys(selectedActualVotingOptions)]
			.sort((a, b) => Number(a) - Number(b))
			.flatMap(position => selectedActualVotingOptions[position].elements())
	);
}

/**
 * Gets the actual voting options of the chosen question's answers from the voter's answers.
 *
 * The actual voting option of an answer is represented as 'question identification | answer identification'.
 *
 * @param {PresentationGroupAnswers} presentationGroupAnswers - the voter's answers by presentation group.
 *
 * @returns {Record<number, ImmutableArray<string>>} - the list of actual voting options of the chosen question's answers by vote position.
 */

function getSelectedActualVotingOptionsAnswers(presentationGroupAnswers: PresentationGroupAnswers): Record<number, ImmutableArray<string>> {
	const selectedActualVotingOptions: Record<number, ImmutableArray<string>> = {};

	presentationGroupAnswers.voteAnswers?.forEach((voteAnswer: VoteAnswers) => {
		if (presentationGroupAnswers.abstention) {
			selectedActualVotingOptions[voteAnswer.votePosition] = ImmutableArray.from(
				getSelectedActualVotingOptionAbstentions(
					presentationGroupAnswers.presentationGroupIdentification,
					sortAbstentionPositionIdsByPosition(voteAnswer.abstentionPositions)
				)
			);
		} else {
			selectedActualVotingOptions[voteAnswer.votePosition] = ImmutableArray.from(voteAnswer.chosenAnswers
				.map((chosenAnswer: ChosenAnswer) => chosenAnswer.questionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ chosenAnswer.answerIdentification))
		}
	});

	return selectedActualVotingOptions;
}

/**
 * Gets the actual voting options of the chosen candidates and lists from the voter's answers by presentation group.
 *
 * @param {PresentationGroupAnswers} presentationGroupsAnswers - the voter's answers by presentation group.
 *
 * @returns {Record<number, ImmutableArray<string>>} - the list of actual voting options of the chosen election's candidates and lists by election group position.
 */

function getSelectedActualVotingOptionsCandidatesAndLists(presentationGroupsAnswers: PresentationGroupAnswers): Record<number, ImmutableArray<string>> {
	const selectedActualVotingOptions: Record<number, ImmutableArray<string>> = {};

	presentationGroupsAnswers.electionAnswers?.forEach((electionAnswer: ElectionAnswers) =>
		selectedActualVotingOptions[electionAnswer.electionGroupPosition] = ImmutableArray.from(electionAnswer.electionsInformation
			.flatMap((electionInformationAnswer: ElectionInformationAnswers) => {
				if (presentationGroupsAnswers.abstention) {
					return getSelectedActualVotingOptionAbstentions(
						presentationGroupsAnswers.presentationGroupIdentification,
						sortAbstentionPositionIdsByPosition(electionInformationAnswer.abstentionPositions)
					);
				} else {
					return electionInformationAnswer.chosenList
						? [
							getSelectedActualVotingOptionList(electionInformationAnswer),
							...getSelectedActualVotingOptionsCandidates(electionInformationAnswer)
						]
						: getSelectedActualVotingOptionsCandidates(electionInformationAnswer).elements();
				}
			})));

	return selectedActualVotingOptions;
}

/**
 * Gets the actual voting options of the chosen candidates from the voter's answers.
 *
 * <ul>
 *     <li>The actual voting option of a write-in is represented as 'election identification | write-in candidate identification'.</li>
 *     <li>The actual voting options of a blank candidate is represented as 'election identification | blank candidate identification'.</li>
 *     <li>The actual voting option of a candidate is represented as 'election identification | candidate identification | candidate accumulation'.</li>
 * </ul>
 *
 * @param {ElectionInformationAnswers} electionInformationAnswer - the election information answer.
 *
 * @returns {string} - the actual voting options of the chosen candidates.
 */
function getSelectedActualVotingOptionsCandidates(electionInformationAnswer: ElectionInformationAnswers): ImmutableArray<string> {
	const candidateAccumulations: {} = {};

	return ImmutableArray.from(
		electionInformationAnswer.chosenCandidates.map((chosenCandidate: ChosenCandidate, index: number) => {
			const candidateChosen: boolean = chosenCandidate.candidateIdentification !== null;
			const writeInsAllowed: boolean = electionInformationAnswer.chosenWriteIns !== undefined;
			const writeInChosen: boolean = writeInsAllowed && electionInformationAnswer.chosenWriteIns[index].writeIn !== null;

			if (candidateChosen) {
				const candidateAccumulation: number = candidateAccumulations[chosenCandidate.candidateIdentification] ?? 0;
				const actualVotingOptionCandidate: string = electionInformationAnswer.electionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ chosenCandidate.candidateIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ candidateAccumulation;
				candidateAccumulations[chosenCandidate.candidateIdentification] = candidateAccumulation + 1;
				return actualVotingOptionCandidate;
			} else if (writeInChosen) {
				return electionInformationAnswer.electionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ electionInformationAnswer.chosenWriteIns[index].writeInPositionIdentification;
			} else {
				return electionInformationAnswer.electionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ electionInformationAnswer.emptyListIds.emptyPositionIds[index].emptyPositionIdentification;
			}
		})
	);
}

/**
 * Gets the actual voting option of the chosen list from the voter's answers.
 *
 * The actual voting option of a list is represented as 'election identification | list identification'.
 *
 * @param {ElectionInformationAnswers} electionInformationAnswer - the election information answer.
 *
 * @returns {string} - the actual voting option of the chosen list.
 */
function getSelectedActualVotingOptionList(electionInformationAnswer: ElectionInformationAnswers): string {
	if (electionInformationAnswer.chosenList) {
		return electionInformationAnswer.electionIdentification
			+ ACTUAL_VOTING_OPTION_DELIMITER
			+ (electionInformationAnswer.chosenList.listIdentification ?? electionInformationAnswer.emptyListIds.listIdentification);
	}
	return '';
}

/**
 * Gets the actual voting options corresponding to abstention positions.
 *
 * The actual voting option of an abstention is represented as 'presentation group identification | abstention position identification'.
 *
 * @param {string} presentationGroupIdentification - the presentation group identification.
 * @param {string[]} abstentionPositionIdentifications - the abstention position identifications.
 *
 * @returns {string[]} - the list of actual voting options for abstentions.
 */
function getSelectedActualVotingOptionAbstentions(presentationGroupIdentification: string, abstentionPositionIdentifications: string[]): string[] {
	return abstentionPositionIdentifications
		.map(abstentionPositionIdentification => presentationGroupIdentification
			+ ACTUAL_VOTING_OPTION_DELIMITER
			+ abstentionPositionIdentification);
}

/**
 * Sorts the abstention position identifications by their position.
 *
 * @param {AbstentionPosition[]} abstentionPositions
 *
 * @returns {string[]} - the sorted list of abstention position identifications.
 */
function sortAbstentionPositionIdsByPosition(abstentionPositions: AbstentionPosition[]): string[] {
	return abstentionPositions
		.sort((a, b) => a.position - b.position)
		.map(p => p.abstentionPositionIdentification);
}
