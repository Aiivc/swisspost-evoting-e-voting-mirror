/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {AnswerBase, QuestionBase} from 'electoral-model';

@Component({
	selector: 'vp-question-title',
	templateUrl: './question-title.component.html',
	standalone: false
})
export class QuestionTitleComponent<TQuestion extends QuestionBase<TAnswer>, TAnswer extends AnswerBase> {
	@Input({required: true}) headingLevel!: number;
	@Input({required: true}) question!: TQuestion;
}
