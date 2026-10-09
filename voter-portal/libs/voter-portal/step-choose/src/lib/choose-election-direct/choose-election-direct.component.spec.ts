/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed, fakeAsync, flushMicrotasks } from '@angular/core/testing';
import { FormBuilder, FormsModule } from '@angular/forms';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockElectionInformation, MockStoreProvider } from '@vp/shared-util-testing';
import {
    AccordionElectionComponent,
    AnswerComponent,
    ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockDirective, MockPipe } from 'ng-mocks';
import { ChooseElectionDirectCandidate } from '../choose-election-direct-candidate/choose-election-direct-candidate.component';
import { WriteInInputComponent } from '../write-in-input/write-in-input.component';
import { ChooseElectionDirect } from './choose-election-direct.component';

describe('ChooseElectionDirect', () => {
    let component: ChooseElectionDirect;
    let fixture: ComponentFixture<ChooseElectionDirect>;
    let electionInformation: ElectionInformation;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            providers: [FormBuilder, MockStoreProvider()],
        })
            .overrideComponent(ChooseElectionDirect, {
                set: {
                    imports: [
                        FormsModule,
                        MockComponent(AccordionElectionComponent),
                        MockComponent(AnswerComponent),
                        MockComponent(WriteInInputComponent),
                        MockComponent(IconComponent),
                        MockComponent(ChooseElectionDirectCandidate),
                        MockDirective(NgbTooltip),
                        MockDirective(TranslationListDirective),
                        MockDirective(ElectionCandidateGroupDirective),
                        MockPipe(TranslateTextPipe),
                        MockPipe(TranslatePipe),
                    ],
                },
            })
            .compileComponents();
    });

    function createComponent(options: Parameters<typeof MockElectionInformation>[0] = {}) {
        electionInformation = MockElectionInformation(options);

        if (options.writeInsAllowed) {
            const alignedEmptyPositions = electionInformation.writeInPositions.map(
                (writeInPosition, index) => ({
                    ...electionInformation.emptyList.emptyPositions[index],
                    positionOnList: writeInPosition.position,
                }),
            );

            electionInformation = {
                ...electionInformation,
                emptyList: {
                    ...electionInformation.emptyList,
                    emptyPositions: alignedEmptyPositions,
                },
            };
        }

        fixture = TestBed.createComponent(ChooseElectionDirect);
        component = fixture.componentInstance;
        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('allowedWriteIns', undefined);
        fixture.detectChanges();
    }

    it('should create', () => {
        createComponent();
        expect(component).toBeTruthy();
    });

    describe('answerChanged', () => {
        it('should emit when a candidate is selected', () => {
            createComponent();
            const emitSpy = jest.spyOn(component.answerChanged, 'emit');
            const candidate = electionInformation.candidates[0] as Candidate;

            component.toggleCandidate(candidate, true);

            expect(emitSpy).toHaveBeenCalledTimes(1);
        });

        it('should emit the current form value', () => {
            createComponent();
            const emitSpy = jest.spyOn(component.answerChanged, 'emit');
            const candidate = electionInformation.candidates[0] as Candidate;

            component.toggleCandidate(candidate, true);

            const emittedAnswers = emitSpy.mock.calls[0][0];
            expect(emittedAnswers.electionIdentification).toBe(
                electionInformation.election.electionIdentification,
            );
        });
    });

    describe('selectCandidate / deselectCandidate', () => {
        it('should add candidate when selecting', fakeAsync(() => {
            createComponent();
            const candidate = electionInformation.candidates[0] as Candidate;

            component.toggleCandidate(candidate, true);
            flushMicrotasks();

            expect(component.selectedCandidates().map(c => c.candidateIdentification)).toEqual([
                candidate.candidateIdentification,
            ]);
        }));

        it('should remove candidate when deselecting', fakeAsync(() => {
            createComponent();
            const candidate = electionInformation.candidates[0] as Candidate;

            component.toggleCandidate(candidate, true);
            component.toggleCandidate(candidate, false);
            flushMicrotasks();

            expect(component.selectedCandidates()).toEqual([]);
        }));
    });

    describe('isAtMandateLimit', () => {
        it('should be false when fewer candidates than positions are selected', () => {
            createComponent();
            const candidate = electionInformation.candidates[0] as Candidate;

            component.toggleCandidate(candidate, true);

            expect(component.isAtMandateLimit()).toBe(false);
        });

        it('should be true when all positions are filled', () => {
            const base = MockElectionInformation();
            const fillablePositions = base.emptyList.emptyPositions.slice(
                0,
                base.candidates.length,
            );
            electionInformation = {
                ...base,
                emptyList: { ...base.emptyList, emptyPositions: fillablePositions },
            };
            fixture = TestBed.createComponent(ChooseElectionDirect);
            component = fixture.componentInstance;
            fixture.componentRef.setInput('electionInformation', electionInformation);
            fixture.componentRef.setInput('allowedCandidateIds', undefined);
            fixture.componentRef.setInput('allowedWriteIns', undefined);
            fixture.detectChanges();

            fillablePositions.forEach((_: unknown, index: number) => {
                const candidate = electionInformation.candidates[index] as Candidate;
                component.toggleCandidate(candidate, true);
            });

            expect(component.isAtMandateLimit()).toBe(true);
        });
    });

    describe('write-ins', () => {
        it('should add and auto-select write-in when space is available', fakeAsync(() => {
            createComponent({ writeInsAllowed: true });

            component.addWriteInOption('Jane Doe');
            flushMicrotasks();

            expect(component.writeInOptions()).toEqual([{ text: 'Jane Doe', selected: true }]);
            expect(component.selectedWriteIns()).toEqual(['Jane Doe']);
        }));

        it('should keep write-in option visible when deselected', fakeAsync(() => {
            createComponent({ writeInsAllowed: true });

            component.addWriteInOption('Jane Doe');
            flushMicrotasks();

            component.toggleWriteIn(0, false);
            flushMicrotasks();

            expect(component.writeInOptions()).toEqual([{ text: 'Jane Doe', selected: false }]);
            expect(component.selectedWriteIns()).toEqual([]);
        }));

        it('should remove write-in from signals and form array', fakeAsync(() => {
            createComponent({ writeInsAllowed: true });

            component.addWriteInOption('Jane Doe');
            flushMicrotasks();

            component.removeWriteInOption(0);
            flushMicrotasks();

            expect(component.writeInOptions()).toEqual([]);
        }));

        it('should only remove the targeted write-in when deleting from the middle', fakeAsync(() => {
            createComponent({ writeInsAllowed: true, minimumEmptyPositions: 3 });

            component.addWriteInOption('Alpha');
            component.addWriteInOption('Bravo');
            component.addWriteInOption('Charlie');
            flushMicrotasks();

            component.removeWriteInOption(1);
            flushMicrotasks();

            expect(component.writeInOptions()).toEqual([
                { text: 'Alpha', selected: true },
                { text: 'Charlie', selected: true },
            ]);
            expect(component.selectedWriteIns()).toEqual(['Alpha', 'Charlie']);
        }));

        it('should not create chosen write-ins when writeInsAllowed is false', () => {
            createComponent();

            component.addWriteInOption('Jane Doe');

            expect(component.selectedWriteIns()).toEqual([]);
        });

        it('should position-align write-ins after candidates in the form arrays', fakeAsync(() => {
            createComponent({ writeInsAllowed: true });
            const emitSpy = jest.spyOn(component.answerChanged, 'emit');
            const candidate = electionInformation.candidates[0] as Candidate;

            // Select a candidate first
            component.toggleCandidate(candidate, true);
            flushMicrotasks();

            // Then add a write-in
            component.addWriteInOption('Jane Doe');
            flushMicrotasks();

            const formValue = emitSpy.mock.calls[emitSpy.mock.calls.length - 1][0];
            const chosenWriteIns = formValue.chosenWriteIns ?? [];
            expect(chosenWriteIns.length).toBeGreaterThan(1);

            // Candidate should be at index 0
            expect(formValue.chosenCandidates[0].candidateIdentification).toBe(
                electionInformation.candidates[0].candidateIdentification,
            );

            // Index 0 in chosenWriteIns should NOT have the write-in (that's the candidate position)
            expect(chosenWriteIns[0].writeIn).toBeNull();

            // Index 1 in chosenWriteIns should have the write-in (first position after candidates)
            expect(chosenWriteIns[1].writeIn).toBe('Jane Doe');
        }));

        it('should place write-in at index 0 when no candidates are selected', fakeAsync(() => {
            createComponent({ writeInsAllowed: true });
            const emitSpy = jest.spyOn(component.answerChanged, 'emit');

            component.addWriteInOption('Jane Doe');
            flushMicrotasks();

            const formValue = emitSpy.mock.calls[emitSpy.mock.calls.length - 1][0];
            const chosenWriteIns = formValue.chosenWriteIns ?? [];
            expect(chosenWriteIns.length).toBeGreaterThan(0);

            // No candidates selected, so write-in starts at index 0
            expect(chosenWriteIns[0].writeIn).toBe('Jane Doe');
        }));
    });
});
