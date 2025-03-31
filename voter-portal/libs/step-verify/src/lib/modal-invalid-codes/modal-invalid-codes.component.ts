/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject} from '@angular/core';
import {FAQService} from "@vp/feature-faq";
import {FAQSection} from "@vp/util-types";
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";

@Component({
	selector: 'vp-modal-invalid-codes',
	standalone: false,
	templateUrl: './modal-invalid-codes.component.html',
})
export class ModalInvalidCodesComponent {
	protected readonly activeModal = inject(NgbActiveModal);
	private readonly faqService = inject(FAQService);

	showFAQ() {
		this.faqService.showFAQ(FAQSection.WhatIfCodesDoNotMatch);
	}
}
