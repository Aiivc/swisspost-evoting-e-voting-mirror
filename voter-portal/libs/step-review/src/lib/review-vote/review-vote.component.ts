/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {VoteTexts} from 'electoral-model';
import {isVariantBallot} from '@vp/util-helpers';

@Component({
	selector: 'vp-review-vote',
	templateUrl: './review-vote.component.html',
	standalone: false
})
export class ReviewVoteComponent {
	@Input({required: true}) voteTexts!: VoteTexts;

	protected readonly isVariantBallot = isVariantBallot;
}
