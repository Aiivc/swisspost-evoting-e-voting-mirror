/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, Component, inject, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { isEmptyAnswer } from '@vp/voter-portal-util-helpers';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
	AnswerBase,
	Ballot,
	ChosenAnswer,
	RichTextPipe,
	QuestionBase,
	SortByPipe,
	TranslateTextPipe,
	VoteTexts,
} from 'e-voting-libraries-ui-kit';
import { ChooseFormService } from '../choose-form.service';

@Component({
	selector: 'vp-choose-vote-question',
	templateUrl: './choose-vote-question.component.html',
	providers: [ChooseFormService],
	imports: [
		ReactiveFormsModule,
		AnswerComponent,
		IconComponent,
		TranslatePipe,
		TranslateTextPipe,
		SortByPipe,
		RichTextPipe,
	],
})
export class ChooseVoteQuestionComponent<
	TQuestion extends QuestionBase<TAnswer>,
	TAnswer extends AnswerBase,
> implements AfterContentInit {
	readonly voteIdentification =
		input.required<VoteTexts['voteIdentification']>();
	readonly ballotIdentification =
		input.required<Ballot['ballotIdentification']>();
	readonly question = input.required<TQuestion>();

	chosenAnswerFormGroup!: FormGroupFrom<ChosenAnswer>;
	nonEmptyAnswers!: TAnswer[];
	emptyAnswer?: TAnswer;

	private readonly chooseFormService = inject(ChooseFormService);

	get chosenAnswerIdentification(): string | undefined {
		return this.chosenAnswerFormGroup?.controls.answerIdentification.value;
	}

	ngAfterContentInit(): void {
		this.emptyAnswer = this.question().answers.find((answer) =>
			isEmptyAnswer(answer),
		);
		this.nonEmptyAnswers = this.question().answers.filter(
			(answer) => !isEmptyAnswer(answer),
		);

		this.chosenAnswerFormGroup =
			this.chooseFormService.createChosenAnswerFormGroup(
				this.ballotIdentification(),
				this.question(),
				this.emptyAnswer,
			);
	}

	resetRadioButtons(): void {
		this.chosenAnswerFormGroup?.reset();

		const question = document.querySelector<HTMLInputElement>(
			`#answer-${this.chosenAnswerIdentification}`,
		);
		if (question) question.focus();
	}
}
