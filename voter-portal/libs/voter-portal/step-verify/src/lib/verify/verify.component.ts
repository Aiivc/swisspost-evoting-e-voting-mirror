/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Component, inject, Signal } from '@angular/core';
import { Store } from '@ngrx/store';
import { ErrorStatus, FAQSection } from '@vp/util-types';
import {
	ElectionTexts,
	isElectionTexts,
	isVoteTexts,
	VoteTexts,
} from 'e-voting-libraries-ui-kit';
import {
	getElectionsTexts,
	getLoading,
	getSentButNotCast,
	getVotesTexts,
} from '@vp/ui-state';
import { FAQService } from '@vp/feature-faq';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ModalInvalidCodesComponent } from '@vp/ui-components';

@Component({
	selector: 'vp-verify',
	templateUrl: './verify.component.html',
	standalone: false,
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
		const modalRef = this.modalService.open(ModalInvalidCodesComponent, {
			size: 'lg',
		});
		Object.assign(modalRef.componentInstance, {
			text: 'verify.codesdonotmatch.docodesmatch',
			buttonLabel: 'verify.codesdonotmatch.help',
		});
	}

	showFAQ(section: FAQSection): void {
		this.faqService.showFAQ(section);
	}
}
