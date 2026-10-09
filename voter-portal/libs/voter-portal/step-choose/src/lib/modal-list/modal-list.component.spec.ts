/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    MockElectionInformation,
    MockList,
    mockSortBy,
    mockTranslateText,
    RandomItem,
} from '@vp/shared-util-testing';
import { ClearableInputComponent, SelectionModalComponent } from '@vp/voter-portal-ui-components';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { List, SortByPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ModalListSelectorComponent } from '../modal-list-selector/modal-list-selector.component';
import { ModalListComponent } from './modal-list.component';

describe('ModalListComponent', () => {
    let component: ModalListComponent;
    let fixture: ComponentFixture<ModalListComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ModalListComponent],
            providers: [MockProvider(NgbActiveModal), MockProvider(ConfigurationService)],
        })
            .overrideComponent(ModalListComponent, {
                set: {
                    imports: [
                        CommonModule,
                        FormsModule,
                        MockComponent(SelectionModalComponent),
                        MockComponent(IconComponent),
                        MockComponent(ClearableInputComponent),
                        MockComponent(ModalListSelectorComponent),
                        MockPipe(TranslateTextPipe, mockTranslateText),
                        MockPipe(TranslatePipe),
                        MockPipe(SortByPipe, mockSortBy),
                    ],
                    providers: [MockProvider(TranslateTextPipe, { transform: mockTranslateText })],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ModalListComponent);
        component = fixture.componentInstance;

        const mockElectionInformation = MockElectionInformation({ hasLists: true });
        const currentList = RandomItem(mockElectionInformation.lists as List[]);
        Object.assign(component, {
            electionInformation: mockElectionInformation,
            currentList,
        });
        component.newList = currentList;

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should display all lists when no search term is provided', () => {
        component.searchTerm.set('');

        expect(component.filteredLists().length).toEqual(
            component.electionInformation.lists.length,
        );
    });

    it('should filter lists based on displayListLine1', () => {
        const newList: List = MockList();
        newList.displayListLine1 = {
            DE: 'Partei 01',
            FR: 'Partei 01',
            IT: 'Partei 01',
            RM: 'Partei 01',
        };
        component.electionInformation.lists = [...component.electionInformation.lists, newList];

        component.searchTerm.set('Partei 01');

        fixture.detectChanges();

        expect(component.filteredLists().length).toEqual(1);
    });

    it('should filter lists ignoring accents and diacritics', () => {
        const newList: List = MockList();
        newList.displayListLine1 = {
            DE: 'Grüne Søren',
            FR: 'Grüne Søren',
            IT: 'Grüne Søren',
            RM: 'Grüne Søren',
        };
        component.electionInformation.lists = [newList];

        component.searchTerm.set('Grune Soren');

        fixture.detectChanges();

        expect(component.filteredLists().length).toEqual(1);
    });

    it('should hide the list unions filter when no list unions exist', () => {
        Object.assign(component, {
            electionInformation: {
                ...component.electionInformation,
                listUnions: [],
            },
        });
        fixture.detectChanges();

        expect(fixture.debugElement.query(By.css('#list-search--show-connections'))).toBeNull();
    });

    it('should show the list unions filter when list unions exist', () => {
        Object.assign(component, {
            electionInformation: {
                ...component.electionInformation,
                listUnions: [
                    {
                        listUnionIdentification: 'union-1',
                        listUnionDescription: {
                            DE: 'Union',
                            FR: 'Union',
                            IT: 'Union',
                            RM: 'Union',
                        },
                        listUnionType: 1,
                        referencedList: [],
                    },
                ],
            },
        });
        fixture.detectChanges();

        expect(fixture.debugElement.query(By.css('#list-search--show-connections'))).toBeTruthy();
    });

    describe('closeModal', () => {
        it('should dismiss modal when newList has not changed', () => {
            const activeModal = TestBed.inject(NgbActiveModal);
            jest.spyOn(activeModal, 'dismiss');
            component.newList = component.currentList;

            component.closeModal();

            expect(activeModal.dismiss).toHaveBeenCalled();
        });

        it('should close modal with the new list when it differs from the previously selected list', () => {
            const activeModal = TestBed.inject(NgbActiveModal);
            jest.spyOn(activeModal, 'close');
            const newList: List = MockList();
            component.newList = newList;

            component.closeModal();

            expect(activeModal.close).toHaveBeenCalledWith(newList);
        });

        it('should close modal with undefined when newList is cleared', () => {
            const activeModal = TestBed.inject(NgbActiveModal);
            jest.spyOn(activeModal, 'close');
            component.newList = undefined;

            component.closeModal();

            expect(activeModal.close).toHaveBeenCalledWith(undefined);
        });
    });
});
