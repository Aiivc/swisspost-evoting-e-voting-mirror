/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { DestroyRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
	MockCandidate,
	MockElectionInformation,
	mockTranslateText,
	RandomItem,
} from '@vp/shared-util-testing';
import { ClearableInputComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	CandidatePosition,
	Eligibility,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ModalCandidateSelectorComponent } from '../modal-candidate-selector/modal-candidate-selector.component';
import { ModalCandidateComponent } from './modal-candidate.component';

describe('ModalCandidateComponent', () => {
	let component: ModalCandidateComponent;
	let fixture: ComponentFixture<ModalCandidateComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [ModalCandidateComponent],
			providers: [MockProvider(DestroyRef), MockProvider(NgbActiveModal)],
		})
			.overrideComponent(ModalCandidateComponent, {
				set: {
					imports: [
						CommonModule,
						ReactiveFormsModule,
						FormsModule,
						MockComponent(ClearableInputComponent),
						MockComponent(IconComponent),
						MockComponent(ModalCandidateSelectorComponent),
						MockPipe(TranslatePipe, (value: string) => value),
						MockPipe(TranslateTextPipe, mockTranslateText),
					],
					providers: [
						MockProvider(TranslateTextPipe, { transform: mockTranslateText }),
					],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ModalCandidateComponent);
		component = fixture.componentInstance;

		component.electionInformation = MockElectionInformation({ hasLists: true });
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should sort candidates based on eligibility', () => {
		const candidateWithImplicitEligibility = MockCandidate({
			eligibility: Eligibility.IMPLICIT,
		});
		const candidateWithExplicitEligibility = MockCandidate({
			eligibility: Eligibility.EXPLICIT,
		});

		component.electionInformation.candidates = [
			candidateWithExplicitEligibility,
			candidateWithImplicitEligibility,
		];

		// Call ngAfterContentInit which sorts the candidates
		component.ngAfterContentInit();

		expect((component as any).sortedCandidates).toEqual([
			candidateWithImplicitEligibility,
			candidateWithExplicitEligibility,
		]);
	});

	it('should expose search result properties', () => {
		component.filters.controls.displayCandidateLine1.setValue('Alice');
		component.filteredCandidates.set(component.electionInformation.candidates);

		expect(component.searchResultsProperties).toEqual({
			resultCount: component.electionInformation.candidates.length,
			candidateCount: component.electionInformation.candidates.length,
			searchTerm: 'Alice',
		});
	});

	describe('filters', () => {
		let johnDoe: Candidate;
		let janeSmith: Candidate;
		let randomList: List;

		beforeEach(() => {
			johnDoe = MockCandidate({ displayCandidateLine1: 'John Doe' });
			janeSmith = MockCandidate({ displayCandidateLine1: 'Jane Smith' });
			component.electionInformation.candidates = [johnDoe, janeSmith];

			randomList = RandomItem(component.electionInformation.lists as List[]);
			randomList.candidatePositions = [
				{
					candidateIdentification: janeSmith.candidateIdentification,
				} as CandidatePosition,
			];

			component.ngAfterContentInit();
			(component as any).sortedCandidates = [johnDoe, janeSmith];
		});

		it('should filter candidates based on name search', () => {
			component.filters.controls.displayCandidateLine1.setValue('john');

			expect(component.filteredCandidates()).toEqual([johnDoe]);
		});

		it('should filter candidates based on chosenCandidatesOnly', () => {
			component.accumulationByCandidate.set(new Map([[johnDoe, 1]]));

			component.filters.controls.chosenCandidatesOnly.setValue(true);
			expect(component.filteredCandidates()).toEqual([johnDoe]);

			component.filters.controls.chosenCandidatesOnly.setValue(false);
			expect(component.filteredCandidates()).toEqual([johnDoe, janeSmith]);
		});

		it('should filter candidates by list identification', () => {
			component.filters.controls.listIdentification.setValue(
				randomList.listIdentification,
			);

			expect(component.filteredCandidates()).toEqual([janeSmith]);
		});
	});
});
