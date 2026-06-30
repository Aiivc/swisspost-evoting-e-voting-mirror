/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import { DestroyRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, FormGroup } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import {
	MockElectionInformation,
	mockTranslateText,
	RandomItem,
} from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { List, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ChooseFormService } from '../choose-form.service';
import { ChooseElectionListComponent } from './choose-election-list.component';

const MockChooseFormService = {
	createChosenListFormGroup: jest.fn().mockImplementation(
		(electionInformation) =>
			new FormGroup({
				listIdentification: new FormControl(
					electionInformation.emptyList.listIdentification,
					{ nonNullable: true },
				),
			}),
	),
};

describe('ChooseElectionListComponent', () => {
	let component: ChooseElectionListComponent;
	let fixture: ComponentFixture<ChooseElectionListComponent>;
	let list: List;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [ChooseElectionListComponent],
			providers: [MockProvider(DestroyRef)],
		})
			.overrideComponent(ChooseElectionListComponent, {
				set: {
					imports: [
						NgClass,
						MockComponent(AnswerComponent),
						MockPipe(TranslateTextPipe, mockTranslateText),
						MockPipe(TranslatePipe, (value: string) => value),
					],
					providers: [MockProvider(ChooseFormService, MockChooseFormService)],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ChooseElectionListComponent);
		component = fixture.componentInstance;

		const electionInformation = MockElectionInformation({ hasLists: true });
		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput('filledPositionCount', 1);
		list = RandomItem(electionInformation.lists);

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should set listIdentification when selectList is called', () => {
		component.selectList(list);

		expect(
			component.chosenListFormGroup.controls.listIdentification.value,
		).toBe(list.listIdentification);
	});

	it('should reset chosenListAnswer when unselectList is called', () => {
		component.selectList(list);
		component.unselectList();

		expect(
			component.chosenListFormGroup.controls.listIdentification.value,
		).toBe(component.electionInformation().emptyList.listIdentification);
	});

	it('should update chosenList when listIdentification value changes', () => {
		component.chosenListFormGroup.controls.listIdentification.setValue(
			list.listIdentification,
		);
		expect(component.chosenList).toEqual(list);

		component.chosenListFormGroup.controls.listIdentification.setValue(
			component.electionInformation().emptyList.listIdentification,
		);
		expect(component.chosenList).toBeUndefined();
	});
});
