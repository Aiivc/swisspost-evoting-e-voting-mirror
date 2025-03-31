/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject, Signal} from '@angular/core';
import {Store} from '@ngrx/store';
import {ErrorStatus, FAQSection} from '@vp/util-types';
import {ElectionTexts, VoteTexts} from 'electoral-model';
import {getElectionsTexts, getLoading, getSentButNotCast, getVotesTexts} from '@vp/ui-state';
import {isElectionTexts, isVoteTexts} from '@vp/util-helpers';
import {FAQService} from '@vp/feature-faq';
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {ModalInvalidCodesComponent} from "../modal-invalid-codes/modal-invalid-codes.component";

@Component({
	selector: 'vp-verify',
	templateUrl: './verify.component.html',
	standalone: false
})
export class VerifyComponent {
	private readonly store = inject(Store);
	private readonly faqService = inject(FAQService);

	protected readonly FAQSection = FAQSection;
	protected readonly ErrorMessage = ErrorStatus;
	protected readonly isVoteTexts = isVoteTexts;
	protected readonly isElectionTexts = isElectionTexts;

	private readonly modalService = inject(NgbModal);

	votesTexts: Signal<VoteTexts[]> = this.store.selectSignal(getVotesTexts);
	electionsTexts: Signal<ElectionTexts[]> =
		this.store.selectSignal(getElectionsTexts);
	isLoading: Signal<boolean> = this.store.selectSignal(getLoading);
	sentButNotCast: Signal<boolean> = this.store.selectSignal(getSentButNotCast);

	openInvalidCodesModal() {
		this.modalService.open(ModalInvalidCodesComponent, {size: 'lg'});
	}

	showFAQ(section: FAQSection): void {
		this.faqService.showFAQ(section);
	}
}
