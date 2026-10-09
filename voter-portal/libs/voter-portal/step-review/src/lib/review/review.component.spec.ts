/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { signal, Signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { RouterTestingModule } from '@angular/router/testing';
import { NgbModal, NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslateModule, TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { mockConcat, mockSortBy } from '@vp/shared-util-testing';
import {
    AccordionVoteComponent,
    BackendErrorComponent,
    FooterComponentComponent,
    PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import { ConcatPipe, RichTextPipe, SortByPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockDirective, MockModule, MockPipe, MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { ReviewElectionGroupComponent } from '../review-election-group/review-election-group.component';
import { ReviewVoteQuestionComponent } from '../review-vote-question/review-vote-question.component';
import { ReviewComponent } from './review.component';
import { ReviewActions } from '@vp/voter-portal-ui-state';

describe('ReviewComponent', () => {
    let component: ReviewComponent;
    let fixture: ComponentFixture<ReviewComponent>;
    let confirmationService: ConfirmationService;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                ReviewComponent,
                RouterTestingModule,
                MockModule(TranslateModule),
                MockComponent(IconComponent),
                MockComponent(BackendErrorComponent),
                MockComponent(AccordionVoteComponent),
                MockComponent(ReviewVoteQuestionComponent),
                MockComponent(ReviewElectionGroupComponent),
                MockComponent(IconComponent),
                MockComponent(FooterComponentComponent),
                MockComponent(PresentationGroupComponent),
                MockDirective(ConditionallyDescribedByDirective),
                MockPipe(TranslatePipe),
                MockPipe(ConcatPipe, mockConcat),
                MockPipe(SortByPipe, mockSortBy),
                MockPipe(RichTextPipe),
            ],
            providers: [
                MockProvider(Store, {
                    selectSignal: <K>() => signal(<K>null) as Signal<K>,
                    dispatch: jest.fn(),
                }),
                MockProvider(ConfirmationService, { confirm: () => of(true) }),
                MockProvider(NgbModal, {
                    open: () => ({ shown: of(null) }) as unknown as NgbModalRef,
                }),
            ],
        }).compileComponents();

        confirmationService = TestBed.inject(ConfirmationService);
        fixture = TestBed.createComponent(ReviewComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    describe('sealing vote', () => {
        it('should call confirmSeal on seal button click', () => {
            jest.spyOn(confirmationService, 'confirm');
            const buttonElement = fixture.debugElement.query(
                By.css('#btn_seal_vote'),
            ).nativeElement;
            buttonElement.click();
            fixture.detectChanges();

            expect(confirmationService.confirm).toHaveBeenCalled();
        });
    });

    describe('buttons', () => {
        it('should show the sealing confirmation modal when the "Seal" button is clicked', () => {
            jest.spyOn(confirmationService, 'confirm');
            const buttonElement = fixture.debugElement.query(
                By.css('#btn_seal_vote'),
            ).nativeElement;
            buttonElement.click();
            fixture.detectChanges();

            expect(confirmationService.confirm).toHaveBeenCalled();
        });

        it('should cancel the prepared vote when the back button is clicked', () => {
            const store = TestBed.inject(Store);
            const buttonElement = fixture.debugElement.query(
                By.css('#btn_back_to_choose'),
            ).nativeElement;

            buttonElement.click();
            fixture.detectChanges();

            expect(store.dispatch).toHaveBeenCalledWith(ReviewActions.sealVoteCanceled());
        });
    });
});
