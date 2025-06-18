/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Component, inject, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { FAQService } from '@vp/feature-faq';
import { FAQSection } from '@vp/util-types';

@Component({
	selector: 'vp-modal-invalid-codes',
	standalone: false,
	templateUrl: './modal-invalid-codes.component.html',
})
export class ModalInvalidCodesComponent {
	@Input({ required: true }) text!: string;
	@Input({ required: true }) buttonLabel!: string;

	protected readonly activeModal = inject(NgbActiveModal);
	private readonly faqService = inject(FAQService);

	showFAQ() {
		this.faqService.showFAQ(FAQSection.WhatIfCodesDoNotMatch);
	}
}
