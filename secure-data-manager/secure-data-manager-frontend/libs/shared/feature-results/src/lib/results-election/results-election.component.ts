/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {ElectionInformation} from "@sdm/shared-util-types";
import {getCandidateResult, getCandidateText, getWriteInPositionResult, getWriteInPositionText} from "../results-helpers";

@Component({
	selector: 'sdm-results-election',
	templateUrl: './results-election.component.html',
	standalone: false
})
export class ResultsElectionComponent {
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionsResults!: Record<string, number>;
	@Input({required: false}) writeInResults: Record<string, string[]> | undefined;

	protected readonly getCandidateName = getCandidateText;
	protected readonly getCandidateResult = getCandidateResult;
	protected readonly getWriteInText = getWriteInPositionText;
	protected readonly getWriteInPositionResult = getWriteInPositionResult;

	selectedWriteInPositionIdentification: string = '';

	toggleWriteInsValues(writeInPositionIdentification: string) {
		if (this.selectedWriteInPositionIdentification === writeInPositionIdentification) {
			this.selectedWriteInPositionIdentification = '';
			return;
		}
		this.selectedWriteInPositionIdentification = writeInPositionIdentification;
	}

	isSelectedWriteInValues(writeInPositionIdentification: string) {
		return this.selectedWriteInPositionIdentification === writeInPositionIdentification;
	}

	isShownWriteInValues() {
		return this.selectedWriteInPositionIdentification.length > 0;
	}
}
