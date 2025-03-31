/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {ElectionInformation, TranslatableText} from "@sdm/shared-util-types";

export function getCandidateText(electionInformation: ElectionInformation, candidateIdentification: string): TranslatableText {
	const candidate = electionInformation.candidates.find((candidate) => candidate.candidateIdentification === candidateIdentification);
	if (candidate) {
		return candidate.displayCandidateLine1;
	}
	throw new Error("Candidate not found");
}

export function getWriteInPositionText(electionInformation: ElectionInformation, writeInPositionIdentification: string): TranslatableText {
	const writeInPosition = electionInformation.writeInPositions.find((writeInPosition) => writeInPosition.writeInPositionIdentification === writeInPositionIdentification);
	if (writeInPosition) {
		return writeInPosition.returnCodeWriteInDescription;
	}
	throw new Error("Write-in position not found");
}

export function getWriteInPositionResult(electionInformation: ElectionInformation, writeInPositionIdentification: string, writeInResults: Record<string, string[]> | undefined): number {
	if (writeInResults) {
		const resultIdentification = electionInformation.election.electionIdentification + '|' + writeInPositionIdentification;
		return writeInResults[resultIdentification].length;
	}
	throw new Error("Write-in results not found");
}

export function getWriteInPositionValues(electionInformation: ElectionInformation, writeInPositionIdentification: string, writeInResults: Record<string, string[]> | undefined): string[] {
	if (writeInResults) {
		const resultIdentification = electionInformation.election.electionIdentification + '|' + writeInPositionIdentification;
		return writeInResults[resultIdentification];
	}
	throw new Error("Write-in values not found");
}

export function getCandidateResult(electionInformation: ElectionInformation, candidateIdentification: string, electionsResults: Record<string, number>): number {
	const resultIdentification = electionInformation.election.electionIdentification + '|' + candidateIdentification;
	return electionsResults[resultIdentification];
}

export function getListSupplementaryResult(electionInformation: ElectionInformation, listIdentification: string, electionsResults: Record<string, number>): number {
	const resultIdentification = electionInformation.election.electionIdentification + '|' + listIdentification;
	return electionsResults[resultIdentification];
}

export function getListCandidatesResult(electionInformation: ElectionInformation, listIdentification: string, electionsResults: Record<string, number>): number {
	return electionInformation.lists
		.filter(list => list.listIdentification === listIdentification)
		.flatMap(list => list.candidatePositions)
		.reduce((total, candidatePosition) =>
			total + getCandidateResult(electionInformation, candidatePosition.candidateIdentification, electionsResults), 0
		);
}

export function getListTotalResult(electionInformation: ElectionInformation, listIdentification: string, electionsResults: Record<string, number>): number {
	return getListSupplementaryResult(electionInformation, listIdentification, electionsResults)
		+ getListCandidatesResult(electionInformation, listIdentification, electionsResults);
}