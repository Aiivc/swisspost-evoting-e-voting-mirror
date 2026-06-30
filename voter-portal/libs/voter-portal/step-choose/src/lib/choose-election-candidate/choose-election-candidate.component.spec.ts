/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ComponentFixture,
	fakeAsync,
	TestBed,
	tick,
} from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ChooseElectionCandidateComponent } from './choose-election-candidate.component';

describe('ChooseElectionCandidateComponent', () => {
	let component: ChooseElectionCandidateComponent;
	let fixture: ComponentFixture<ChooseElectionCandidateComponent>;
	let electionInformation: ElectionInformation;
	let candidate: Candidate;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [ChooseElectionCandidateComponent],
		})
			.overrideComponent(ChooseElectionCandidateComponent, {
				set: {
					imports: [
						MockComponent(AnswerComponent),
						MockPipe(TranslateTextPipe, () => 'translated'),
						MockComponent(IconComponent),
						MockPipe(TranslatePipe, (value: string) => value),
					],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ChooseElectionCandidateComponent);
		component = fixture.componentInstance;

		candidate = {
			candidateIdentification: 'candidate-1',
			displayCandidateLine1: { DE: 'Alice' },
			displayCandidateLine2: { DE: 'Details' },
		} as Candidate;

		electionInformation = {
			election: {
				electionIdentification: 'election-1',
				numberOfMandates: 2,
				candidateAccumulation: 2,
			},
		} as ElectionInformation;

		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput('filledPositionCount', 1);
		fixture.componentRef.setInput('chosenCandidates', [candidate]);
		fixture.componentRef.setInput('candidate', candidate);
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should allow accumulation below mandate and accumulation limits', () => {
		expect(component.isAtMandateLimit()).toBe(false);
		expect(component.isAtAccumulationLimit()).toBe(false);
		expect(component.canAccumulateCandidate()).toBe(true);
		expect(component.disabledAccumulationFeedback()).toBeNull();
	});

	it('should block accumulation at mandate limit and expose mandate feedback', () => {
		fixture.componentRef.setInput(
			'filledPositionCount',
			electionInformation.election.numberOfMandates,
		);
		fixture.detectChanges();

		expect(component.isAtMandateLimit()).toBe(true);
		expect(component.canAccumulateCandidate()).toBe(false);
		expect(component.disabledAccumulationFeedback()).toEqual({
			id: 'election-1candidate-1-accumulation-disabled-feedback',
			text: 'listandcandidates.nomoreavailableseat.screenreader',
		});
	});

	it('should block accumulation at candidate accumulation limit and expose accumulation feedback', () => {
		fixture.componentRef.setInput('filledPositionCount', 0);
		fixture.componentRef.setInput('chosenCandidates', [candidate, candidate]);
		fixture.detectChanges();

		expect(component.isAtMandateLimit()).toBe(false);
		expect(component.isAtAccumulationLimit()).toBe(true);
		expect(component.canAccumulateCandidate()).toBe(false);
		expect(component.disabledAccumulationFeedback()).toEqual({
			id: 'election-1candidate-1-accumulation-disabled-feedback',
			text: 'listandcandidates.maxcumulreached.screenreader',
		});
	});

	it('should emit accumulated when clicking accumulate button', () => {
		const accumulatedSpy = jest.fn();
		component.accumulated.subscribe(accumulatedSpy);

		fixture.debugElement.query(By.css('.btn-accumulate')).nativeElement.click();

		expect(accumulatedSpy).toHaveBeenCalledTimes(1);
	});

	it('should emit deleted when clicking delete button', fakeAsync(() => {
		const deletedSpy = jest.fn();
		component.deleted.subscribe(deletedSpy);

		fixture.debugElement.query(By.css('.btn-delete')).nativeElement.click();

		tick(16); // flush requestAnimationFrame + Promise microtasks

		expect(deletedSpy).toHaveBeenCalledTimes(1);
	}));
});
