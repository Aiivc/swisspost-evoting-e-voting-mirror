/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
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
import { ABSTENTION_CONTROL } from '../abstention-control.token';
import { AbstentionSwitchComponent } from '../abstention-switch/abstention-switch.component';

@Component({
	selector: 'vp-accordion-vote',
	templateUrl: './accordion-vote.component.html',
	imports: [
		AccordionComponent,
		AbstentionSwitchComponent,
		NgTemplateOutlet,
		ReactiveFormsModule,
		TranslateTextPipe,
		SortByPipe,
		ConcatPipe,
	],
})
export class AccordionVoteComponent {
	protected readonly abstentionControl = inject(ABSTENTION_CONTROL, {
		optional: true,
	});

	readonly voteTexts = input.required<VoteTexts>();
	readonly questionTemplate = contentChild(TemplateRef);

	protected readonly isVariantBallot = isVariantBallot;
}
