/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { RouterTestingModule } from '@angular/router/testing';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { MockStore } from '@ngrx/store/testing';
import { TranslateModule, TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    mockConcat,
    mockSortBy,
    MockStoreProvider,
    MockTranslateServiceProvider,
    setState,
} from '@vp/shared-util-testing';
import { FAQService } from '@vp/voter-portal-feature-faq';
import {
    AccordionVoteComponent,
    FooterComponentComponent,
    ModalInvalidCodesComponent,
    PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import { VerifyActions } from '@vp/voter-portal-ui-state';
import { FAQSection } from '@vp/voter-portal-util-types';
import { ConcatPipe, SortByPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { VerifyElectionGroupComponent } from '../verify-election-group/verify-election-group.component';
import { VerifyVoteQuestionComponent } from '../verify-vote-question/verify-vote-question.component';
import { VerifyComponent } from './verify.component';

describe('VerifyComponent', () => {
    let component: VerifyComponent;
    let fixture: ComponentFixture<VerifyComponent>;
    let faqService: FAQService;
    let store: MockStore;
    let modal: NgbModal;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                RouterTestingModule,
                VerifyComponent,
                TranslateModule,
                MockComponent(AccordionVoteComponent),
                MockComponent(VerifyVoteQuestionComponent),
                MockComponent(VerifyElectionGroupComponent),
                MockComponent(FooterComponentComponent),
                MockComponent(IconComponent),
                MockComponent(ModalInvalidCodesComponent),
                MockComponent(PresentationGroupComponent),
                MockPipe(TranslatePipe, (key: string) => key),
                MockPipe(ConcatPipe, mockConcat),
                MockPipe(SortByPipe, mockSortBy),
            ],
            providers: [
                MockStoreProvider(),
                MockProvider(FAQService),
                MockProvider(NgbModal, {
                    open: jest.fn().mockReturnValue({ componentInstance: {} }),
                }),
                MockTranslateServiceProvider({}),
            ],
        }).compileComponents();

        store = TestBed.inject(MockStore);
        modal = TestBed.inject(NgbModal);
        faqService = TestBed.inject(FAQService);
        fixture = TestBed.createComponent(VerifyComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    describe('"abandonned process in previous session" message', () => {
        let sentButNotCastDiv: DebugElement;

        const setFlagSentButNotCast = (flag: boolean) => {
            setState(store, { voteSentButNotCastInPreviousSession: flag });
            fixture.detectChanges();

            sentButNotCastDiv = fixture.debugElement.query(By.css('#warningSentButNotCast'));
        };

        it('show "abandonned process in previous session" message if flag is set', () => {
            setFlagSentButNotCast(true);
            expect(sentButNotCastDiv.nativeElement.textContent).toContain(
                'verify.warning.abandonedprocess',
            );
        });

        it('do not show "abandonned process in previous session" message if flag is not set', () => {
            setFlagSentButNotCast(false);
            expect(sentButNotCastDiv).toBeFalsy();
        });
    });

    describe('buttons', () => {
        it('should call showFAQ on click on show-faq-choice-codes-link', () => {
            const faqButton = fixture.debugElement.query(By.css(`#show-faq-choice-codes-link`));

            jest.spyOn(faqService, 'showFAQ');
            faqButton.nativeElement.click();

            expect(faqService.showFAQ).toHaveBeenCalledWith(FAQSection.WhatAreChoiceReturnCodes);
        });

        it('should open the invalid codes modal on click on the invalid codes button', () => {
            const invalidCodesButton = fixture.debugElement.query(By.css(`#invalid-codes`));
            invalidCodesButton.nativeElement.click();

            expect(modal.open).toHaveBeenCalledWith(ModalInvalidCodesComponent, expect.any(Object));
        });

        it('should dispatch codesVerified on validateCodes', () => {
            jest.spyOn(store, 'dispatch');

            component.validateCodes();

            expect(store.dispatch).toHaveBeenCalledWith(VerifyActions.codesVerified());
        });
    });
});
