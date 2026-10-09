/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { NgbModal, NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { MockProvider } from 'ng-mocks';
import { ResultsModalComponent } from './results-modal/results-modal.component';
import { ResultsModalService } from './results-modal.service';

describe('ResultsModalService', () => {
    let service: ResultsModalService;
    let modalService: NgbModal;
    let modalRef: NgbModalRef;

    beforeEach(() => {
        modalRef = { componentInstance: {} } as NgbModalRef;

        TestBed.configureTestingModule({
            providers: [
                MockProvider(NgbModal, {
                    open: () => modalRef,
                }),
            ],
        });

        service = TestBed.inject(ResultsModalService);
        modalService = TestBed.inject(NgbModal);
    });

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    it('should open the results modal', () => {
        const openSpy = jest.spyOn(modalService, 'open');

        service.showResults('mockBallotBoxId');

        expect(openSpy).toHaveBeenNthCalledWith(
            1,
            ResultsModalComponent,
            expect.objectContaining({ size: 'xl' }),
        );
    });

    it('should pass the ballot box id to the modal', () => {
        service.showResults('mockBallotBoxId');

        expect(modalRef.componentInstance.ballotBoxId).toBe('mockBallotBoxId');
    });
});
