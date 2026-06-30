/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ComponentFixture,
	TestBed,
	fakeAsync,
	flushMicrotasks,
} from '@angular/core/testing';
import { FormBuilder, FormsModule, NgModel } from '@angular/forms';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
	MockElectionInformation,
	MockStoreProvider,
} from '@vp/shared-util-testing';
import {
	AccordionElectionComponent,
	AnswerComponent,
	ElectionCandidateGroupDirective,
} from '@vp/voter-portal-ui-components';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import {
	Candidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockDirective, MockPipe } from 'ng-mocks';
import { ChooseElectionDirectCandidate } from '../choose-election-direct-candidate/choose-election-direct-candidate.component';
import { WriteInInputComponent } from '../write-in-input/write-in-input.component';
import { ChooseElectionDirect } from './choose-election-direct.component';

describe('ChooseElectionDirect', () => {
	let component: ChooseElectionDirect;
	let fixture: ComponentFixture<ChooseElectionDirect>;
	let electionInformation: ElectionInformation;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			providers: [FormBuilder, MockStoreProvider()],
		})
			.overrideComponent(ChooseElectionDirect, {
				set: {
					imports: [
						FormsModule,
						MockComponent(AccordionElectionComponent),
						MockComponent(AnswerComponent),
						MockComponent(WriteInInputComponent),
						MockComponent(IconComponent),
						MockComponent(ChooseElectionDirectCandidate),
						MockDirective(NgbTooltip),
						MockDirective(TranslationListDirective),
						MockDirective(ElectionCandidateGroupDirective),
						MockPipe(TranslateTextPipe),
						MockPipe(TranslatePipe),
					],
				},
			})
			.compileComponents();
	});

	function createComponent(
		options: Parameters<typeof MockElectionInformation>[0] = {},
	) {
		electionInformation = MockElectionInformation(options);

		if (options.writeInsAllowed) {
			const alignedEmptyPositions = electionInformation.writeInPositions.map(
				(writeInPosition, index) => ({
					...electionInformation.emptyList.emptyPositions[index],
					positionOnList: writeInPosition.position,
				}),
			);

			electionInformation = {
				...electionInformation,
				emptyList: {
					...electionInformation.emptyList,
					emptyPositions: alignedEmptyPositions,
				},
			};
		}

		fixture = TestBed.createComponent(ChooseElectionDirect);
		component = fixture.componentInstance;
		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		fixture.componentRef.setInput('allowedWriteIns', undefined);
		fixture.detectChanges();
	}

	it('should create', () => {
		createComponent();
		expect(component).toBeTruthy();
	});

	describe('answerChanged', () => {
		it('should emit when a candidate is selected', () => {
			createComponent();
			const emitSpy = jest.spyOn(component.answerChanged, 'emit');

			component.toggleCandidate(0, true);

			expect(emitSpy).toHaveBeenCalledTimes(1);
		});

		it('should emit the current form value', () => {
			createComponent();
			const emitSpy = jest.spyOn(component.answerChanged, 'emit');

			component.toggleCandidate(0, true);

			const emittedAnswers = emitSpy.mock.calls[0][0];
			expect(emittedAnswers.electionIdentification).toBe(
				electionInformation.election.electionIdentification,
			);
		});
	});

	describe('selectCandidate / deselectCandidate', () => {
		it('should add candidate when selecting', fakeAsync(() => {
			createComponent();
			const candidate = electionInformation.candidates[0] as Candidate;

			component.toggleCandidate(0, true);
			flushMicrotasks();

			expect(
				component.selectedCandidates().map((c) => c.candidateIdentification),
			).toEqual([candidate.candidateIdentification]);
		}));

		it('should remove candidate when deselecting', fakeAsync(() => {
			createComponent();

			component.toggleCandidate(0, true);
			component.toggleCandidate(0, false);
			flushMicrotasks();

			expect(component.selectedCandidates()).toEqual([]);
		}));
	});

	describe('isAtMandateLimit', () => {
		it('should be false when fewer candidates than positions are selected', () => {
			createComponent();
			component.toggleCandidate(0, true);

			expect(component.isAtMandateLimit()).toBe(false);
		});

		it('should be true when all positions are filled', () => {
			const base = MockElectionInformation();
			const fillablePositions = base.emptyList.emptyPositions.slice(
				0,
				base.candidates.length,
			);
			electionInformation = {
				...base,
				emptyList: { ...base.emptyList, emptyPositions: fillablePositions },
			};
			fixture = TestBed.createComponent(ChooseElectionDirect);
			component = fixture.componentInstance;
			fixture.componentRef.setInput('electionInformation', electionInformation);
			fixture.componentRef.setInput('allowedCandidateIds', undefined);
			fixture.componentRef.setInput('allowedWriteIns', undefined);
			fixture.detectChanges();

			fillablePositions.forEach((_: unknown, index: number) =>
				component.toggleCandidate(index, true),
			);

			expect(component.isAtMandateLimit()).toBe(true);
		});
	});

	describe('write-ins', () => {
		it('should add and auto-select write-in when space is available', fakeAsync(() => {
			createComponent({ writeInsAllowed: true });

			const writeInModel = {
				invalid: false,
				value: 'Jane Doe',
				reset: jest.fn(),
			} as unknown as NgModel;

			component.writeInValue.set('Jane Doe');
			component.addWriteInOption(writeInModel);
			flushMicrotasks();

			expect(component.writeInOptions()).toEqual(['Jane Doe']);
		}));

		it('should show errors and not add invalid write-in', () => {
			createComponent({ writeInsAllowed: true });

			const writeInModel = {
				invalid: true,
				value: 'x',
				reset: jest.fn(),
			} as unknown as NgModel;

			component.writeInValue.set('x');
			component.addWriteInOption(writeInModel);

			expect(component.showWriteInErrors()).toBe(true);
			expect(component.writeInOptions()).toEqual([]);
		});

		it('should remove write-in from signals and form array', fakeAsync(() => {
			createComponent({ writeInsAllowed: true });

			component.writeInOptions.set(['Jane Doe']);
			component.toggleWriteIn(0, true);
			flushMicrotasks();

			component.removeWriteInOption(0);
			flushMicrotasks();

			expect(component.writeInOptions()).toEqual([]);
		}));

		it('should not create chosen write-ins when writeInsAllowed is false', () => {
			createComponent();

			expect(
				component.electionInformationAnswerFormGroup.controls[
					'chosenWriteIns' as keyof typeof component.electionInformationAnswerFormGroup.controls
				],
			).toBeUndefined();
		});
	});
});
