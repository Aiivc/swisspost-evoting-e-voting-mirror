/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, inject, Signal} from '@angular/core';
import {getElectionsTexts, getLoading, getVotesTexts, ReviewActions,} from '@vp/ui-state';
import {Store} from '@ngrx/store';
import {ProcessCancellationService} from '@vp/ui-services';
import {ConfirmationModalConfig} from '@vp/util-types';
import {ElectionTexts, VoteTexts} from 'electoral-model';
import {partition} from 'rxjs';
import {ConfirmationService} from '@vp/ui-confirmation';
import {NgbModal} from '@ng-bootstrap/ng-bootstrap';
import {SendVoteModalComponent} from '../send-vote-modal/send-vote-modal.component';
import {isElectionTexts, isVoteTexts} from '@vp/util-helpers';

@Component({
	selector: 'vp-review',
	templateUrl: './review.component.html',
	standalone: false
})
export class ReviewComponent {
	private readonly store = inject(Store);
	private readonly modalService = inject(NgbModal);
	private readonly confirmationService = inject(ConfirmationService);
	private readonly cancelProcessService = inject(ProcessCancellationService);

	protected readonly isVoteTexts = isVoteTexts;
	protected readonly isElectionTexts = isElectionTexts;

	votesTexts: Signal<VoteTexts[]> = this.store.selectSignal(getVotesTexts);
	electionsTexts: Signal<ElectionTexts[]> =
		this.store.selectSignal(getElectionsTexts);
	isLoading: Signal<boolean> = this.store.selectSignal(getLoading);

	confirmCancel(): void {
		this.cancelProcessService.cancelVote();
	}

	confirmSeal(): void {
		const sealingModalConfig: ConfirmationModalConfig = {
			title: 'review.confirm.title',
			content: [
				'review.confirm.questionsealvote',
				'review.confirm.hintconfirm',
			],
			confirmLabel: 'review.confirm.yes',
			cancelLabel: 'review.confirm.no',
			modalOptions: {size: 'lg'},
		};

		const [sealingConfirmed$, sealingRejected$] = partition(
			this.confirmationService.confirm(sealingModalConfig),
			(wasSealingConfirmed) => wasSealingConfirmed,
		);

		sealingConfirmed$.subscribe(() => this.seal());
		sealingRejected$.subscribe(() =>
			this.store.dispatch(ReviewActions.sealVoteCanceled()),
		);
	}

	private seal(): void {
		this.store.dispatch(ReviewActions.sealVoteClicked());

		this.modalService.open(SendVoteModalComponent, {
			size: 'lg',
			backdrop: 'static',
			keyboard: false,
		});
	}
}
