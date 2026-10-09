/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, Component, inject, input, ChangeDetectionStrategy } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { AccordionVoteComponent } from '@vp/voter-portal-ui-components';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import { VoteAnswers, VoteTexts } from 'e-voting-libraries-ui-kit';
import { ChooseFormService } from '../choose-form.service';
import { ChooseVoteQuestionComponent } from '../choose-vote-question/choose-vote-question.component';

@Component({
    selector: 'vp-choose-vote',
    templateUrl: './choose-vote.component.html',
    providers: [ChooseFormService],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [AccordionVoteComponent, ReactiveFormsModule, ChooseVoteQuestionComponent],
})
export class ChooseVoteComponent implements AfterContentInit {
    private readonly chooseFormService = inject(ChooseFormService);

    readonly voteTexts = input.required<VoteTexts>();
    voteAnswer!: FormGroupFrom<VoteAnswers>;

    ngAfterContentInit() {
        this.voteAnswer = this.chooseFormService.buildVoteAnswers(this.voteTexts());
    }
}
