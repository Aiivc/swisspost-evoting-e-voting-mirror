/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {ElectionInformation} from "@sdm/shared-util-types";
import {getCandidateResult, getCandidateText, getListCandidatesResult, getListSupplementaryResult, getListTotalResult} from "../results-helpers";

@Component({
	selector: 'sdm-results-election-list',
	templateUrl: './results-election-lists.component.html',
	standalone: false
})
export class ResultsElectionListsComponent {
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionsResults!: Record<string, number>;

	collapsedStates: boolean[] = [];

	protected readonly getCandidateName = getCandidateText;
	protected readonly getCandidateResult = getCandidateResult;
	protected readonly getListTotalResult = getListTotalResult;
	protected readonly getListCandidatesResult = getListCandidatesResult;
	protected readonly getListSupplementaryResult = getListSupplementaryResult;

	toggleCollapse(index: number) {
		this.collapsedStates[index] = !this.collapsedStates[index];
	}
}
