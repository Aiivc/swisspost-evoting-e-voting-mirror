/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AfterContentInit,
    ChangeDetectionStrategy,
    Component,
    inject,
    input,
    signal,
} from '@angular/core';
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
    QuestionBase,
    RichTextPipe,
    SortByPipe,
    TranslateTextPipe,
    VoteTexts,
} from 'e-voting-libraries-ui-kit';
import { ChooseFormService } from '../choose-form.service';

@Component({
    selector: 'vp-choose-vote-question',
    templateUrl: './choose-vote-question.component.html',
    providers: [ChooseFormService],
    changeDetection: ChangeDetectionStrategy.Eager,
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
    readonly voteIdentification = input.required<VoteTexts['voteIdentification']>();
    readonly ballotIdentification = input.required<Ballot['ballotIdentification']>();
    readonly question = input.required<TQuestion>();

    chosenAnswerFormGroup!: FormGroupFrom<ChosenAnswer>;
    nonEmptyAnswers!: TAnswer[];
    emptyAnswer?: TAnswer;

    readonly showFeedback = signal<boolean>(false);

    private readonly chooseFormService = inject(ChooseFormService);

    get chosenAnswerIdentification(): string | undefined {
        return this.chosenAnswerFormGroup?.controls.answerIdentification.value;
    }

    ngAfterContentInit(): void {
        this.emptyAnswer = this.question().answers.find(answer => isEmptyAnswer(answer));
        this.nonEmptyAnswers = this.question().answers.filter(answer => !isEmptyAnswer(answer));

        this.chosenAnswerFormGroup = this.chooseFormService.buildChosenAnswer(
            this.ballotIdentification(),
            this.question(),
            this.emptyAnswer,
        );
    }

    resetRadioButtons(inputId: string): void {
        this.showFeedback.set(false);
        this.chosenAnswerFormGroup?.reset();

        setTimeout(() => {
            this.showFeedback.set(true);

            const question = document.querySelector<HTMLInputElement>(`#${inputId}`);
            question?.focus();
        });
    }
}
