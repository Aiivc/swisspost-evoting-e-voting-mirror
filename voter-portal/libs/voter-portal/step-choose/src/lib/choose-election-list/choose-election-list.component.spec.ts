/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import { DestroyRef } from '@angular/core';
import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { FormControl, FormGroup } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    MockElectionInformation,
    MockStoreProvider,
    mockTranslateText,
    RandomItem,
} from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { ListSelectionMode } from '@vp/voter-portal-util-types';
import { List, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ModalListChangeConfirmComponent } from '../modal-list-change-confirm/modal-list-change-confirm.component';
import { ModalListSelectionModeComponent } from '../modal-list-selection-mode/modal-list-selection-mode.component';
import { ModalListComponent } from '../modal-list/modal-list.component';
import { ChooseElectionListComponent } from './choose-election-list.component';

describe('ChooseElectionListComponent', () => {
    let component: ChooseElectionListComponent;
    let fixture: ComponentFixture<ChooseElectionListComponent>;
    let list: List;
    let modalService: { open: jest.Mock };

    beforeEach(async () => {
        modalService = { open: jest.fn() };

        await TestBed.configureTestingModule({
            imports: [ChooseElectionListComponent],
            providers: [
                MockProvider(DestroyRef),
                MockProvider(TranslateService, {
                    getCurrentLang: jest.fn().mockReturnValue('FR'),
                    getDefaultLang: jest.fn().mockReturnValue('FR'),
                    instant: jest.fn((key: string) => key),
                }),
                MockProvider(TranslateTextPipe, { transform: mockTranslateText }),
                MockStoreProvider({ explicitListSelections: new Set<string>() }),
                MockProvider(ConfirmationService),
                { provide: NgbModal, useValue: modalService },
            ],
        })
            .overrideComponent(ChooseElectionListComponent, {
                set: {
                    imports: [
                        NgClass,
                        MockComponent(AnswerComponent),
                        MockComponent(IconComponent),
                        MockPipe(TranslateTextPipe, mockTranslateText),
                        MockPipe(TranslatePipe, (value: string) => value),
                    ],
                    providers: [MockProvider(TranslateTextPipe, { transform: mockTranslateText })],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ChooseElectionListComponent);
        component = fixture.componentInstance;

        const electionInformation = MockElectionInformation({ hasLists: true });
        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.componentRef.setInput(
            'chosenListFormGroup',
            new FormGroup({
                listIdentification: new FormControl('', { nonNullable: true }),
            }),
        );
        list = RandomItem(electionInformation.lists);

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should set listIdentification when selectList is called', () => {
        component.selectList(list);

        expect(component.chosenListFormGroup().controls.listIdentification.value).toBe(
            list.listIdentification,
        );
    });

    it('should not emit listSelected for "change list only" mode', () => {
        const emitSpy = jest.spyOn(component.listSelected, 'emit');

        component.selectList(list, ListSelectionMode.ChangeListOnly);

        expect(emitSpy).not.toHaveBeenCalled();
    });

    it('should emit listSelected for "change list and candidates" mode', () => {
        const emitSpy = jest.spyOn(component.listSelected, 'emit');

        component.selectList(list, ListSelectionMode.ChangeListAndCandidates);

        expect(emitSpy).toHaveBeenCalledWith(list);
    });

    it('should update chosenList when listIdentification value changes', () => {
        component.selectList(list);
        expect(component.selectedList()).toEqual(list);

        component.selectList(component.electionInformation().emptyList);
        expect(component.selectedList()).toEqual(component.electionInformation().emptyList);
    });

    it('should open the selection mode modal first for proportional elections with available spots', fakeAsync(() => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const selectedList = electionInformation.lists[0] as List;
        electionInformation.election.typeOfElection = 1;
        electionInformation.election.numberOfMandates = 3;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.detectChanges();
        component
            .chosenListFormGroup()
            .controls.listIdentification.setValue(selectedList.listIdentification);
        expect(component.selectedList()).toEqual(selectedList);

        const selectionModeModalRef = {
            componentInstance: {},
            result: Promise.resolve(ListSelectionMode.ChangeListOnly),
        };
        const listModalRef = {
            componentInstance: {},
            result: new Promise(() => undefined),
        };

        modalService.open.mockReturnValueOnce(selectionModeModalRef as never);
        modalService.open.mockReturnValueOnce(listModalRef as never);

        component.openListSelectionModal();
        tick();

        expect(modalService.open.mock.calls[0]).toEqual([
            ModalListSelectionModeComponent,
            {
                centered: true,
                size: 'md',
            },
        ]);
        expect(modalService.open.mock.calls[1][0]).toBe(ModalListComponent);
    }));

    it('should open the list modal directly on first list selection', () => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        electionInformation.election.typeOfElection = 2;
        electionInformation.election.numberOfMandates = 3;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.componentRef.setInput(
            'chosenListFormGroup',
            new FormGroup({
                listIdentification: new FormControl('', { nonNullable: true }),
            }),
        );
        fixture.detectChanges();

        const listModalRef = {
            componentInstance: {},
            result: Promise.reject('dismissed'),
        };

        modalService.open.mockReturnValue(listModalRef as never);

        component.openListSelectionModal();

        expect(modalService.open).toHaveBeenCalledTimes(1);
        expect(modalService.open.mock.calls[0][0]).toBe(ModalListComponent);
    });

    it('should open the selection mode modal for a majoritarian election with a selected list', fakeAsync(() => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const selectedList = electionInformation.lists[0] as List;
        electionInformation.election.typeOfElection = 2;
        electionInformation.election.numberOfMandates = 3;
        electionInformation.election.minimalCandidateSelectionInList = 0;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.detectChanges();
        component
            .chosenListFormGroup()
            .controls.listIdentification.setValue(selectedList.listIdentification);

        const selectionModeModalRef = {
            componentInstance: {},
            result: new Promise(() => undefined),
        };
        modalService.open.mockReturnValueOnce(selectionModeModalRef as never);

        component.openListSelectionModal();
        tick();

        expect(modalService.open.mock.calls[0][0]).toBe(ModalListSelectionModeComponent);
    }));

    it('should not allow assigning empty positions for a majoritarian election with free positions', fakeAsync(() => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const selectedList = electionInformation.lists[0] as List;
        electionInformation.election.typeOfElection = 2;
        electionInformation.election.numberOfMandates = 3;
        electionInformation.election.minimalCandidateSelectionInList = 0;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.detectChanges();
        component
            .chosenListFormGroup()
            .controls.listIdentification.setValue(selectedList.listIdentification);

        const selectionModeModalRef = {
            componentInstance: {} as { canAssignEmptyPositions?: boolean },
            result: new Promise(() => undefined),
        };
        modalService.open.mockReturnValueOnce(selectionModeModalRef as never);

        component.openListSelectionModal();
        tick();

        expect(selectionModeModalRef.componentInstance.canAssignEmptyPositions).toBe(false);
    }));

    it('should open the list modal directly when minimalCandidateSelectionInList > 0 and no candidates selected', async () => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const selectedList = electionInformation.lists[0] as List;
        electionInformation.election.typeOfElection = 1;
        electionInformation.election.numberOfMandates = 3;
        electionInformation.election.minimalCandidateSelectionInList = 1;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 0);
        fixture.detectChanges();
        component
            .chosenListFormGroup()
            .controls.listIdentification.setValue(selectedList.listIdentification);

        const listModalRef = {
            componentInstance: {},
            result: Promise.reject('dismissed'),
        };

        modalService.open.mockReturnValue(listModalRef as never);

        component.openListSelectionModal();
        await fixture.whenStable();

        expect(modalService.open).toHaveBeenCalledTimes(1);
        expect(modalService.open.mock.calls[0][0]).toBe(ModalListComponent);
    });

    it('should apply the new list without the confirm modal when the empty list is selected and no position is filled', async () => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const newList = electionInformation.lists[0] as List;
        electionInformation.election.minimalCandidateSelectionInList = 1;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 0);
        fixture.detectChanges();
        component.selectList(electionInformation.emptyList);

        const listModalRef = {
            componentInstance: {},
            result: Promise.resolve(newList),
        };
        modalService.open.mockReturnValue(listModalRef as never);
        const selectListSpy = jest.spyOn(component, 'selectList');

        component.openListSelectionModal();
        await fixture.whenStable();

        expect(modalService.open).toHaveBeenCalledTimes(1);
        expect(selectListSpy).toHaveBeenCalledWith(newList, undefined);
    });

    it('should open the selection mode modal when minimalCandidateSelectionInList > 0 and candidates are selected', async () => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const selectedList = electionInformation.lists[0] as List;
        electionInformation.election.typeOfElection = 1;
        electionInformation.election.numberOfMandates = 3;
        electionInformation.election.minimalCandidateSelectionInList = 1;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
        fixture.detectChanges();
        component
            .chosenListFormGroup()
            .controls.listIdentification.setValue(selectedList.listIdentification);

        const selectionModeModalRef = {
            componentInstance: {},
            result: Promise.resolve(ListSelectionMode.ChangeListOnly),
        };
        const listModalRef = {
            componentInstance: {},
            result: Promise.reject('dismissed'),
        };

        modalService.open.mockReturnValueOnce(selectionModeModalRef as never);
        modalService.open.mockReturnValueOnce(listModalRef as never);

        component.openListSelectionModal();
        await fixture.whenStable();

        expect(modalService.open.mock.calls[0]).toEqual([
            ModalListSelectionModeComponent,
            {
                centered: true,
                size: 'md',
            },
        ]);
    });

    it('should open the selection mode modal when minimalCandidateSelectionInList = 0 and no candidates selected', async () => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        const selectedList = electionInformation.lists[0] as List;
        electionInformation.election.typeOfElection = 1;
        electionInformation.election.numberOfMandates = 3;
        electionInformation.election.minimalCandidateSelectionInList = 0;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 0);
        fixture.detectChanges();
        component
            .chosenListFormGroup()
            .controls.listIdentification.setValue(selectedList.listIdentification);

        const selectionModeModalRef = {
            componentInstance: {},
            result: Promise.resolve(ListSelectionMode.ChangeListOnly),
        };
        const listModalRef = {
            componentInstance: {},
            result: Promise.reject('dismissed'),
        };

        modalService.open.mockReturnValueOnce(selectionModeModalRef as never);
        modalService.open.mockReturnValueOnce(listModalRef as never);

        component.openListSelectionModal();
        await fixture.whenStable();

        expect(modalService.open.mock.calls[0]).toEqual([
            ModalListSelectionModeComponent,
            {
                centered: true,
                size: 'md',
            },
        ]);
    });

    describe('list selection mode variant', () => {
        function setupProportionalWithSelectedList(
            numberOfMandates: number,
            filledPositionCount: number,
        ): { newList: List } {
            const electionInformation = MockElectionInformation({ hasLists: true });
            const selectedList = electionInformation.lists[0] as List;
            const newList = electionInformation.lists[1] as List;
            electionInformation.election.typeOfElection = 1;
            electionInformation.election.numberOfMandates = numberOfMandates;
            electionInformation.election.minimalCandidateSelectionInList = 0;

            fixture.componentRef.setInput('electionInformation', electionInformation);
            fixture.componentRef.setInput('filledPositionCount', filledPositionCount);
            fixture.detectChanges();
            component
                .chosenListFormGroup()
                .controls.listIdentification.setValue(selectedList.listIdentification);

            return { newList };
        }

        it('should mark empty positions as available when not all mandates are filled', fakeAsync(() => {
            setupProportionalWithSelectedList(3, 1);

            const selectionModeModalRef = {
                componentInstance: {} as { canAssignEmptyPositions?: boolean },
                result: new Promise(() => undefined),
            };
            modalService.open.mockReturnValueOnce(selectionModeModalRef as never);

            component.openListSelectionModal();
            tick();

            expect(selectionModeModalRef.componentInstance.canAssignEmptyPositions).toBe(true);
        }));

        it('should mark no empty positions when all mandates are filled', fakeAsync(() => {
            setupProportionalWithSelectedList(1, 1);

            const selectionModeModalRef = {
                componentInstance: {} as { canAssignEmptyPositions?: boolean },
                result: new Promise(() => undefined),
            };
            modalService.open.mockReturnValueOnce(selectionModeModalRef as never);

            component.openListSelectionModal();
            tick();

            expect(selectionModeModalRef.componentInstance.canAssignEmptyPositions).toBe(false);
        }));

        it('should skip the confirm modal and select the list directly for ChangeListOnly', fakeAsync(() => {
            const { newList } = setupProportionalWithSelectedList(3, 1);

            const selectionModeModalRef = {
                componentInstance: {},
                result: Promise.resolve(ListSelectionMode.ChangeListOnly),
            };
            const listModalRef = {
                componentInstance: {},
                result: Promise.resolve(newList),
            };
            modalService.open.mockReturnValueOnce(selectionModeModalRef as never);
            modalService.open.mockReturnValueOnce(listModalRef as never);
            const selectListSpy = jest.spyOn(component, 'selectList');

            component.openListSelectionModal();
            tick();

            expect(modalService.open).toHaveBeenCalledTimes(2);
            expect(selectListSpy).toHaveBeenCalledWith(newList, ListSelectionMode.ChangeListOnly);
        }));

        it('should open the confirm modal for ChangeListAndCandidates', fakeAsync(() => {
            const { newList } = setupProportionalWithSelectedList(3, 1);

            const selectionModeModalRef = {
                componentInstance: {},
                result: Promise.resolve(ListSelectionMode.ChangeListAndCandidates),
            };
            const listModalRef = {
                componentInstance: {},
                result: Promise.resolve(newList),
            };
            const confirmModalRef = {
                componentInstance: {},
                result: new Promise(() => undefined),
            };
            modalService.open.mockReturnValueOnce(selectionModeModalRef as never);
            modalService.open.mockReturnValueOnce(listModalRef as never);
            modalService.open.mockReturnValueOnce(confirmModalRef as never);

            component.openListSelectionModal();
            tick();

            expect(modalService.open).toHaveBeenCalledTimes(3);
            expect(modalService.open.mock.calls[2][0]).toBe(ModalListChangeConfirmComponent);
        }));

        it('should skip the confirm modal for ChangeListAndCandidates when no position is filled', fakeAsync(() => {
            const { newList } = setupProportionalWithSelectedList(3, 0);

            const selectionModeModalRef = {
                componentInstance: {},
                result: Promise.resolve(ListSelectionMode.ChangeListAndCandidates),
            };
            const listModalRef = {
                componentInstance: {},
                result: Promise.resolve(newList),
            };
            modalService.open.mockReturnValueOnce(selectionModeModalRef as never);
            modalService.open.mockReturnValueOnce(listModalRef as never);
            const selectListSpy = jest.spyOn(component, 'selectList');

            component.openListSelectionModal();
            tick();

            expect(modalService.open).toHaveBeenCalledTimes(2);
            expect(selectListSpy).toHaveBeenCalledWith(
                newList,
                ListSelectionMode.ChangeListAndCandidates,
            );
        }));
    });

    describe('live region announcement', () => {
        it('should announce that empty positions were assigned for ChangeListOnly', () => {
            const translateService = TestBed.inject(TranslateService);
            const instantSpy = jest.spyOn(translateService, 'instant');

            component.selectList(list, ListSelectionMode.ChangeListOnly);

            expect(instantSpy).toHaveBeenCalledWith(
                'listandcandidates.liveregion.listchanged.emptypositionsassigned',
                expect.anything(),
            );
        });

        it('should announce that candidates were adapted for ChangeListAndCandidates', () => {
            const translateService = TestBed.inject(TranslateService);
            const instantSpy = jest.spyOn(translateService, 'instant');

            component.selectList(list, ListSelectionMode.ChangeListAndCandidates);

            expect(instantSpy).toHaveBeenCalledWith(
                'listandcandidates.liveregion.listchanged.candidatesadapted',
                expect.anything(),
            );
        });
    });
});
