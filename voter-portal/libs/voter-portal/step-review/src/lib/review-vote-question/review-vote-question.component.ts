/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { getChosenAnswer } from '@vp/voter-portal-ui-state';
import { isEmptyAnswer } from '@vp/voter-portal-util-helpers';
import {
    AnswerBase,
    QuestionBase,
    RichTextPipe,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-review-vote-question',
    templateUrl: './review-vote-question.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [AnswerComponent, TranslatePipe, TranslateTextPipe, RichTextPipe],
})
export class ReviewVoteQuestionComponent<
    TQuestion extends QuestionBase<TAnswer>,
    TAnswer extends AnswerBase,
> implements AfterContentInit {
    readonly voteIdentification = input.required<string>();
    readonly ballotIdentification = input.required<string>();
    readonly question = input.required<TQuestion>();
    readonly hideAnswer = input(false);

    chosenAnswer?: TAnswer;

    isEmptyAnswer?: boolean;

    private readonly store = inject(Store);

    ngAfterContentInit(): void {
        const chosenAnswerIdentification: string =
            this.store.selectSignal(
                getChosenAnswer({
                    voteIdentification: this.voteIdentification(),
                    ballotIdentification: this.ballotIdentification(),
                    questionIdentification: this.question().questionIdentification,
                }),
            )()?.answerIdentification ?? '';

        this.chosenAnswer = this.question().answers.find(
            answer => answer.answerIdentification === chosenAnswerIdentification,
        );

        if (this.chosenAnswer) this.isEmptyAnswer = isEmptyAnswer(this.chosenAnswer);
    }
}
