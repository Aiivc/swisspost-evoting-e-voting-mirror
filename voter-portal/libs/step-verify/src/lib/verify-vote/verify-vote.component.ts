/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {VoteTexts} from 'electoral-model';
import {isVariantBallot} from '@vp/util-helpers';

@Component({
	selector: 'vp-verify-vote',
	templateUrl: './verify-vote.component.html',
	standalone: false
})
export class VerifyVoteComponent {
	@Input({required: true}) voteTexts!: VoteTexts;

	protected readonly isVariantBallot = isVariantBallot;
}
