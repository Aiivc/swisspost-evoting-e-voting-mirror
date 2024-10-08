/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';

@Component({
	selector: 'vp-candidate-title',
	templateUrl: './candidate-title.component.html',
})
export class CandidateTitleComponent {
	@Input({required: true}) headingLevel!: number;
	@Input({required: true}) position!: number;
	@Input({required: true}) numberOfMandates!: number;
}
