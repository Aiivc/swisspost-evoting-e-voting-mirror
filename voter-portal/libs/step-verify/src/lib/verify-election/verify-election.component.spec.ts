/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {By} from '@angular/platform-browser';
import {MockComponent, MockPipe, MockProvider} from 'ng-mocks';
import {SortByPipe, TranslateTextPipe} from '@vp/ui-pipes';
import {ElectionInformation, ElectionInformationAnswers,} from '@vp/util-types';
import {MockElectionInformation, MockElectionTexts, mockSortBy, RandomInt,} from '@vp/util-testing';
import {VerifyElectionComponent} from './verify-election.component';
import {ContestAccordionComponent, IconComponent} from '@vp/ui-components';
import {TranslateTestingModule} from 'ngx-translate-testing';
import {CandidateChoiceComponent} from '@vp/feature-candidate';
import {ListChoiceComponent} from '@vp/feature-list';
import {Store} from '@ngrx/store';
import {Signal, signal} from '@angular/core';

describe('VerifyElectionComponent', () => {
	let component: VerifyElectionComponent;
	let fixture: ComponentFixture<VerifyElectionComponent>;

	const electionInformation: ElectionInformation = MockElectionInformation({
		hasLists: true,
	});
	const electionInformationAnswers: ElectionInformationAnswers = {
		electionIdentification: electionInformation.election.electionIdentification,
		chosenCandidates: electionInformation.emptyList.emptyPositions.map(() => ({
			candidateIdentification: null,
		})),
		emptyListIds: {
			listIdentification: electionInformation.emptyList.listIdentification,
			emptyPositionIds: electionInformation.emptyList.emptyPositions.map(
				(emptyPosition) => ({
					emptyPositionIdentification:
					emptyPosition.emptyPositionIdentification,
				}),
			),
		},
	} as ElectionInformationAnswers;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				VerifyElectionComponent,
				MockComponent(ListChoiceComponent),
				MockComponent(CandidateChoiceComponent),
				MockComponent(ContestAccordionComponent),
				MockComponent(IconComponent),
				MockPipe(TranslateTextPipe),
				MockPipe(SortByPipe, mockSortBy),
			],
			imports: [TranslateTestingModule.withTranslations({})],
			providers: [
				MockProvider(Store, {
					selectSignal: <K>() =>
						signal(<K>electionInformationAnswers) as Signal<K>,
				}),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(VerifyElectionComponent);
		component = fixture.componentInstance;

		component.electionGroupIdentification =
			MockElectionTexts().electionGroupIdentification;
		component.electionInformation = electionInformation;

		fixture.detectChanges();
	});

	function getVerifyList() {
		return fixture.debugElement.query(By.directive(ListChoiceComponent));
	}

	function getVerifyCandidates() {
		return fixture.debugElement.queryAll(
			By.directive(CandidateChoiceComponent),
		);
	}

	it('should render a ListChoiceComponent when there is lists for the election', () => {
		expect(getVerifyList()).toBeTruthy();
	});

	it('should pass the correct inputs to the ListChoiceComponent', () => {
		const list = getVerifyList();
		expect(list.componentInstance.headingLevel).toEqual(4);
		expect(list.componentInstance.electionInformation).toEqual(
			component.electionInformation,
		);
		expect(list.componentInstance.electionInformationAnswers).toEqual(
			component.electionInformationAnswers,
		);
	});

	it('should not render a ListChoiceComponent when there is not lists for the election', () => {
		component.electionInformation.lists = [];

		fixture.detectChanges();

		expect(getVerifyList()).toBeNull();
	});

	it('should render a CandidateChoiceComponent for each position', () => {
		expect(getVerifyCandidates().length).toBe(
			component.electionInformation.emptyList.emptyPositions.length,
		);
	});

	it('should pass the correct inputs to the CandidateChoiceComponent', () => {
		const emptyPositionIndex = RandomInt(
			component.electionInformation.emptyList.emptyPositions.length,
		);
		const emptyPosition =
			component.electionInformation.emptyList.emptyPositions[
				emptyPositionIndex
				];
		const candidateComponent = getVerifyCandidates().at(emptyPositionIndex);

		expect(candidateComponent?.componentInstance.emptyPosition).toEqual(
			emptyPosition,
		);
		expect(candidateComponent?.componentInstance.electionInformation).toEqual(
			component.electionInformation,
		);
		expect(
			candidateComponent?.componentInstance.electionInformationAnswers,
		).toEqual(component.electionInformationAnswers);
	});
});
