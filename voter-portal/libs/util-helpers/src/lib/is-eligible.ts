/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Candidate, ChosenCandidate, Eligibility} from 'electoral-model';

export function isEligible(candidate: Candidate, candidatesChosenInPrimaryElection: Array<ChosenCandidate> | undefined) {
	if (!candidatesChosenInPrimaryElection || candidate.eligibility !== Eligibility.EXPLICIT) {
		return true;
	}

	return candidatesChosenInPrimaryElection.some(chosenCandidate => {
		return chosenCandidate.candidateIdentification === candidate.candidateIdentification;
	});
}
