/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import {
	AccordionComponent,
	DynamicHeadingComponent,
} from '@vp/shared-ui-components';
import {
	MockElectionInformation,
	mockSortBy,
	mockTranslateText,
	RandomInt,
} from '@vp/shared-util-testing';
import {
	ElectionInformation,
	SortByPipe,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { AccordionElectionComponent } from './accordion-election.component';

@Component({
	template: `
		<vp-accordion-election
			[electionInformation]="electionInformation"
			[filledPositionCount]="filledPositionCount"
			[candidateSortEnabled]="candidateSortEnabled"
			[selectedCandidatesCount]="selectedCandidatesCount"
			(candidateSortChanged)="onCandidateSortChanged($event)"
		>
			<ng-template #listTemplate>
				<span data-test="list-template"></span>
			</ng-template>
			<ng-template #positionTemplate let-emptyPosition="emptyPosition">
				<div data-test="candidate-template">
					{{ emptyPosition.emptyPositionIdentification }}
				</div>
			</ng-template>
		</vp-accordion-election>
	`,
	standalone: false,
})
class TestingHost {
	electionInformation: ElectionInformation = MockElectionInformation({
		hasLists: true,
	});
	filledPositionCount?: number;
	candidateSortEnabled = false;
	selectedCandidatesCount = 0;
	candidateSortChanged?: string;

	onCandidateSortChanged(mode: string): void {
		this.candidateSortChanged = mode;
	}
}

describe('AccordionElectionComponent', () => {
	let component: TestingHost;
	let fixture: ComponentFixture<TestingHost>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				TestingHost,
				AccordionElectionComponent,
				MockComponent(DynamicHeadingComponent),
				MockComponent(AccordionComponent),
				MockPipe(
					TranslatePipe,
					(key: string, params: { [key: string]: unknown }) =>
						`${key} ${params ? Object.values(params).join(' ') : ''}`,
				),
				MockPipe(TranslateTextPipe, mockTranslateText),
				MockPipe(SortByPipe, mockSortBy),
			],
			imports: [NgTemplateOutlet],
		}).compileComponents();

		fixture = TestBed.createComponent(TestingHost);
		component = fixture.componentInstance;

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should show the election description', () => {
		const heading: HTMLElement = fixture.debugElement.query(
			By.css('[data-test="title"]'),
		).nativeElement;
		const electionDescription =
			component.electionInformation.election.electionDescription.DE;
		expect(heading.textContent).toContain(electionDescription);
	});

	it('should show the filled position count when provided', () => {
		const numberOfMandates =
			component.electionInformation.election.numberOfMandates;
		component.filledPositionCount = RandomInt(numberOfMandates);

		fixture.detectChanges();

		const title: HTMLElement = fixture.debugElement.query(
			By.css('[data-test="title"]'),
		).nativeElement;
		expect(title.textContent).toContain(String(numberOfMandates));
		expect(title.textContent).toContain(String(component.filledPositionCount));
	});

	it('should render an ordered list of candidates', () => {
		const candidates = fixture.debugElement.queryAll(
			By.css('ol.candidates > li.candidate'),
		);
		expect(candidates.length).toBe(
			component.electionInformation.emptyList.emptyPositions.length,
		);
	});

	it('should not render a list when the election has none', () => {
		component.electionInformation.lists = [];

		fixture.detectChanges();

		const listTemplate = fixture.debugElement.query(
			By.css('[data-test="list-template"]'),
		);
		expect(listTemplate).toBeNull();
	});

	it('should render a list when the election has some', () => {
		component.electionInformation = MockElectionInformation({ hasLists: true });

		fixture.detectChanges();

		const listTemplate = fixture.debugElement.query(
			By.css('[data-test="list-template"]'),
		);
		expect(listTemplate).toBeTruthy();
	});

	it('should correctly display the candidate templates', () => {
		const emptyPositions =
			component.electionInformation.emptyList.emptyPositions;
		const positionTemplates = fixture.debugElement.queryAll(
			By.css('[data-test="candidate-template"]'),
		);

		expect(positionTemplates.length).toBe(emptyPositions.length);

		positionTemplates.forEach((candidate, i) => {
			const emptyPosition =
				component.electionInformation.emptyList.emptyPositions[i];
			expect(candidate.nativeElement.textContent).toContain(
				emptyPosition.emptyPositionIdentification,
			);
		});
	});

	it('should not render candidate sort buttons by default', () => {
		const candidateSortInputs = fixture.debugElement.queryAll(By.css('.btn-group .btn-check'));
		expect(candidateSortInputs.length).toBe(0);
	});

	it('should render candidate sort buttons when sorting is enabled', () => {
		component.candidateSortEnabled = true;
		component.selectedCandidatesCount = 2;

		fixture.detectChanges();

		const candidateSortInputs = fixture.debugElement.queryAll(By.css('.btn-group .btn-check'));
		expect(candidateSortInputs.length).toBe(3);
	});

	it('should emit selected sort mode', () => {
		component.candidateSortEnabled = true;
		component.selectedCandidatesCount = 2;

		fixture.detectChanges();

		const alphabeticalInput: HTMLInputElement = fixture.debugElement.queryAll(
			By.css('.btn-group .btn-check'),
		)[2].nativeElement;
		alphabeticalInput.click();

		expect(component.candidateSortChanged).toBe('alphabetical');
	});

	it('should check selection sort mode by default', () => {
		component.candidateSortEnabled = true;
		component.selectedCandidatesCount = 2;

		fixture.detectChanges();

		const candidateSortInputs: HTMLInputElement[] = fixture.debugElement
			.queryAll(By.css('.btn-group .btn-check'))
			.map((debugElement) => debugElement.nativeElement as HTMLInputElement);

		expect(candidateSortInputs[0].checked).toBe(true);
		expect(candidateSortInputs[1].checked).toBe(false);
		expect(candidateSortInputs[2].checked).toBe(false);
	});
});
