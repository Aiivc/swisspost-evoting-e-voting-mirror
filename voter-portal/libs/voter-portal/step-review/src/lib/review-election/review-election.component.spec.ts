/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
	AfterContentInit,
	Component,
	ContentChildren,
	EventEmitter,
	Input,
	Output,
	QueryList,
	signal,
	TemplateRef,
} from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { Store } from '@ngrx/store';
import {
	MockElectionInformation,
	MockElectionInformationAnswers,
	MockEmptyPosition,
	MockTranslateServiceProvider,
	RandomString,
} from '@vp/shared-util-testing';
import {
	AnswerCandidateComponent,
	AnswerListComponent,
} from '@vp/voter-portal-ui-components';
import {
	ElectionInformation,
	ElectionInformationAnswers,
	EmptyPosition,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockProvider } from 'ng-mocks';
import { ReviewElectionComponent } from './review-election.component';

@Component({
	selector: 'vp-accordion-election',
	template: `
		@for (t of templates(); track $index) {
			<ng-container *ngTemplateOutlet="t; context: { emptyPosition, item: emptyPosition }" />
		}
	`,
	imports: [NgTemplateOutlet],
})
class MockAccordionElectionComponent implements AfterContentInit {
	@ContentChildren(TemplateRef) private readonly templateQueryList!: QueryList<
		TemplateRef<any>
	>;
	readonly templates = signal<TemplateRef<any>[]>([]);
	readonly emptyPosition = MockEmptyPosition();

	@Input() electionInformation?: ElectionInformation;
	@Input() candidateSortEnabled?: boolean;
	@Input() selectedCandidatesCount?: number;
	@Input() sortedEmptyPositions?: EmptyPosition[];
	@Input() collapsed?: boolean;
	@Input() disabled?: boolean;
	@Output() candidateSortChanged = new EventEmitter<string>();

	ngAfterContentInit() {
		this.templates.set(this.templateQueryList.toArray());
	}
}

describe('ReviewElectionComponent', () => {
	let component: ReviewElectionComponent;
	let fixture: ComponentFixture<ReviewElectionComponent>;
	let electionInformationAnswers: ElectionInformationAnswers;
	let store: Store;

	beforeEach(async () => {
		electionInformationAnswers = MockElectionInformationAnswers();
		store = {
			selectSignal: jest
				.fn()
				.mockReturnValue(signal(electionInformationAnswers)),
		} as unknown as Store;

		await TestBed.configureTestingModule({
			imports: [ReviewElectionComponent],
			providers: [MockProvider(Store, store), MockTranslateServiceProvider({})],
		})
			.overrideComponent(ReviewElectionComponent, {
				set: {
					imports: [
						MockAccordionElectionComponent,
						MockComponent(AnswerListComponent),
						MockComponent(AnswerCandidateComponent),
					],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ReviewElectionComponent);
		component = fixture.componentInstance;

		fixture.componentRef.setInput(
			'electionGroupIdentification',
			RandomString(),
		);
		fixture.componentRef.setInput(
			'electionInformation',
			MockElectionInformation(),
		);
		fixture.componentRef.setInput('hasAbstained', false);

		fixture.detectChanges();
	});

	it('should get the electionInformationAnswers form the store', () => {
		expect(store.selectSignal).toHaveBeenCalledTimes(1);
		expect(component.electionInformationAnswers).toEqual(
			electionInformationAnswers,
		);
	});

	it('should render an election accordion with the correct inputs', () => {
		const electionAccordion = fixture.debugElement.query(
			By.css('vp-accordion-election'),
		);
		expect(electionAccordion).toBeTruthy();
		expect(electionAccordion.componentInstance.electionInformation).toEqual(
			component.electionInformation(),
		);
		expect(electionAccordion.componentInstance.candidateSortEnabled).toBe(true);
		expect(electionAccordion.componentInstance.selectedCandidatesCount).toBe(
			component.selectedCandidatesCount,
		);
		expect(electionAccordion.componentInstance.sortedEmptyPositions).toEqual(
			component.sortedEmptyPositions(),
		);
		expect(electionAccordion.componentInstance.collapsed).toBe(false);
		expect(electionAccordion.componentInstance.disabled).toBe(false);
	});

	it('should disable and collapse the accordion when abstained', () => {
		fixture.componentRef.setInput('hasAbstained', true);
		fixture.detectChanges();

		const electionAccordion = fixture.debugElement.query(
			By.css('vp-accordion-election'),
		);
		expect(electionAccordion.componentInstance.collapsed).toBe(true);
		expect(electionAccordion.componentInstance.disabled).toBe(true);
	});

	it('should pass expected inputs to the list component', () => {
		const listChoice = fixture.debugElement.query(By.css('vp-answer-list'));
		expect(listChoice).toBeTruthy();
		expect(listChoice.componentInstance.electionInformation).toEqual(
			component.electionInformation(),
		);
		expect(listChoice.componentInstance.electionInformationAnswers).toEqual(
			electionInformationAnswers,
		);
	});

	it('should pass expected inputs to the candidate component', () => {
		const { emptyPosition } = fixture.debugElement.query(
			By.css('vp-accordion-election'),
		).componentInstance;
		const candidateChoice = fixture.debugElement.query(
			By.css('vp-answer-candidate'),
		);
		expect(candidateChoice).toBeTruthy();
		expect(candidateChoice.componentInstance.electionInformation).toEqual(
			component.electionInformation(),
		);
		expect(
			candidateChoice.componentInstance.electionInformationAnswers,
		).toEqual(electionInformationAnswers);
		expect(candidateChoice.componentInstance.emptyPosition).toEqual(
			emptyPosition,
		);
	});
});
