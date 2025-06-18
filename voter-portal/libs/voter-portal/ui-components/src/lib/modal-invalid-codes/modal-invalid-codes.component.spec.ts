/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ModalInvalidCodesComponent } from './modal-invalid-codes.component';
import { FAQService } from '@vp/feature-faq';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { By } from '@angular/platform-browser';
import { FAQSection } from '@vp/util-types';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/ui-components';

describe('ModalInvalidCodesComponent', () => {
	let component: ModalInvalidCodesComponent;
	let fixture: ComponentFixture<ModalInvalidCodesComponent>;
	let ngbActiveModal: NgbActiveModal;
	let faqService: FAQService;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ModalInvalidCodesComponent,
				MockComponent(IconComponent),
				MockPipe(TranslatePipe),
			],
			providers: [
				MockProvider(NgbActiveModal, { dismiss: jest.fn() }),
				MockProvider(FAQService, { showFAQ: jest.fn() }),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(ModalInvalidCodesComponent);
		component = fixture.componentInstance;

		ngbActiveModal = TestBed.inject(NgbActiveModal);
		faqService = TestBed.inject(FAQService);

		fixture.detectChanges();
	});

	it('should create the component', () => {
		expect(component).toBeTruthy();
	});

	it('should call modal.dismiss() when close button is clicked', () => {
		const closeButton = fixture.debugElement.query(By.css('.btn-close'));
		closeButton.nativeElement.click();

		expect(ngbActiveModal.dismiss).toHaveBeenCalled();
	});

	it('should call faqService.showFAQ() when FAQ button is clicked', () => {
		const faqButton = fixture.debugElement.query(
			By.css('#show-faq-codes-do-not-match-link'),
		);
		faqButton.nativeElement.click();

		expect(faqService.showFAQ).toHaveBeenCalledWith(
			FAQSection.WhatIfCodesDoNotMatch,
		);
	});
});
