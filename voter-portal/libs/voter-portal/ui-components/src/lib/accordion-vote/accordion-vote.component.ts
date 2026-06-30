/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, contentChild, input, TemplateRef } from '@angular/core';
import { AccordionComponent } from '@vp/shared-ui-components';
import {
	ConcatPipe,
	isVariantBallot,
	SortByPipe,
	TranslateTextPipe,
	VoteTexts,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-accordion-vote',
	templateUrl: './accordion-vote.component.html',
	imports: [
		AccordionComponent,
		NgTemplateOutlet,
		TranslateTextPipe,
		SortByPipe,
		ConcatPipe,
	],
})
export class AccordionVoteComponent {
	readonly voteTexts = input.required<VoteTexts>();
	readonly headingLevel = input(3);
	readonly questionTemplate = contentChild(TemplateRef);

	protected readonly isVariantBallot = isVariantBallot;
}
