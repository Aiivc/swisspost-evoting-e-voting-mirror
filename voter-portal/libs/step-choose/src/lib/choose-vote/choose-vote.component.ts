/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AfterContentInit, Component, inject, Input} from '@angular/core';
import {FormGroupFrom} from '@vp/util-types';
import {VoteAnswers, VoteTexts} from 'electoral-model';
import {isVariantBallot} from '@vp/util-helpers';
import {ChooseFormService} from '../choose-form.service';

@Component({
	selector: 'vp-choose-vote',
	templateUrl: './choose-vote.component.html',
	providers: [ChooseFormService],
	standalone: false
})
export class ChooseVoteComponent implements AfterContentInit {
	@Input({required: true}) voteTexts!: VoteTexts;
	@Input({required: true}) formSubmitted!: boolean;

	voteAnswer!: FormGroupFrom<VoteAnswers>;

	protected readonly isVariantBallot = isVariantBallot;
	private readonly chooseFormService = inject(ChooseFormService);

	ngAfterContentInit() {
		this.voteAnswer = this.chooseFormService.createVoteAnswersFormGroup(
			this.voteTexts,
		);
	}
}
