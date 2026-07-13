/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, Signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent, provideHeadingLevel } from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import {
	AccordionVoteComponent,
	FooterComponentComponent,
	ModalInvalidCodesComponent,
	PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import {
	getLoading,
	getPresentationGroups,
	getVoteSentButNotCastInPreviousSession,
} from '@vp/voter-portal-ui-state';
import { CancelMode, FAQSection } from '@vp/voter-portal-util-types';
import {
	ConcatPipe,
	isElectionTexts,
	isVoteTexts,
	PresentationGroup,
	SortByPipe,
} from 'e-voting-libraries-ui-kit';
import { VerifyElectionGroupComponent } from '../verify-election-group/verify-election-group.component';
import { VerifyVoteQuestionComponent } from '../verify-vote-question/verify-vote-question.component';

@Component({
	selector: 'vp-verify',
	templateUrl: './verify.component.html',
	providers: [provideHeadingLevel(4)],
	imports: [
		IconComponent,
		AccordionVoteComponent,
		VerifyVoteQuestionComponent,
		VerifyElectionGroupComponent,
		FooterComponentComponent,
		PresentationGroupComponent,
		RouterLink,
		TranslatePipe,
		ConcatPipe,
		SortByPipe,
	],
})
export class VerifyComponent {
	private readonly store = inject(Store);
	private readonly faqService = inject(FAQService);

	protected readonly CancelMode = CancelMode;
	protected readonly FAQSection = FAQSection;
	protected readonly isVoteTexts = isVoteTexts;
	protected readonly isElectionTexts = isElectionTexts;

	private readonly modalService = inject(NgbModal);

	presentationGroups: Signal<PresentationGroup[]> = this.store.selectSignal(
		getPresentationGroups,
	);
	isLoading: Signal<boolean> = this.store.selectSignal(getLoading);
	voteSentButNotCastInPreviousSession: Signal<boolean> =
		this.store.selectSignal(getVoteSentButNotCastInPreviousSession);

	openInvalidCodesModal() {
		const modalRef = this.modalService.open(ModalInvalidCodesComponent, {
			size: 'lg',
			backdrop: 'static',
			keyboard: false,
		});
		Object.assign(modalRef.componentInstance, {
			title: 'verify.codesdonotmatch.title',
			message: 'verify.codesdonotmatch.message',
			cancelMode: CancelMode.LeaveProcess,
		});
	}

	showFAQ(section: FAQSection): void {
		this.faqService.showFAQ(section);
	}
}
