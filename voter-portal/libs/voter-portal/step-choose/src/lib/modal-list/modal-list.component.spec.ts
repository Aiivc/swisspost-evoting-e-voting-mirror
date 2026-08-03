/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { DestroyRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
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
import { ClearableInputComponent } from '@vp/voter-portal-ui-components';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { EmptyListPosition } from '@vp/voter-portal-util-types';
import { List, SortByPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ModalListSelectorComponent } from '../modal-list-selector/modal-list-selector.component';
import { ModalListComponent } from './modal-list.component';

describe('ModalListComponent', () => {
	let component: ModalListComponent;
	let fixture: ComponentFixture<ModalListComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ModalListComponent,
				MockComponent(ClearableInputComponent),
				MockComponent(ModalListSelectorComponent),
				MockPipe(TranslateTextPipe, mockTranslateText),
				MockPipe(TranslatePipe),
				MockPipe(SortByPipe, mockSortBy),
			],
			imports: [FormsModule, ReactiveFormsModule, MockComponent(IconComponent)],
			providers: [
				MockProvider(DestroyRef),
				MockProvider(NgbActiveModal),
				MockProvider(ConfigurationService),
			],
		})
			.overrideComponent(ModalListComponent, {
				set: {
					providers: [
						MockProvider(TranslateTextPipe, { transform: mockTranslateText }),
					],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ModalListComponent);
		component = fixture.componentInstance;

		const mockElectionInformation = MockElectionInformation({ hasLists: true });
		component.lists = mockElectionInformation.lists;
		component.candidates = mockElectionInformation.candidates;
		component.emptyList = mockElectionInformation.emptyList;
		component.emptyListPosition = EmptyListPosition.Start;
		component.chosenList = RandomItem(mockElectionInformation.lists as List[]);

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should display all candidates when no search term is provided', () => {
		component.filter.controls.displayListLine1.setValue('');

		expect(component.filteredLists.length).toEqual(component.lists.length);
	});

	it('should filter candidates based on displayCandidateLine1', () => {
		const newList: List = MockList();
		newList.displayListLine1 = {
			DE: 'Partei 01',
			FR: 'Partei 01',
			IT: 'Partei 01',
			RM: 'Partei 01',
		};
		component.lists = [...component.lists, newList];

		component.filter.controls.displayListLine1.setValue('Partei 01');

		fixture.detectChanges();

		expect(component.filteredLists.length).toEqual(1);
	});

	it('should filter lists ignoring accents and diacritics', () => {
		const newList: List = MockList();
		newList.displayListLine1 = {
			DE: 'Grüne Søren',
			FR: 'Grüne Søren',
			IT: 'Grüne Søren',
			RM: 'Grüne Søren',
		};
		component.lists = [newList];

		component.filter.controls.displayListLine1.setValue('Grune Soren');

		fixture.detectChanges();

		expect(component.filteredLists.length).toEqual(1);
	});

	describe('closeModal', () => {
		it('should dismiss modal when chosenList has not changed', () => {
			const activeModal = TestBed.inject(NgbActiveModal);
			jest.spyOn(activeModal, 'dismiss');

			component.closeModal();

			expect(activeModal.dismiss).toHaveBeenCalled();
		});

		it('should close modal with the new chosenList when it differs from the previously selected list', () => {
			const activeModal = TestBed.inject(NgbActiveModal);
			jest.spyOn(activeModal, 'close');
			const newList: List = MockList();
			component.chosenList = newList;

			component.closeModal();

			expect(activeModal.close).toHaveBeenCalledWith(newList);
		});

		it('should close modal with undefined when chosenList is cleared', () => {
			const activeModal = TestBed.inject(NgbActiveModal);
			jest.spyOn(activeModal, 'close');
			component.chosenList = undefined;

			component.closeModal();

			expect(activeModal.close).toHaveBeenCalledWith(undefined);
		});
	});
});
