/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockCandidate, MockElectionInformation } from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ChooseElectionCandidateComponent } from './choose-election-candidate.component';

describe('ChooseElectionCandidateComponent', () => {
    let component: ChooseElectionCandidateComponent;
    let fixture: ComponentFixture<ChooseElectionCandidateComponent>;
    let electionInformation: ElectionInformation;
    let candidate: Candidate;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ChooseElectionCandidateComponent],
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

    it('should emit deleted when clicking the delete button', () => {
        const deletedSpy = jest.fn();
        component.deleted.subscribe(deletedSpy);

        fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

        expect(deletedSpy).toHaveBeenCalledTimes(1);
    });
});
