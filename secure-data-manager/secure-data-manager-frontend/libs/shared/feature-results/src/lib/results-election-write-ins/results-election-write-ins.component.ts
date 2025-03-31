/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {ElectionInformation} from "@sdm/shared-util-types";
import {getWriteInPositionText, getWriteInPositionValues} from "../results-helpers";

@Component({
	selector: 'sdm-results-election-write-ins',
	templateUrl: './results-election-write-ins.component.html',
	standalone: false
})
export class ResultsElectionWriteInsComponent {
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) writeInPositionIdentification!: string;
	@Input({required: false}) writeInResults: Record<string, string[]> | undefined;

	protected readonly getWriteInText = getWriteInPositionText;
	protected readonly getWriteInPositionValues = getWriteInPositionValues;
}
