/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { MockStore } from '@ngrx/store/testing';
import { TranslateModule } from '@ngx-translate/core';
import { MockStoreProvider, MockTranslateServiceProvider, setState } from '@vp/shared-util-testing';
import { BackendError } from '@vp/voter-portal-util-types';
import { MockProvider } from 'ng-mocks';

import { SendVoteModalComponent } from './send-vote-modal.component';

describe('SendVoteModalComponent', () => {
    let fixture: ComponentFixture<SendVoteModalComponent>;
    let store: MockStore;
    let activeModal: NgbActiveModal;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [TranslateModule, SendVoteModalComponent],
            providers: [
                MockProvider(NgbActiveModal),
                MockStoreProvider(),
                MockTranslateServiceProvider({}),
            ],
        }).compileComponents();
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(SendVoteModalComponent);
        store = TestBed.inject(MockStore);
        activeModal = TestBed.inject(NgbActiveModal);

        activeModal.close = jest.fn();

        fixture.detectChanges();
    });

    it('should let the modal title receive the initial focus', () => {
        const modalTitle: HTMLElement = fixture.nativeElement.querySelector('.modal-title');

        expect(modalTitle.getAttribute('tabindex')).toBe('-1');
        expect(modalTitle.hasAttribute('ngbAutofocus')).toBe(true);
    });

    it('should close when short choice return codes are registered in the store', () => {
        setState(store, {
            shortChoiceReturnCodes: [
                {
                    questionIdentification: 'mockQuestionIdentification',
                    shortChoiceReturnCode: 'mockChoiceReturnCode',
                },
            ],
        });

        fixture.detectChanges();

        expect(activeModal.close).toHaveBeenCalledTimes(1);
    });

    it('should close when an error is registered in the store', () => {
        setState(store, { error: new Error('mockError') as BackendError });

        fixture.detectChanges();

        expect(activeModal.close).toHaveBeenCalledTimes(1);
    });
});
