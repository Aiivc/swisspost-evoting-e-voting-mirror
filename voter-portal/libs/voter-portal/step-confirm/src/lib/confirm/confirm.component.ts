/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
	FinalizationCodeComponent,
	FooterComponentComponent,
	ModalInvalidCodesComponent,
} from '@vp/voter-portal-ui-components';
import { ConfirmActions } from '@vp/voter-portal-ui-state';
import { CancelMode, FAQSection } from '@vp/voter-portal-util-types';

@Component({
	selector: 'vp-confirm',
	templateUrl: './confirm.component.html',
	imports: [
		FinalizationCodeComponent,
		FooterComponentComponent,
		IconComponent,
		TranslatePipe,
	],
})
export class ConfirmComponent {
	private readonly store = inject(Store);
	private readonly modalService = inject(NgbModal);

	readonly FAQSection = FAQSection;

	openInvalidCodesModal() {
		const modalRef = this.modalService.open(ModalInvalidCodesComponent, {
			size: 'lg',
			backdrop: 'static',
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
