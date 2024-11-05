/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {signal} from "@angular/core";
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {TranslatePipe} from "@ngx-translate/core";
import {Store} from "@ngrx/store";
import {MockComponent, MockPipe, MockProvider} from "ng-mocks";
import {CandidateShortChoiceReturnCode, ElectionInformationAnswers} from "@vp/util-types";
import {TranslateTextPipe} from "@vp/ui-pipes";
import {MockCandidate, MockElectionInformation, mockTranslateText, RandomArray, RandomItem, RandomString} from "@vp/util-testing";
import {CandidateContainerComponent, CandidateTitleComponent} from "@vp/feature-candidate";
import {CandidateChoiceComponent} from './candidate-choice.component';

describe('CandidateChoiceComponent', () => {
	let component: CandidateChoiceComponent;
	let fixture: ComponentFixture<CandidateChoiceComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				CandidateChoiceComponent,
				MockComponent(CandidateContainerComponent),
				MockComponent(CandidateTitleComponent),
				MockPipe(TranslateTextPipe, mockTranslateText),
				MockPipe(TranslatePipe, value => value)
			],
			providers: [
				MockProvider(Store, {selectSignal: jest.fn().mockReturnValue(signal(undefined))} as unknown as Store),
			]
		}).compileComponents();

		fixture = TestBed.createComponent(CandidateChoiceComponent);
		component = fixture.componentInstance;

		const mockElectionInformation = MockElectionInformation();
		component.electionInformation = mockElectionInformation;
		component.emptyPosition = RandomItem(mockElectionInformation.emptyList.emptyPositions);

		fixture.detectChanges();
	});

	function setElectionInformationAnswers(value?: object) {
		component.electionInformationAnswers = {chosenCandidates: [], ...value} as unknown as ElectionInformationAnswers;
	}

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should set isPositionEmpty correctly', () => {
		expect(component.isPositionEmpty).toBeUndefined();

		setElectionInformationAnswers();
		expect(component.isPositionEmpty).toBe(true);

		component.writeInCandidate = RandomString();
		expect(component.isPositionEmpty).toBe(false);

		component.writeInCandidate = undefined;
		component.candidate = MockCandidate();
		expect(component.isPositionEmpty).toBe(false);
	});

	it('should initialize writeInCandidate in ngAfterContentInit', () => {
		const positionOnList = component.emptyPosition.positionOnList;
		const writeIns = RandomArray(i => `writeIn-${i}`, positionOnList, positionOnList);
		setElectionInformationAnswers({chosenWriteInCandidates: writeIns.map(writeIn => ({writeIn}))});

		component.ngAfterContentInit();

		expect(component.writeInCandidate).toEqual(writeIns[positionOnList - 1]);
		expect(component.candidate).toBeUndefined();
	});

	it('should initialize candidate in ngAfterContentInit', () => {
		const positionOnList = component.emptyPosition.positionOnList;
		const candidates = RandomArray(() => RandomItem(component.electionInformation.candidates), positionOnList, positionOnList);
		setElectionInformationAnswers({chosenCandidates: candidates.map(({candidateIdentification}) => ({candidateIdentification}))});

		component.ngAfterContentInit();

		expect(component.candidate).toEqual(candidates[positionOnList - 1]);
		expect(component.writeInCandidate).toBeUndefined();
		expect(component.isPositionEmpty).toBe(false);
	});

	it('should render render no title content when isAnswerUnknown is true', () => {
		component.candidate = MockCandidate();
		component.writeInCandidate = RandomString();

		fixture.detectChanges();

		const candidateTitleElement = fixture.nativeElement.querySelector('vp-candidate-title');
		expect(candidateTitleElement.textContent).toBe('');
	});

	describe('has answer', () => {
		beforeEach(() => {
			setElectionInformationAnswers();
		});

		it('should render candidate information when candidate is set', () => {
			const displayCandidateLine1 = RandomString();
			const displayCandidateLine4 = RandomString();
			component.candidate = MockCandidate({displayCandidateLine1, displayCandidateLine4});

			fixture.detectChanges();

			const candidateLine4Element = fixture.nativeElement.querySelector('p.text-black');
			expect(candidateLine4Element.textContent).toContain(displayCandidateLine4);

			const candidateTitleElement = fixture.nativeElement.querySelector('vp-candidate-title');
			expect(candidateTitleElement.textContent).toContain(displayCandidateLine1);
		});

		it('should render write-in candidate when available', () => {
			component.writeInCandidate = RandomString();

			fixture.detectChanges();

			const candidateTitleElement = fixture.nativeElement.querySelector('vp-candidate-title');
			expect(candidateTitleElement.textContent).toContain(component.writeInCandidate);
		});

		it('should render empty position text when no candidate or write-in candidate', () => {
			component.candidate = undefined;
			component.writeInCandidate = undefined;

			fixture.detectChanges();

			const candidateTitleElement = fixture.nativeElement.querySelector('vp-candidate-title');
			expect(candidateTitleElement.textContent).toContain(component.emptyPosition.emptyPositionText.DE);
		});
	});

	describe('short choice return code', () => {
		it('should set candidateShortChoiceReturnCode in ngAfterContentInit', () => {
			component.ngAfterContentInit();
			expect(component.candidateShortChoiceReturnCode).toBeDefined();
		});

		it('should render the shortChoiceReturnCode when it is available', () => {
			const shortChoiceReturnCode = RandomString(4, '0123456789');
			component.candidateShortChoiceReturnCode = signal({shortChoiceReturnCode} as CandidateShortChoiceReturnCode);

			fixture.detectChanges();

			const renderedCode = fixture.nativeElement.querySelector('.shortChoiceReturnCode');
			expect(renderedCode.textContent).toContain(shortChoiceReturnCode);
			expect(renderedCode.textContent).toContain('verify.main.yourchoicecode');
		});
	});
});
