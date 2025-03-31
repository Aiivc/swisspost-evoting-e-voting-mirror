/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';

@Component({
	selector: 'sdm-results-number',
	templateUrl: './results-number.component.html',
	standalone: false
})
export class ResultsNumberComponent {
	@Input({required: true}) resultNumber!: number;
	@Input({required: true}) resultInformation!: string;
}
