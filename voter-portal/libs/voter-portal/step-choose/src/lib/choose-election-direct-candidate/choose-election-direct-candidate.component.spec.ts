/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockElectionInformation } from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ChooseElectionDirectCandidate } from './choose-election-direct-candidate.component';

describe('ChooseElectionDirectCandidate', () => {
    let component: ChooseElectionDirectCandidate;
    let fixture: ComponentFixture<ChooseElectionDirectCandidate>;
    let electionInformation: ElectionInformation;
    let candidate: Candidate;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ChooseElectionDirectCandidate],
        })
            .overrideComponent(ChooseElectionDirectCandidate, {
                set: {
                    imports: [
                        FormsModule,
                        MockComponent(AnswerComponent),
                        MockComponent(IconComponent),
                        MockPipe(TranslateTextPipe),
                        MockPipe(TranslatePipe),
                    ],
                },
            })
            .compileComponents();
    });

    function createComponent({
        isAtMandateLimit = false,
        selectedCandidates = [] as Candidate[],
        allowedCandidateIds = undefined as Set<string> | undefined,
    } = {}) {
        electionInformation = MockElectionInformation();
        candidate = electionInformation.candidates[0] as Candidate;

        fixture = TestBed.createComponent(ChooseElectionDirectCandidate);
        component = fixture.componentInstance;
        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('candidate', candidate);
        fixture.componentRef.setInput('allowedCandidateIds', allowedCandidateIds);
        fixture.componentRef.setInput('isAtMandateLimit', isAtMandateLimit);
        fixture.componentRef.setInput('selectedCandidates', selectedCandidates);
        fixture.detectChanges();
    }

    it('should create', () => {
        createComponent();
        expect(component).toBeTruthy();
    });

    describe('isSelected', () => {
        it('should be true when candidate is in selectedCandidates', () => {
            const ei = MockElectionInformation();
            const c = ei.candidates[0] as Candidate;
            electionInformation = ei;
            candidate = c;

            fixture = TestBed.createComponent(ChooseElectionDirectCandidate);
            component = fixture.componentInstance;
            fixture.componentRef.setInput('electionInformation', ei);
            fixture.componentRef.setInput('candidate', c);
            fixture.componentRef.setInput('allowedCandidateIds', undefined);
            fixture.componentRef.setInput('isAtMandateLimit', false);
            fixture.componentRef.setInput('selectedCandidates', [c]);
            fixture.detectChanges();

            expect(component.isSelected()).toBe(true);
        });

        it('should be false when candidate is not in selectedCandidates', () => {
            createComponent({ selectedCandidates: [] });
            expect(component.isSelected()).toBe(false);
        });
    });

    describe('isDisabled', () => {
        it('should be false when not at mandate limit and no allowedCandidateIds restriction', () => {
            createComponent({ isAtMandateLimit: false });
            expect(component.isDisabled()).toBe(false);
        });

        it('should be true when at mandate limit', () => {
            createComponent({ isAtMandateLimit: true });
            expect(component.isDisabled()).toBe(true);
        });

        it('should be true when candidate is not in allowedCandidateIds', () => {
            createComponent({ allowedCandidateIds: new Set(['other-id']) });
            expect(component.isDisabled()).toBe(true);
        });

        it('should be false when candidate is in allowedCandidateIds', () => {
            const ei = MockElectionInformation();
            const c = ei.candidates[0] as Candidate;

            fixture = TestBed.createComponent(ChooseElectionDirectCandidate);
            component = fixture.componentInstance;
            fixture.componentRef.setInput('electionInformation', ei);
            fixture.componentRef.setInput('candidate', c);
            fixture.componentRef.setInput(
                'allowedCandidateIds',
                new Set([c.candidateIdentification]),
            );
            fixture.componentRef.setInput('isAtMandateLimit', false);
            fixture.componentRef.setInput('selectedCandidates', []);
            fixture.detectChanges();

            expect(component.isDisabled()).toBe(false);
        });
    });

    describe('toggled output', () => {
        it('should emit when toggled output fires', () => {
            createComponent();
            const emitSpy = jest.spyOn(component.toggled, 'emit');

            component.toggled.emit(true);

            expect(emitSpy).toHaveBeenCalledWith(true);
        });
    });

    describe('emit', () => {
        it('should prevent default event when not selected and disabled', () => {
            createComponent({
                isAtMandateLimit: true,
                selectedCandidates: [],
            });

            const mockEvent = { preventDefault: jest.fn() } as unknown as Event;
            component.emit(mockEvent);

            expect(mockEvent.preventDefault).toHaveBeenCalled();
        });

        it('should not prevent default event when candidate is not disabled', () => {
            createComponent({
                isAtMandateLimit: false,
                selectedCandidates: [],
            });

            const mockEvent = { preventDefault: jest.fn() } as unknown as Event;
            component.emit(mockEvent);

            expect(mockEvent.preventDefault).not.toHaveBeenCalled();
        });
    });
});
