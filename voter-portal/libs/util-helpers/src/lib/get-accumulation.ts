/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Candidate, ChosenCandidate} from 'electoral-model';

export function getAccumulation(candidate: Candidate, chosenCandidates: ChosenCandidate[]) {
	return chosenCandidates.reduce((currentCandidateAccumulation, chosenCandidate) => {
		if (chosenCandidate.candidateIdentification === candidate.candidateIdentification) currentCandidateAccumulation++;
		return currentCandidateAccumulation;
	}, 0);
}
