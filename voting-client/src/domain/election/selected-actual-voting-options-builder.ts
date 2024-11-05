/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ElectionInformationAnswers, VoterAnswers} from "../electoral-model/voter-answers.types";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {ACTUAL_VOTING_OPTION_DELIMITER} from "../voting-options-constants";
import {PrimesMappingTable} from "./primes-mapping-table";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {checkArgument} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {getActualVotingOptions} from "../../protocol/preliminaries/voting-options/encoding/get-actual-voting-options.algorithm";

/**
 * Gets and validates the selected actual voting options from the voter's answers.
 *
 * @param {VoterAnswers} voterAnswers - the voter's answers.
 * @param {PrimesMappingTable} primesMappingTable - the primes mapping table.
 *
 * @returns {ImmutableArray<string>} - the list of selected actual voting options.
 */
export function getSelectedActualVotingOptions(voterAnswers: VoterAnswers, primesMappingTable: PrimesMappingTable): ImmutableArray<string> {
	const selectedActualVotingOptions: ImmutableArray<string> = ImmutableArray.from([
		...getSelectedActualVotingOptionsAnswers(voterAnswers),
		...getSelectedActualVotingOptionsCandidatesAndLists(voterAnswers)
	]);

	const sortedActualVotingOptions: ImmutableArray<string> = getActualVotingOptions(primesMappingTable, GroupVector.of())
		.filter(actualVotingOption => selectedActualVotingOptions.includes(actualVotingOption));

	checkArgument(sortedActualVotingOptions.length === selectedActualVotingOptions.length,
		"The primes mapping table's actual voting options must contain all the selected actual voting options.");

	return sortedActualVotingOptions;
}

/**
 * Gets the actual voting options of the chosen question's answers from the voter's answers.
 *
 * The actual voting option of an answer is represented as 'question identification | answer identification'.
 *
 * @param {VoterAnswers} voterAnswers - the voter's answers.
 *
 * @returns {ImmutableArray<string>} - the list of actual voting options of the chosen question's answers.
 */
function getSelectedActualVotingOptionsAnswers(voterAnswers: VoterAnswers): ImmutableArray<string> {
	return ImmutableArray.from(
		voterAnswers.voteAnswers.flatMap(voteAnswer => {
			return voteAnswer.chosenAnswers.map(chosenAnswer => {
				return chosenAnswer.questionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ chosenAnswer.answerIdentification;
			});
		})
	);
}

/**
 * Gets the actual voting options of the chosen candidates and lists from the voter's answers.
 *
 * @param {VoterAnswers} voterAnswers - the voter's answers.
 *
 * @returns {ImmutableArray<string>} - the list of actual voting options of the chosen election's candidates and lists.
 */
function getSelectedActualVotingOptionsCandidatesAndLists(voterAnswers: VoterAnswers): ImmutableArray<string> {
	return ImmutableArray.from(
		voterAnswers.electionAnswers.flatMap(electionAnswer => {
			return electionAnswer.electionsInformation.flatMap(electionInformationAnswer => {
				return electionInformationAnswer.chosenList ?
					[
						getSelectedActualVotingOptionList(electionInformationAnswer),
						...getSelectedActualVotingOptionsCandidates(electionInformationAnswer)
					]
					: getSelectedActualVotingOptionsCandidates(electionInformationAnswer).elements();
			});
		})
	);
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
		electionInformationAnswer.chosenCandidates.map((chosenCandidate, index) => {
			const candidateChosen: boolean = chosenCandidate.candidateIdentification !== null;
			const writeInsAllowed: boolean = electionInformationAnswer.chosenWriteInCandidates !== undefined;
			const writeInCandidateChosen: boolean = writeInsAllowed && electionInformationAnswer.chosenWriteInCandidates[index].writeIn !== null;

			if (candidateChosen) {
				const candidateAccumulation: number = candidateAccumulations[chosenCandidate.candidateIdentification] ?? 0;
				const actualVotingOptionCandidate: string = electionInformationAnswer.electionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ chosenCandidate.candidateIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ candidateAccumulation;
				candidateAccumulations[chosenCandidate.candidateIdentification] = candidateAccumulation + 1;
				return actualVotingOptionCandidate;
			} else if (writeInCandidateChosen) {
				return electionInformationAnswer.electionIdentification
					+ ACTUAL_VOTING_OPTION_DELIMITER
					+ electionInformationAnswer.chosenWriteInCandidates[index].writeInCandidateIdentification;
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