/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {ContestAndContestUserData, TemplateType} from '@vp/util-types';

@Component({
	selector: 'vp-review-contest-container',
	templateUrl: './review-contest-container.component.html',
	styleUrls: ['./review-contest-container.component.scss'],
})
export class ReviewContestContainerComponent {
	@Input() contestAndValues: ContestAndContestUserData | undefined;
	readonly TemplateType = TemplateType;
}
