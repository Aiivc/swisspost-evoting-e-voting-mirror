/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { signal } from '@angular/core';
import { ComponentFixture, TestBed, fakeAsync, flushMicrotasks, tick } from '@angular/core/testing';
import { FormArray, FormControl, FormGroup } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslateService } from '@ngx-translate/core';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { FAQSection } from '@vp/voter-portal-util-types';
import {
	Candidate,
	ElectionInformation,
	ElectionInformationAnswers,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { ChooseFormService } from '../choose-form.service';
import { ModalCandidateComponent } from '../modal-candidate/modal-candidate.component';
import { ChooseElectionComponent } from './choose-election.component';

function createElectionInformation(): ElectionInformation {
    return {
        election: {
            electionIdentification: 'election-1',
            candidateAccumulation: 2,
            minimalCandidateSelectionInList: 0,
            numberOfMandates: 2,
            writeInsAllowed: true,
        },
        candidates: [
            {
                candidateIdentification: 'candidate-1',
                displayCandidateLine1: { DE: 'Alice' },
            },
            {
                candidateIdentification: 'candidate-2',
                displayCandidateLine1: { DE: 'Bob' },
            },
        ] as Candidate[],
        emptyList: {
            listIdentification: 'list-empty',
            emptyPositions: [
                { positionOnList: 1, emptyPositionIdentification: 'ep-1' },
                { positionOnList: 2, emptyPositionIdentification: 'ep-2' },
            ],
        },
        lists: [
            {
                listIdentification: 'list-1',
                candidatePositions: [
                    { candidateIdentification: 'candidate-1', positionOnList: 1 },
                    { candidateIdentification: 'candidate-2', positionOnList: 2 },
                ],
            },
            {
                listIdentification: 'list-2',
                candidatePositions: [
                    { candidateIdentification: 'candidate-2', positionOnList: 1 },
                    { candidateIdentification: 'candidate-2', positionOnList: 2 },
                ],
            },
        ] as List[],
        writeInPositions: [
            { position: 1, writeInPositionIdentification: 'w-1' },
            { position: 2, writeInPositionIdentification: 'w-2' },
        ],
    } as ElectionInformation;
}

function createElectionAnswersFormGroup(
    electionInformation: ElectionInformation,
    includeWriteIns = true,
): FormGroup {
    const chosenCandidates = new FormArray(
        electionInformation.emptyList.emptyPositions.map(() => {
            return new FormGroup({
                candidateIdentification: new FormControl<string | null>(null),
                candidateListIdentification: new FormControl<string | null>(null),
            });
        }),
    );

    const electionInformationAnswerFormGroup = new FormGroup<any>({
        electionIdentification: new FormControl(
            electionInformation.election.electionIdentification,
        ),
        chosenCandidates,
        emptyListIds: new FormGroup({
            listIdentification: new FormControl(electionInformation.emptyList.listIdentification),
            emptyPositionIds: new FormArray(
                electionInformation.emptyList.emptyPositions.map(position => {
                    return new FormGroup({
                        emptyPositionIdentification: new FormControl(
                            position.emptyPositionIdentification,
                        ),
                    });
                }),
            ),
        }),
        chosenList: new FormGroup({
            listIdentification: new FormControl<string | null>(''),
        }),
    });

    if (includeWriteIns) {
        electionInformationAnswerFormGroup.addControl(
            'chosenWriteIns',
            new FormArray(
                electionInformation.writeInPositions.map(position => {
                    return new FormGroup({
                        writeInPositionIdentification: new FormControl(
                            position.writeInPositionIdentification,
                        ),
                        writeIn: new FormControl<string | null>(null),
                    });
                }),
            ),
        );
    }

    return electionInformationAnswerFormGroup;
}

describe('ChooseElectionComponent', () => {
    let component: ChooseElectionComponent;
    let fixture: ComponentFixture<ChooseElectionComponent>;
    let faqService: FAQService;
    let electionInformation: ElectionInformation;
    let electionInformationAnswerFormGroup: FormGroup;
    let createElectionInformationAnswersFormGroup: jest.Mock;
    let confirmationService: ConfirmationService;
    let modalOpen: jest.Mock;

    beforeEach(async () => {
        electionInformation = createElectionInformation();
        electionInformationAnswerFormGroup = createElectionAnswersFormGroup(electionInformation);
        createElectionInformationAnswersFormGroup = jest
            .fn()
            .mockReturnValue(electionInformationAnswerFormGroup);
        modalOpen = jest.fn().mockReturnValue({
            componentInstance: { accumulationByCandidate: signal(new Map()) },
            result: Promise.resolve(undefined),
        });

        await TestBed.configureTestingModule({
            imports: [ChooseElectionComponent],
            providers: [
                MockProvider(FAQService, { showFAQ: jest.fn() }),
                MockProvider(ConfirmationService, { confirm: jest.fn(() => of(true)) }),
                MockProvider(NgbModal, { open: modalOpen }),
                MockProvider(TranslateService, { instant: jest.fn((key: string) => key) }),
                MockProvider(TranslateTextPipe, { transform: jest.fn((v: any) => v?.DE ?? '') }),
            ],
        })
            .overrideComponent(ChooseElectionComponent, {
                set: {
                    template: '',
                    providers: [
                        MockProvider(ChooseFormService, {
                            buildElectionInformationAnswers:
                                createElectionInformationAnswersFormGroup,
                        }),
                        MockProvider(TranslateTextPipe, {
                            transform: jest.fn((v: any) => v?.DE ?? ''),
                        }),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ChooseElectionComponent);
        component = fixture.componentInstance;
        faqService = TestBed.inject(FAQService);
        confirmationService = TestBed.inject(ConfirmationService);

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('allowedWriteIns', undefined);
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
        expect(createElectionInformationAnswersFormGroup).toHaveBeenCalledWith(electionInformation);
    });

    it('should emit answerChanged and sync selected candidates on form changes', () => {
        const answerChangedSpy = jest.fn();
        component.answerChanged.subscribe(answerChangedSpy);

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-1' },
            { candidateIdentification: null },
        ]);

        expect(answerChangedSpy).toHaveBeenCalled();
        expect(component.candidates()).toEqual([electionInformation.candidates[0] as Candidate]);
        expect(component.filledPositionCount()).toBe(1);
    });

    it('should delegate write-ins FAQ display to FAQ service', () => {
        component.showWriteInsFAQ();
        expect(faqService.showFAQ).toHaveBeenCalledWith(FAQSection.HowToUseWriteIns);
    });

    it('should select a regular list then switch to the empty list', () => {
        const list = electionInformation.lists[0] as List;

        component.selectList(list);
        expect(electionInformationAnswerFormGroup.controls['chosenList'].value).toEqual({
            listIdentification: list.listIdentification,
        });
        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: list.candidatePositions[0].candidateIdentification,
                candidateListIdentification: null,
            },
            {
                candidateIdentification: list.candidatePositions[1].candidateIdentification,
                candidateListIdentification: null,
            },
        ]);
        expect(component.hasSelectedList()).toBe(true);

        component.selectList(electionInformation.emptyList);
        expect(electionInformationAnswerFormGroup.controls['chosenList'].value).toEqual({
            listIdentification: electionInformation.emptyList.listIdentification,
        });
        expect(component.hasSelectedList()).toBe(true);
        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: null,
                candidateListIdentification: null,
            },
            {
                candidateIdentification: null,
                candidateListIdentification: null,
            },
        ]);
    });

    it('should offer restoring the selected list candidates after manual changes', () => {
        const list = electionInformation.lists[0] as List;
        const confirmSpy = jest.spyOn(confirmationService, 'confirm');

        component.selectList(list);
        expect(component.canRestoreOriginalList()).toBe(false);

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-2' },
            { candidateIdentification: null },
        ]);

        expect(component.selectedActualList()).toEqual(list);
        expect(component.canRestoreOriginalList()).toBe(true);

        component.restoreOriginalList();
        expect(confirmSpy).toHaveBeenCalledWith({
            title: 'listandcandidates.restoreoriginallistquestion.title',
            content: [
                'listandcandidates.restoreoriginallistquestion.text',
                'listandcandidates.restoreoriginallistquestion.confirm',
            ],
            confirmLabel: 'listandcandidates.restoreoriginallistquestion.yes',
        });

        expect(component.canRestoreOriginalList()).toBe(false);
        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: list.candidatePositions[0].candidateIdentification,
                candidateListIdentification: null,
            },
            {
                candidateIdentification: list.candidatePositions[1].candidateIdentification,
                candidateListIdentification: null,
            },
        ]);
    });

    it('should not restore original list when confirmation is rejected', () => {
        const list = electionInformation.lists[0] as List;
        jest.spyOn(confirmationService, 'confirm').mockReturnValue(of(false));

        component.selectList(list);
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-2' },
            { candidateIdentification: null },
        ]);

        component.restoreOriginalList();

        expect(component.canRestoreOriginalList()).toBe(true);
        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: 'candidate-2',
                candidateListIdentification: null,
            },
            {
                candidateIdentification: null,
                candidateListIdentification: null,
            },
        ]);
    });

    it('should allow restoring when empty list is selected and candidates were manually added', () => {
        component.selectList(electionInformation.emptyList);

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-1' },
            { candidateIdentification: null },
        ]);

        expect(component.selectedActualList()).toEqual(electionInformation.emptyList);
        expect(component.canRestoreOriginalList()).toBe(true);
    });

    it('should allow restoring when selected list changes but candidates are kept', () => {
        const firstList = electionInformation.lists[0] as List;
        const secondList = electionInformation.lists[1] as List;

        component.selectList(firstList);
        expect(component.canRestoreOriginalList()).toBe(false);

        electionInformationAnswerFormGroup.controls['chosenList'].patchValue({
            listIdentification: secondList.listIdentification,
        });

        expect(component.selectedActualList()).toEqual(secondList);
        expect(component.canRestoreOriginalList()).toBe(true);
    });

    it('should allow restoring when same candidates are selected in different order', () => {
        const list = electionInformation.lists[0] as List;

        component.selectList(list);
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            {
                candidateIdentification: list.candidatePositions[1].candidateIdentification,
            },
            {
                candidateIdentification: list.candidatePositions[0].candidateIdentification,
            },
        ]);

        expect(component.selectedActualList()).toEqual(list);
        expect(component.canRestoreOriginalList()).toBe(true);
    });

    it('should remove write-ins from the component state', fakeAsync(() => {
        const writeInControl = new FormControl<string | null>('  Jane   Doe  ');
        component.writeIns.set([writeInControl]);

        component.removeWriteIn(writeInControl);
        tick();

        expect(component.writeIns()).toHaveLength(0);
    }));

    it('should accumulate and delete candidates in chosenCandidates', fakeAsync(() => {
        const selectedCandidate = electionInformation.candidates[0] as Candidate;
        const secondCandidate = electionInformation.candidates[1] as Candidate;

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: selectedCandidate.candidateIdentification },
            { candidateIdentification: secondCandidate.candidateIdentification },
        ]);
        component.accumulateCandidate(0);
        flushMicrotasks();
        expect(
            electionInformationAnswerFormGroup.controls['chosenCandidates'].value
                .map((v: { candidateIdentification: string | null }) => v.candidateIdentification)
                .slice(0, 2),
        ).toEqual([
            selectedCandidate.candidateIdentification,
            selectedCandidate.candidateIdentification,
        ]);

        component.deleteCandidate(0);
        flushMicrotasks();
        expect(
            electionInformationAnswerFormGroup.controls['chosenCandidates'].value.map(
                (v: { candidateIdentification: string | null }) => v.candidateIdentification,
            ),
        ).not.toEqual([
            selectedCandidate.candidateIdentification,
            selectedCandidate.candidateIdentification,
        ]);
    }));

    it('should reset to empty list when deleting the last candidate and minimalCandidateSelectionInList = 1', fakeAsync(() => {
        const testElectionInformation = createElectionInformation();
        testElectionInformation.election.minimalCandidateSelectionInList = 1;
        
        fixture.componentRef.setInput('electionInformation', testElectionInformation);
        fixture.detectChanges();
        flushMicrotasks();
        
        const selectedCandidate = testElectionInformation.candidates[0] as Candidate;

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: selectedCandidate.candidateIdentification },
            { candidateIdentification: null },
        ]);
        flushMicrotasks();

        component.deleteCandidate(0);
        flushMicrotasks();

        const chosenList = electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup;
        expect(chosenList.controls['listIdentification'].value).toBe(
            testElectionInformation.emptyList.listIdentification,
        );
        expect(
            electionInformationAnswerFormGroup.controls['chosenCandidates'].value.every(
                (v: { candidateIdentification: string | null }) =>
                    v.candidateIdentification === null,
            ),
        ).toBe(true);
    }));

    it('should NOT reset to empty list when deleting the last candidate and minimalCandidateSelectionInList = 0', fakeAsync(() => {
        const selectedCandidate = electionInformation.candidates[0] as Candidate;
        const list = electionInformation.lists[0] as List;

        electionInformationAnswerFormGroup.controls['chosenList'].patchValue({
            listIdentification: list.listIdentification,
        });
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: selectedCandidate.candidateIdentification },
            { candidateIdentification: null },
        ]);
        flushMicrotasks();

        const listIdBefore = (electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup).controls['listIdentification'].value;

        component.deleteCandidate(0);
        flushMicrotasks();

        const chosenList = electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup;
        expect(chosenList.controls['listIdentification'].value).toBe(listIdBefore);
        expect(chosenList.controls['listIdentification'].value).not.toBe(
            electionInformation.emptyList.listIdentification,
        );
    }));

    it('should not reset to empty list when other candidates remain after deletion', fakeAsync(() => {
        const selectedCandidate = electionInformation.candidates[0] as Candidate;
        const secondCandidate = electionInformation.candidates[1] as Candidate;

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: selectedCandidate.candidateIdentification },
            { candidateIdentification: secondCandidate.candidateIdentification },
        ]);
        flushMicrotasks();

        const chosenList = electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup;
        const listIdBefore = chosenList.controls['listIdentification'].value;

        component.deleteCandidate(0);
        flushMicrotasks();

        expect(chosenList.controls['listIdentification'].value).toBe(listIdBefore);
    }));

    it('should remove disallowed candidates when allowedCandidateIds input changes', fakeAsync(() => {
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            {
                candidateIdentification: 'candidate-1',
                candidateListIdentification: 'list-1',
            },
            {
                candidateIdentification: 'candidate-2',
                candidateListIdentification: 'list-1',
            },
        ]);

        fixture.componentRef.setInput('allowedCandidateIds', new Set(['candidate-1']));
        fixture.detectChanges();
        flushMicrotasks();

        const chosenCandidates =
            electionInformationAnswerFormGroup.controls['chosenCandidates'].value;
        expect(chosenCandidates[0].candidateIdentification).toBe('candidate-1');
        expect(chosenCandidates[1].candidateIdentification).toBeNull();
        expect(chosenCandidates[1].candidateListIdentification).toBeNull();
    }));

    it('should not throw when focusElement is called without delete buttons', fakeAsync(() => {
        const addFocus = jest.fn();
        const host = {
            querySelectorAll: jest.fn().mockReturnValue([]),
            querySelector: jest.fn().mockReturnValue({ focus: addFocus }),
        };

        (
            component as unknown as {
                electionAccordion: () => { nativeElement: unknown };
            }
        ).electionAccordion = () => ({ nativeElement: host });

        component['focusElement']();
        tick();
        expect(addFocus).toHaveBeenCalledTimes(1);
    }));

    it('should focus closest delete button and clamp to previous when deleting last', fakeAsync(() => {
        const firstDeleteFocus = jest.fn();
        const secondDeleteFocus = jest.fn();
        const remainingDeleteFocus = jest.fn();
        const host = {
            querySelectorAll: jest
                .fn()
                .mockReturnValueOnce([{ focus: firstDeleteFocus }, { focus: secondDeleteFocus }])
                .mockReturnValueOnce([{ focus: remainingDeleteFocus }]),
            querySelector: jest.fn(),
        };

        (
            component as unknown as {
                electionAccordion: () => { nativeElement: unknown };
            }
        ).electionAccordion = () => ({ nativeElement: host });

        component['focusElement'](1);
        tick();
        expect(secondDeleteFocus).toHaveBeenCalledTimes(1);

        component['focusElement'](1);
        tick();
        expect(remainingDeleteFocus).toHaveBeenCalledTimes(1);
    }));

    it('should leave candidates unchanged when all are allowed', fakeAsync(() => {
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-1' },
            { candidateIdentification: null },
        ]);

        fixture.componentRef.setInput('allowedCandidateIds', new Set(['candidate-1']));
        fixture.detectChanges();
        flushMicrotasks();

        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: 'candidate-1',
                candidateListIdentification: null,
            },
            { candidateIdentification: null, candidateListIdentification: null },
        ]);
    }));

    it('should expose only remaining empty positions after selections', () => {
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-1' },
            { candidateIdentification: null },
        ]);

        expect(component.emptyPositions()).toHaveLength(1);
        expect(component.emptyPositions()[0].emptyPositionIdentification).toBe('ep-2');
    });

    it('should keep focus logic safe when accordion host is missing', fakeAsync(() => {
        (component as unknown as { electionAccordion: () => undefined }).electionAccordion = () =>
            undefined;

        expect(() => {
            (
                component as unknown as {
                    focusElement: (previousFocusedIndex?: number) => void;
                }
            ).focusElement();
            tick();
        }).not.toThrow();
    }));

    it('should keep only known candidates when syncing from answers', () => {
        (
            component as unknown as {
                syncSelectionStateFromAnswer: (
                    electionInformationAnswer: ElectionInformationAnswers,
                ) => void;
            }
        ).syncSelectionStateFromAnswer({
            electionIdentification: 'election-1',
            chosenCandidates: [
                { candidateIdentification: 'candidate-1' },
                { candidateIdentification: 'unknown' },
                { candidateIdentification: null },
            ],
        } as ElectionInformationAnswers);

        expect(component.candidates()).toEqual([electionInformation.candidates[0] as Candidate]);
    });

    describe('candidate selection modal', () => {
        beforeEach(() => {
            const chosenCandidateFormGroups = component
                .electionInformation()
                .emptyList.emptyPositions.map(
                    () =>
                        new FormGroup({
                            candidateIdentification: new FormControl<string | null>(null),
                        }),
                );
            component.electionInformationAnswerFormGroup.controls.chosenCandidates = new FormArray(
                chosenCandidateFormGroups,
            );
        });

        it('should open ModalCandidateComponent', () => {
            component.openCandidateSelectionModal();

            expect(modalOpen).toHaveBeenCalledWith(ModalCandidateComponent, expect.any(Object));
        });

        it('should apply selected candidates when the modal result resolves', fakeAsync(() => {
            const mockCandidate = {
                candidateIdentification: 'test-candidate-id',
            } as Candidate;
            modalOpen.mockReturnValueOnce({
                componentInstance: { accumulationByCandidate: signal(new Map()) },
                result: Promise.resolve([mockCandidate]),
            });

            component.openCandidateSelectionModal();
            tick();

            expect(
                component.electionInformationAnswerFormGroup.controls.chosenCandidates.at(0).value,
            ).toEqual({ candidateIdentification: 'test-candidate-id' });
        }));
    });
});
