/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { signal } from '@angular/core';
import { ComponentFixture, TestBed, fakeAsync, flushMicrotasks, tick } from '@angular/core/testing';
import { FormArray, FormControl, FormGroup } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslateService } from '@ngx-translate/core';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { Candidate, ElectionInformation, List, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockProvider } from 'ng-mocks';
import { EMPTY, of } from 'rxjs';
import { DeletionEvent } from '../choose-election-position/choose-election-position.component';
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
                    {
                        candidateIdentification: 'candidate-1',
                        candidateListIdentification: 'list-1-candidate-1',
                        positionOnList: 1,
                    },
                    {
                        candidateIdentification: 'candidate-2',
                        candidateListIdentification: 'list-1-candidate-2',
                        positionOnList: 2,
                    },
                ],
            },
            {
                listIdentification: 'list-2',
                candidatePositions: [
                    {
                        candidateIdentification: 'candidate-2',
                        candidateListIdentification: 'list-2-candidate-2',
                        positionOnList: 1,
                    },
                    {
                        candidateIdentification: 'candidate-2',
                        candidateListIdentification: 'list-2-candidate-2',
                        positionOnList: 2,
                    },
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
        expect(component.selectedCandidates()).toEqual([
            electionInformation.candidates[0] as Candidate,
        ]);
        expect(component.filledPositions()).toHaveLength(1);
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
                candidateListIdentification: list.candidatePositions[0].candidateListIdentification,
            },
            {
                candidateIdentification: list.candidatePositions[1].candidateIdentification,
                candidateListIdentification: list.candidatePositions[1].candidateListIdentification,
            },
        ]);
        expect(component.selectedList()).toEqual(list);

        component.selectList(electionInformation.emptyList);
        expect(electionInformationAnswerFormGroup.controls['chosenList'].value).toEqual({
            listIdentification: electionInformation.emptyList.listIdentification,
        });
        expect(component.selectedList()).toEqual(electionInformation.emptyList);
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
        expect(component.canRestoreList()).toBe(false);

        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            {
                candidateIdentification: 'candidate-2',
                candidateListIdentification: 'list-1-candidate-2',
            },
            { candidateIdentification: null, candidateListIdentification: null },
        ]);

        expect(component.selectedList()).toEqual(list);
        expect(component.canRestoreList()).toBe(true);

        component.restoreList();
        expect(confirmSpy).toHaveBeenCalledWith({
            title: 'listandcandidates.restoreoriginallistquestion.title',
            content: [
                'listandcandidates.restoreoriginallistquestion.text',
                'listandcandidates.restoreoriginallistquestion.confirm',
            ],
            confirmLabel: 'listandcandidates.restoreoriginallistquestion.yes',
        });

        expect(component.canRestoreList()).toBe(false);
        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: list.candidatePositions[0].candidateIdentification,
                candidateListIdentification: list.candidatePositions[0].candidateListIdentification,
            },
            {
                candidateIdentification: list.candidatePositions[1].candidateIdentification,
                candidateListIdentification: list.candidatePositions[1].candidateListIdentification,
            },
        ]);
    });

    it('should not restore original list when confirmation is rejected', () => {
        const list = electionInformation.lists[0] as List;
        jest.spyOn(confirmationService, 'confirm').mockReturnValue(of(false));

        component.selectList(list);
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            {
                candidateIdentification: 'candidate-2',
                candidateListIdentification: 'list-1-candidate-2',
            },
            { candidateIdentification: null, candidateListIdentification: null },
        ]);

        component.restoreList();

        expect(component.canRestoreList()).toBe(true);
        expect(electionInformationAnswerFormGroup.controls['chosenCandidates'].value).toEqual([
            {
                candidateIdentification: 'candidate-2',
                candidateListIdentification: 'list-1-candidate-2',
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

        expect(component.selectedList()).toEqual(electionInformation.emptyList);
        expect(component.canRestoreList()).toBe(true);
    });

    it('should allow restoring when selected list changes but candidates are kept', () => {
        const firstList = electionInformation.lists[0] as List;
        const secondList = electionInformation.lists[1] as List;

        component.selectList(firstList);
        expect(component.canRestoreList()).toBe(false);

        electionInformationAnswerFormGroup.controls['chosenList'].patchValue({
            listIdentification: secondList.listIdentification,
        });

        expect(component.selectedList()).toEqual(secondList);
        expect(component.canRestoreList()).toBe(true);
    });

    it('should allow restoring when same candidates are selected in different order', () => {
        const list = electionInformation.lists[0] as List;

        component.selectList(list);
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            list.candidatePositions[1],
            list.candidatePositions[0],
        ]);

        expect(component.selectedList()).toEqual(list);
        expect(component.canRestoreList()).toBe(true);
    });

    it('should remove write-ins from the component state', () => {
        electionInformationAnswerFormGroup.controls['chosenWriteIns'].patchValue([
            { writeIn: '  Jane   Doe  ' },
            { writeIn: null },
        ]);

        component.deleteCandidate(0);

        expect(component.filledPositions().filter(component.isChosenWriteIn)).toHaveLength(0);
    });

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
        const selectedCandidate = electionInformation.candidates[0] as Candidate;

        component.selectList(electionInformation.lists[0] as List);
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: selectedCandidate.candidateIdentification },
            { candidateIdentification: null },
        ]);
        flushMicrotasks();

        component.resetEmptyList();
        flushMicrotasks();

        const chosenList = electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup;
        expect(chosenList.controls['listIdentification'].value).toBe(
            electionInformation.emptyList.listIdentification,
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

        const listIdBefore = (
            electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup
        ).controls['listIdentification'].value;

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
        const host = { querySelector: jest.fn().mockReturnValue({ focus: addFocus }) };

        (
            component as unknown as {
                electionAccordion: () => { nativeElement: unknown };
            }
        ).electionAccordion = () => ({ nativeElement: host });

        component['focusElement']('.btn');
        tick();
        expect(addFocus).toHaveBeenCalledTimes(1);
    }));

    it('should focus fallback element when primary focus target is missing', fakeAsync(() => {
        const fallbackFocus = jest.fn();
        const host = {
            querySelector: jest.fn((selector: string) =>
                selector === '.candidate:last-child .btn-delete' ? { focus: fallbackFocus } : null,
            ),
        };

        (
            component as unknown as {
                electionAccordion: () => { nativeElement: unknown };
            }
        ).electionAccordion = () => ({ nativeElement: host });

        component['focusElement']('.btn-add', '.candidate:last-child .btn-delete');
        tick();
        expect(fallbackFocus).toHaveBeenCalledTimes(1);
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

        expect(component.emptyPositionCount()).toBe(1);
    });

    it('should keep focus logic safe when accordion host is missing', fakeAsync(() => {
        (component as unknown as { electionAccordion: () => undefined }).electionAccordion = () =>
            undefined;

        expect(() => {
            (
                component as unknown as {
                    focusElement: (selector: string, fallbackSelector?: string) => void;
                }
            ).focusElement('.btn');
            tick();
        }).not.toThrow();
    }));

    it('should keep only known candidates when syncing from answers', () => {
        electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
            { candidateIdentification: 'candidate-1' },
            { candidateIdentification: 'unknown' },
        ]);

        expect(component.selectedCandidates()).toEqual([
            electionInformation.candidates[0] as Candidate,
        ]);
    });

    describe('candidate selection modal', () => {
        it('should open ModalCandidateComponent', () => {
            modalOpen.mockReturnValueOnce({
                componentInstance: {},
                result: Promise.resolve([]),
            });

            component.openCandidateSelection();

            expect(modalOpen).toHaveBeenCalledWith(ModalCandidateComponent, expect.any(Object));
        });

        it('should apply selected candidates when the modal result resolves', fakeAsync(() => {
            const mockCandidate = {
                candidateIdentification: 'test-candidate-id',
            } as Candidate;
            modalOpen.mockReturnValueOnce({
                componentInstance: {},
                result: Promise.resolve([mockCandidate]),
            });

            component.openCandidateSelection();
            tick();

            expect(
                (component.electionInformationForm.controls.chosenCandidates as FormArray).at(0)
                    .value,
            ).toEqual({
                candidateIdentification: 'test-candidate-id',
                candidateListIdentification: null,
            });
        }));

        it('should animate and announce added write-ins', fakeAsync(() => {
            modalOpen.mockReturnValueOnce({
                componentInstance: {},
                result: Promise.resolve([{ writeIn: 'Jane Doe' }]),
            });

            component.openCandidateSelection();
            flushMicrotasks();

            expect(component.shouldAnimateCandidateEntry()).toBe(true);
            expect(component.filledPositions().filter(component.isChosenWriteIn)).toEqual([
                { writeIn: 'Jane Doe', writeInPositionIdentification: null },
            ]);

            tick();

            expect(component.screenReaderFeedback()).toEqual({
                key: 'listandcandidates.choosecomplete.screenreader',
                positions: [{ writeIn: 'Jane Doe' }],
            });
            expect(component.shouldAnimateCandidateEntry()).toBe(false);
        }));

        it('should focus the fallback delete button when the add button is gone', fakeAsync(() => {
            const deleteFocus = jest.fn();
            const host = {
                querySelector: jest.fn((selector: string) =>
                    selector === '.candidate:last-child .btn-delete'
                        ? { focus: deleteFocus }
                        : null,
                ),
            };
            (
                component as unknown as {
                    electionAccordion: () => { nativeElement: unknown };
                }
            ).electionAccordion = () => ({ nativeElement: host });
            electionInformationAnswerFormGroup.controls['chosenWriteIns'].patchValue([
                { writeIn: 'Existing write-in' },
                { writeIn: null },
            ]);
            modalOpen.mockReturnValueOnce({
                componentInstance: {},
                result: Promise.resolve([{ writeIn: 'Jane Doe' }]),
            });

            component.openCandidateSelection();
            tick();

            expect(deleteFocus).toHaveBeenCalledTimes(1);
        }));
    });

    describe('handleDeletion', () => {
        const confirmationConfig = {
            title: 'listandcandidates.clearconfirm.title',
            content: ['listandcandidates.clearconfirm.message'],
            confirmLabel: 'listandcandidates.clearconfirm.confirm',
        };

        let exitAnimation: jest.Mock;
        let deletion: DeletionEvent;

        beforeEach(() => {
            exitAnimation = jest.fn().mockReturnValue([]);
            const element = document.createElement('div');
            element.getAnimations = exitAnimation;
            deletion = new DeletionEvent(element);

            electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
                { candidateIdentification: 'candidate-1' },
                { candidateIdentification: 'candidate-2' },
            ]);
        });

        function setMinimalCandidateSelection(minimum: number): void {
            fixture.componentRef.setInput('electionInformation', {
                ...electionInformation,
                election: {
                    ...electionInformation.election,
                    minimalCandidateSelectionInList: minimum,
                },
            });
            fixture.detectChanges();
        }

        function emitDeletion(index: number): Promise<void> {
            return component.handleDeletion(deletion, index);
        }

        function chosenCandidateIds(): (string | null)[] {
            return electionInformationAnswerFormGroup.controls['chosenCandidates'].value.map(
                (position: { candidateIdentification: string | null }) =>
                    position.candidateIdentification,
            );
        }

        function chosenListId(): string | null {
            return (electionInformationAnswerFormGroup.controls['chosenList'] as FormGroup)
                .controls['listIdentification'].value;
        }

        it('should delete the position without confirmation when the minimal selection stays met', async () => {
            setMinimalCandidateSelection(1);
            const confirmSpy = jest.spyOn(confirmationService, 'confirm');

            await emitDeletion(0);

            expect(confirmSpy).not.toHaveBeenCalled();
            expect(exitAnimation).toHaveBeenCalledTimes(1);
            expect(chosenCandidateIds()).toEqual(['candidate-2', null]);
        });

        it('should ask for confirmation before animating when the deletion breaks the minimal selection', async () => {
            component.selectList(electionInformation.lists[0] as List);
            setMinimalCandidateSelection(2);
            const confirmSpy = jest.spyOn(confirmationService, 'confirm');

            const handled = emitDeletion(0);

            expect(exitAnimation).not.toHaveBeenCalled();

            await handled;

            expect(confirmSpy).toHaveBeenCalledWith(confirmationConfig);
        });

        it('should reset to the empty list once confirmed', async () => {
            component.selectList(electionInformation.lists[0] as List);
            setMinimalCandidateSelection(2);
            jest.spyOn(confirmationService, 'confirm').mockReturnValue(of(true));

            await emitDeletion(0);

            expect(exitAnimation).toHaveBeenCalledTimes(1);
            expect(chosenListId()).toBe(electionInformation.emptyList.listIdentification);
            expect(chosenCandidateIds()).toEqual([null, null]);
        });

        it('should keep the selection untouched when the confirmation is rejected', async () => {
            const list = electionInformation.lists[0] as List;
            component.selectList(list);
            setMinimalCandidateSelection(2);
            jest.spyOn(confirmationService, 'confirm').mockReturnValue(of(false));

            await emitDeletion(0);

            expect(exitAnimation).not.toHaveBeenCalled();
            expect(chosenListId()).toBe(list.listIdentification);
            expect(chosenCandidateIds()).toEqual(['candidate-1', 'candidate-2']);
        });

        it('should keep the selection untouched when the confirmation is dismissed', async () => {
            const list = electionInformation.lists[0] as List;
            component.selectList(list);
            setMinimalCandidateSelection(2);
            jest.spyOn(confirmationService, 'confirm').mockReturnValue(EMPTY);

            await emitDeletion(0);

            expect(exitAnimation).not.toHaveBeenCalled();
            expect(chosenListId()).toBe(list.listIdentification);
            expect(chosenCandidateIds()).toEqual(['candidate-1', 'candidate-2']);
        });

        it('should gate write-in deletions with the same minimal selection rule', async () => {
            component.selectList(electionInformation.lists[0] as List);
            electionInformationAnswerFormGroup.controls['chosenCandidates'].patchValue([
                { candidateIdentification: 'candidate-1' },
                { candidateIdentification: null },
            ]);
            electionInformationAnswerFormGroup.controls['chosenWriteIns'].patchValue([
                { writeIn: null },
                { writeIn: 'Jane Doe' },
            ]);
            setMinimalCandidateSelection(2);
            const confirmSpy = jest.spyOn(confirmationService, 'confirm');

            expect(component.filledPositions()).toHaveLength(2);

            await emitDeletion(1);

            expect(confirmSpy).toHaveBeenCalledWith(confirmationConfig);
            expect(chosenListId()).toBe(electionInformation.emptyList.listIdentification);
        });
    });
});
