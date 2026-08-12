/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import { DestroyRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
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

    it('should not emit listSelected for "assign empty votes" mode', () => {
        const emitSpy = jest.spyOn(component.listSelected, 'emit');

        component.selectList(list, ListSelectionMode.AssignEmptyVotes);

        expect(emitSpy).not.toHaveBeenCalled();
    });

    it('should emit listSelected for "change list" mode', () => {
        const emitSpy = jest.spyOn(component.listSelected, 'emit');

        component.selectList(list, ListSelectionMode.ChangeList);

        expect(emitSpy).toHaveBeenCalledWith(list);
    });

    it('should update chosenList when listIdentification value changes', () => {
        component.selectList(list);
        expect(component.chosenList()).toEqual(list);

        component.selectList(component.electionInformation().emptyList);
        expect(component.chosenList()).toEqual(component.electionInformation().emptyList);
    });

    it('should open the selection mode modal first for proportional elections with available spots', async () => {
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
        expect(component.chosenList()).toEqual(selectedList);

        const selectionModeModalRef = {
            componentInstance: {},
            result: Promise.resolve(ListSelectionMode.AssignEmptyVotes),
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
        expect(modalService.open.mock.calls[1][0]).toBe(ModalListComponent);
    });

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

    it('should open the list modal directly when the election is not proportional', () => {
        const listModalRef = {
            componentInstance: {},
            result: Promise.reject('dismissed'),
        };

        modalService.open.mockReturnValue(listModalRef as never);

        component.openListSelectionModal();

        expect(modalService.open).toHaveBeenCalledTimes(1);
        expect(modalService.open.mock.calls[0][0]).toBe(ModalListComponent);
    });

    it('should open the list modal directly when all proportional seats are already filled', () => {
        const electionInformation = MockElectionInformation({ hasLists: true });
        electionInformation.election.typeOfElection = 2;
        electionInformation.election.numberOfMandates = 1;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('filledPositionCount', 1);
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
            result: Promise.resolve(ListSelectionMode.AssignEmptyVotes),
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
            result: Promise.resolve(ListSelectionMode.AssignEmptyVotes),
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
});
