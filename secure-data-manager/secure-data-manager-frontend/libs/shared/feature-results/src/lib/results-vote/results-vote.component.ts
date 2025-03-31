/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {VoteTexts} from "@sdm/shared-util-types";
import {isStandardBallot, isVariantBallot} from "@sdm/shared-util-helpers";

@Component({
	selector: 'sdm-results-vote',
	templateUrl: './results-vote.component.html',
	standalone: false
})
export class ResultsVoteComponent {
	@Input({required: true}) voteTexts!: VoteTexts;
	@Input({required: true}) votesResults!: Record<string, number>;

	protected readonly isStandardBallot = isStandardBallot;
	protected readonly isVariantBallot = isVariantBallot;

	getVoteResult(questionIdentification: string, answerIdentification: string): number{
		const identification = questionIdentification + '|' + answerIdentification;
		return this.votesResults[identification];
	}
}
