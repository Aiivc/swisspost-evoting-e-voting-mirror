/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AfterViewInit, Component, computed, inject, Signal,} from '@angular/core';
import {Store} from '@ngrx/store';
import {FormGroupFrom} from '@vp/util-types';
import {ChooseActions, getAnswers, getElectionsTexts, getVotesTexts,} from '@vp/ui-state';
import {ProcessCancellationService} from '@vp/ui-services';
import {isElectionTexts, isVoteTexts} from '@vp/util-helpers';
import {take} from 'rxjs/operators';
import {ChooseFormService} from '../choose-form.service';
import {ElectionTexts, VoterAnswers, VoteTexts} from 'electoral-model';

@Component({
	selector: 'vp-choose',
	templateUrl: './choose.component.html',
	providers: [ChooseFormService],
	standalone: false
})
export class ChooseComponent implements AfterViewInit {
	private readonly store = inject(Store);
	private readonly chooseFormService = inject(ChooseFormService);
	private readonly cancelProcessService = inject(ProcessCancellationService);

	protected readonly isVoteTexts = isVoteTexts;
	protected readonly isElectionTexts = isElectionTexts;

	votesTexts: Signal<VoteTexts[]> = this.store.selectSignal(getVotesTexts);
	electionsTexts: Signal<ElectionTexts[]> =
		this.store.selectSignal(getElectionsTexts);
	voterAnswersFormGroup: Signal<FormGroupFrom<VoterAnswers>> = computed(() => {
		return this.chooseFormService.createVoterAnswersFormGroup(
			this.votesTexts(),
			this.electionsTexts(),
		);
	});

	ngAfterViewInit(): void {
		this.store
			.select(getAnswers)
			.pipe(take(1))
			.subscribe((voterAnswers) => {
				if (voterAnswers) this.voterAnswersFormGroup().patchValue(voterAnswers);
			});
	}

	review(): void {
		if (this.voterAnswersFormGroup().invalid) {
			const firstInvalid =
				document.querySelector<HTMLInputElement>('input.ng-invalid');
			if (firstInvalid) firstInvalid.focus();
			return;
		}

		this.store.dispatch(
			ChooseActions.reviewClicked({
				voterAnswers: this.voterAnswersFormGroup().value as VoterAnswers,
			}),
		);
	}

	confirmCancel(): void {
		this.cancelProcessService.cancelVote();
	}
}
