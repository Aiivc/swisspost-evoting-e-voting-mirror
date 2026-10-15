/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    contentChild,
    inject,
    input,
    TemplateRef,
} from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { AccordionComponent } from '@vp/shared-ui-components';
import {
    ConcatPipe,
    isVariantBallot,
    SortByPipe,
    TranslateTextPipe,
    VoteTexts,
} from 'e-voting-libraries-ui-kit';
import { ABSTENTION_INFO } from '../presentation-group/abstention-info.token';

@Component({
    selector: 'vp-accordion-vote',
    templateUrl: './accordion-vote.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        AccordionComponent,
        NgTemplateOutlet,
        ReactiveFormsModule,
        TranslateTextPipe,
        SortByPipe,
        ConcatPipe,
    ],
})
export class AccordionVoteComponent {
    protected readonly abstentionInfo = inject(ABSTENTION_INFO, {
        optional: true,
    });

    readonly voteTexts = input.required<VoteTexts>();
    readonly questionTemplate = contentChild(TemplateRef);

    protected readonly isVariantBallot = isVariantBallot;
}
