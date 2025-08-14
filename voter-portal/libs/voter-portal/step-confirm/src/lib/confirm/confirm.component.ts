/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Component, inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { FAQService } from '@vp/voter-portal-feature-faq';
import {
	ConfirmActions,
	getDefinedVoteCastReturnCode,
	getVoteCastedInPreviousSession,
} from '@vp/voter-portal-ui-state';
import { CancelMode, FAQSection } from '@vp/voter-portal-util-types';
import { map } from 'rxjs/operators';
import { ModalInvalidCodesComponent } from '@vp/voter-portal-ui-components';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
	selector: 'vp-confirm',
	templateUrl: './confirm.component.html',
	standalone: false,
})
export class ConfirmComponent {
	private readonly store = inject(Store);
	private readonly faqService = inject(FAQService);
	private readonly modalService = inject(NgbModal);

	readonly FAQSection = FAQSection;

	voteCastReturnCode$ = this.store.pipe(
		getDefinedVoteCastReturnCode,
		map((voteCastReturnCode) => this.formatVoteCastCode(voteCastReturnCode)),
	);

	voteCastedInPreviousSession$ = this.store.select(
		getVoteCastedInPreviousSession,
	);

	showFAQ(section: FAQSection): void {
		this.faqService.showFAQ(section);
	}

	formatVoteCastCode(voteCastReturnCode: string): string | null {
		return new RegExp(/^\d{8}$/).test(voteCastReturnCode)
			? `${voteCastReturnCode.slice(0, 4)} ${voteCastReturnCode.slice(4)}`
			: null;
	}

	openInvalidCodesModal() {
		const modalRef = this.modalService.open(ModalInvalidCodesComponent, {
			size: 'lg',
			backdrop: "static",
			keyboard: false,
		});
		Object.assign(modalRef.componentInstance, {
			title: 'confirm.codesdonotmatch.title',
			message: 'confirm.codesdonotmatch.message',
			cancelMode: CancelMode.QuitProcess,
		});
	}

	quit() {
		this.store.dispatch(ConfirmActions.endClicked());
	}
}
