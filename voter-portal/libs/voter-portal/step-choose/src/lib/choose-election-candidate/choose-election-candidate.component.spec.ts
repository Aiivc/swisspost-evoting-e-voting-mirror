/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockCandidate, MockElectionInformation } from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { ChooseElectionCandidateComponent } from './choose-election-candidate.component';

describe('ChooseElectionCandidateComponent', () => {
    let component: ChooseElectionCandidateComponent;
    let fixture: ComponentFixture<ChooseElectionCandidateComponent>;
    let electionInformation: ElectionInformation;
    let candidate: Candidate;
    let confirmationService: { confirm: jest.Mock };

    beforeEach(async () => {
        confirmationService = { confirm: jest.fn().mockReturnValue(of(true)) };

        await TestBed.configureTestingModule({
            imports: [ChooseElectionCandidateComponent],
            providers: [{ provide: ConfirmationService, useValue: confirmationService }],
        })
            .overrideComponent(ChooseElectionCandidateComponent, {
                set: {
                    imports: [
                        MockComponent(AnswerComponent),
                        MockPipe(TranslateTextPipe, () => 'translated'),
                        MockComponent(IconComponent),
                        MockPipe(TranslatePipe, (value: string) => value),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ChooseElectionCandidateComponent);
        component = fixture.componentInstance;
        fixture.nativeElement.getAnimations = jest.fn().mockReturnValue([]);

        candidate = MockCandidate();

        electionInformation = MockElectionInformation();
        electionInformation.election = {
            ...electionInformation.election,
            numberOfMandates: 2,
            candidateAccumulation: 2,
            minimalCandidateSelectionInList: 1,
        };

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.componentRef.setInput('chosenCandidates', [candidate]);
        fixture.componentRef.setInput('candidate', candidate);
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should allow accumulation below mandate and accumulation limits', () => {
        expect(component.isAtMandateLimit()).toBe(false);
        expect(component.isAtAccumulationLimit()).toBe(false);

        const button: HTMLButtonElement = fixture.debugElement.query(
            By.css('.btn-accumulate'),
        ).nativeElement;
        expect(button.getAttribute('aria-disabled')).toBe('false');

        expect(button.getAttribute('aria-describedby')).toBe(`candidate-${component.uniqueId()}`);
    });

    it('should block accumulation at mandate limit and describe the no-seats feedback', () => {
        fixture.componentRef.setInput(
            'filledPositionCount',
            electionInformation.election.numberOfMandates,
        );
        fixture.detectChanges();

        expect(component.isAtMandateLimit()).toBe(true);
        expect(component.isAtAccumulationLimit()).toBe(false);

        const button: HTMLButtonElement = fixture.debugElement.query(
            By.css('.btn-accumulate'),
        ).nativeElement;
        expect(button.getAttribute('aria-disabled')).toBe('true');
        expect(button.getAttribute('aria-describedby')).toBe(
            `candidate-${component.uniqueId()} no-seats-available-${electionInformation.election.electionIdentification}`,
        );
    });

    it('should block accumulation at candidate accumulation limit and describe the max-cumul feedback', () => {
        fixture.componentRef.setInput('filledPositionCount', 0);
        fixture.componentRef.setInput('chosenCandidates', [candidate, candidate]);
        fixture.detectChanges();

        expect(component.isAtMandateLimit()).toBe(false);
        expect(component.isAtAccumulationLimit()).toBe(true);

        const button: HTMLButtonElement = fixture.debugElement.query(
            By.css('.btn-accumulate'),
        ).nativeElement;
        expect(button.getAttribute('aria-disabled')).toBe('true');
        expect(button.getAttribute('aria-describedby')).toBe(
            `candidate-${component.uniqueId()} at-accumulation-limit-${component.uniqueId()}`,
        );

        const feedback: HTMLElement = fixture.debugElement.query(
            By.css(`#at-accumulation-limit-${component.uniqueId()}`),
        ).nativeElement;
        expect(feedback.textContent).toContain('listandcandidates.maxcumulreached.screenreader');
    });

    it('should emit accumulated when clicking accumulate button', () => {
        const accumulatedSpy = jest.fn();
        component.accumulated.subscribe(accumulatedSpy);

        fixture.debugElement.query(By.css('.btn-accumulate')).nativeElement.click();

        expect(accumulatedSpy).toHaveBeenCalledTimes(1);
    });

    it('should not emit accumulated when clicking the disabled accumulate button', () => {
        fixture.componentRef.setInput('filledPositionCount', 0);
        fixture.componentRef.setInput('chosenCandidates', [candidate, candidate]);
        fixture.detectChanges();

        const accumulatedSpy = jest.fn();
        component.accumulated.subscribe(accumulatedSpy);

        fixture.debugElement.query(By.css('.btn-accumulate')).nativeElement.click();

        expect(accumulatedSpy).not.toHaveBeenCalled();
    });

    it('should emit deleted when clicking delete button', fakeAsync(() => {
        fixture.componentRef.setInput('filledPositionCount', 2);
        fixture.detectChanges();

        const deletedSpy = jest.fn();
        component.deleted.subscribe(deletedSpy);

        fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

        tick(16); // flush requestAnimationFrame + Promise microtasks

        expect(deletedSpy).toHaveBeenCalledTimes(1);
        expect(confirmationService.confirm).not.toHaveBeenCalled();
    }));

    describe('unselectCandidate confirmation', () => {
        it('should show confirmation when deleting would violate minimal candidate selection in list', () => {
            fixture.componentRef.setInput('filledPositionCount', 1);
            fixture.detectChanges();

            fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

            expect(confirmationService.confirm).toHaveBeenCalledWith({
                title: 'listandcandidates.clearconfirm.title',
                content: ['listandcandidates.clearconfirm.message'],
                confirmLabel: 'listandcandidates.clearconfirm.confirm',
            });
        });

        it('should emit minimalCandidateSelectionReached when confirmation is accepted', fakeAsync(() => {
            fixture.componentRef.setInput('filledPositionCount', 1);
            fixture.detectChanges();
            confirmationService.confirm.mockReturnValue(of(true));

            const deletedSpy = jest.fn();
            const minimalCandidateSelectionReachedSpy = jest.fn();
            component.deleted.subscribe(deletedSpy);
            component.minimalCandidateSelectionReached.subscribe(
                minimalCandidateSelectionReachedSpy,
            );

            fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

            tick(16);

            expect(minimalCandidateSelectionReachedSpy).toHaveBeenCalledTimes(1);
            expect(deletedSpy).not.toHaveBeenCalled();
        }));

        it('should not emit deleted when confirmation is cancelled', fakeAsync(() => {
            fixture.componentRef.setInput('filledPositionCount', 1);
            fixture.detectChanges();
            confirmationService.confirm.mockReturnValue(of(false));

            const deletedSpy = jest.fn();
            component.deleted.subscribe(deletedSpy);

            fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

            tick(16);

            expect(deletedSpy).not.toHaveBeenCalled();
        }));

        it('should not emit deleted when confirmation is dismissed', fakeAsync(() => {
            fixture.componentRef.setInput('filledPositionCount', 1);
            fixture.detectChanges();
            confirmationService.confirm.mockReturnValue(EMPTY);

            const deletedSpy = jest.fn();
            component.deleted.subscribe(deletedSpy);

            fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

            tick(16);

            expect(deletedSpy).not.toHaveBeenCalled();
        }));

        it('should not show confirmation when minimal candidate selection in list is still met', () => {
            fixture.componentRef.setInput('filledPositionCount', 2);
            fixture.detectChanges();

            fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

            expect(confirmationService.confirm).not.toHaveBeenCalled();
        });
    });
});
