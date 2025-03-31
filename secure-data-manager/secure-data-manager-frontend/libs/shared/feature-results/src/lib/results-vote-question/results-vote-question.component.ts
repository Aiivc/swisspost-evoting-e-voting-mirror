/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {TranslatableText} from "@sdm/shared-util-types";

@Component({
	selector: 'sdm-results-vote-question',
	templateUrl: './results-vote-question.component.html',
	standalone: false
})
export class ResultsVoteQuestionComponent {
	@Input({required: true}) questionNumber!: string;
	@Input({required: true}) question!: TranslatableText;
}
