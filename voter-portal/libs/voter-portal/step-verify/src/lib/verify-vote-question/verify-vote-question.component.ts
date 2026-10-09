/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, Component, inject, input, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { getChosenAnswer, getVoteShortChoiceReturnCode } from '@vp/voter-portal-ui-state';
import { isEmptyAnswer } from '@vp/voter-portal-util-helpers';
import {
    AnswerBase,
    RichTextPipe,
    QuestionBase,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-verify-vote-question',
    templateUrl: './verify-vote-question.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [AnswerComponent, IconComponent, TranslatePipe, TranslateTextPipe, RichTextPipe],
})
export class VerifyVoteQuestionComponent<
    TQuestion extends QuestionBase<TAnswer>,
    TAnswer extends AnswerBase,
> implements AfterContentInit {
    readonly voteIdentification = input.required<string>();
    readonly ballotIdentification = input.required<string>();
    readonly question = input.required<TQuestion>();

    chosenAnswer?: TAnswer;
    isEmptyAnswer?: boolean;

    shortChoiceReturnCode?: string;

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

        this.shortChoiceReturnCode = this.store.selectSignal(
            getVoteShortChoiceReturnCode(this.question().questionIdentification),
        )()?.shortChoiceReturnCode;
    }
}
