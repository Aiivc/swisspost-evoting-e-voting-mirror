/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component } from '@angular/core';
import {
    ComponentFixture,
    fakeAsync,
    TestBed,
    tick,
} from '@angular/core/testing';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbModal, NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import {
    MockElection,
    MockPresentationGroups,
    mockTranslateText,
    MockVoteTexts,
} from '@vp/shared-util-testing';
import {
    Election,
    PresentationGroup,
    TranslateTextPipe,
    VoteTexts,
} from 'e-voting-libraries-ui-kit';
import { MockPipe, MockProvider } from 'ng-mocks';
import { AbstentionSwitchComponent } from './abstention-switch.component';

@Component({
	template: `<vp-abstention-switch [control]="control" [context]="context" />`,
	standalone: false,
})
class TestingHost {
	control = new FormControl(false, { nonNullable: true });
	context: PresentationGroup | Election | VoteTexts = MockVoteTexts();
}

describe('AbstentionSwitchComponent', () => {
	let fixture: ComponentFixture<TestingHost>;
	let host: TestingHost;
	let modalRef: Partial<NgbModalRef>;
	let modalService: NgbModal;

	beforeEach(async () => {
		modalRef = {
			result: Promise.resolve(),
		};

		await TestBed.configureTestingModule({
			declarations: [
				TestingHost,
				AbstentionSwitchComponent,
				MockPipe(TranslatePipe, (key: string) => key),
				MockPipe(TranslateTextPipe, mockTranslateText),
			],
			imports: [ReactiveFormsModule],
			providers: [
				MockProvider(NgbModal, { open: () => modalRef as NgbModalRef }),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(TestingHost);
		host = fixture.componentInstance;
		modalService = TestBed.inject(NgbModal);

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(host).toBeTruthy();
	});

	it('should render a checkbox with role="switch"', () => {
		const checkbox = fixture.debugElement.query(
			By.css('input[type="checkbox"]'),
		);
		expect(checkbox).toBeTruthy();
		expect(checkbox.nativeElement.getAttribute('role')).toBe('switch');
	});

	it('should render a label', () => {
		const label = fixture.debugElement.query(By.css('label'));
		expect(label).toBeTruthy();
		expect(label.nativeElement.textContent).toContain('abstentionswitch.label');
	});

	describe('identification', () => {
		it('should return voteIdentification when context is VoteTexts', () => {
			const voteTexts = MockVoteTexts();
			host.context = voteTexts;
			fixture.detectChanges();

			const checkbox = fixture.debugElement.query(By.css('input'));
			expect(checkbox.nativeElement.id).toBe(
				`abstentionSwitch-${voteTexts.voteIdentification}`,
			);
		});

		it('should return electionIdentification when context is Election', () => {
			const election = MockElection({});
			host.context = election;
			fixture.detectChanges();

			const checkbox = fixture.debugElement.query(By.css('input'));
			expect(checkbox.nativeElement.id).toBe(
				`abstentionSwitch-${election.electionIdentification}`,
			);
		});

		it('should return presentationGroupIdentification when context is PresentationGroup', () => {
			const group = MockPresentationGroups();
			host.context = group;
			fixture.detectChanges();

			const checkbox = fixture.debugElement.query(By.css('input'));
			expect(checkbox.nativeElement.id).toBe(
				`abstentionSwitch-${group.presentationGroupIdentification}`,
			);
		});
	});

	describe('votationsOrElections', () => {
		it('should return voteDescription when context is VoteTexts', () => {
			const voteTexts = MockVoteTexts();
			host.context = voteTexts;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			).componentInstance as AbstentionSwitchComponent;
			expect(component.votationsOrElections()).toEqual([
				voteTexts.voteDescription,
			]);
		});

		it('should return electionDescription when context is Election', () => {
			const election = MockElection({});
			host.context = election;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			).componentInstance as AbstentionSwitchComponent;
			expect(component.votationsOrElections()).toEqual([
				election.electionDescription,
			]);
		});

		it('should return sorted vote descriptions when context is PresentationGroup with only votes', () => {
			const group: PresentationGroup = {
				presentationGroupIdentification: 'pg-votes',
				position: 1,
				presentationGroupDescriptions: {
					DE: 'Group',
					FR: 'Group',
					IT: 'Group',
					RM: 'Group',
				},
				votesTexts: [
					{
						voteIdentification: 'vote-b',
						domainOfInfluence: 'doi',
						votePosition: 2,
						voteDescription: { DE: 'Vote B', FR: '', IT: '', RM: '' },
						ballots: [],
						abstentionPositions: [],
					},
					{
						voteIdentification: 'vote-a',
						domainOfInfluence: 'doi',
						votePosition: 1,
						voteDescription: { DE: 'Vote A', FR: '', IT: '', RM: '' },
						ballots: [],
						abstentionPositions: [],
					},
				],
				electionsTexts: [],
				abstentionAllowed: false,
			};

			host.context = group;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			).componentInstance as AbstentionSwitchComponent;
			const result = component.votationsOrElections();

			expect(result).toEqual([
				{ DE: 'Vote A', FR: '', IT: '', RM: '' },
				{ DE: 'Vote B', FR: '', IT: '', RM: '' },
			]);
		});

		it('should return sorted election descriptions when context is PresentationGroup with only elections', () => {
			const group: PresentationGroup = {
				presentationGroupIdentification: 'pg-elections',
				position: 1,
				presentationGroupDescriptions: {
					DE: 'Group',
					FR: 'Group',
					IT: 'Group',
					RM: 'Group',
				},
				votesTexts: [],
				electionsTexts: [
					{
						electionGroupIdentification: 'eg-2',
						domainOfInfluence: 'doi',
						electionGroupPosition: 2,
						electionsInformation: [
							{
								election: {
									electionIdentification: 'e-2',
									typeOfElection: 1,
									electionDescription: {
										DE: 'Election 2',
										FR: '',
										IT: '',
										RM: '',
									},
									electionPosition: 1,
									numberOfMandates: 1,
									writeInsAllowed: false,
									candidateAccumulation: 1,
									minimalCandidateSelectionInList: 0,
								},
								candidates: [],
								lists: [],
								emptyList: {
									listIdentification: '',
									listDescription: { DE: '', FR: '', IT: '', RM: '' },
									emptyPositions: [],
								},
								listUnions: [],
								writeInPositions: [],
								implicitWriteInCandidates: [],
								abstentionPositions: [],
							},
						],
					},
					{
						electionGroupIdentification: 'eg-1',
						domainOfInfluence: 'doi',
						electionGroupPosition: 1,
						electionsInformation: [
							{
								election: {
									electionIdentification: 'e-1',
									typeOfElection: 1,
									electionDescription: {
										DE: 'Election 1',
										FR: '',
										IT: '',
										RM: '',
									},
									electionPosition: 1,
									numberOfMandates: 1,
									writeInsAllowed: false,
									candidateAccumulation: 1,
									minimalCandidateSelectionInList: 0,
								},
								candidates: [],
								lists: [],
								emptyList: {
									listIdentification: '',
									listDescription: { DE: '', FR: '', IT: '', RM: '' },
									emptyPositions: [],
								},
								listUnions: [],
								writeInPositions: [],
								implicitWriteInCandidates: [],
								abstentionPositions: [],
							},
						],
					},
				],
				abstentionAllowed: false,
			};

			host.context = group;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			).componentInstance as AbstentionSwitchComponent;
			const result = component.votationsOrElections();

			expect(result).toEqual([
				{ DE: 'Election 1', FR: '', IT: '', RM: '' },
				{ DE: 'Election 2', FR: '', IT: '', RM: '' },
			]);
		});

		it('should return sorted descriptions when context is PresentationGroup', () => {
			const group: PresentationGroup = {
				presentationGroupIdentification: 'pg-1',
				position: 1,
				presentationGroupDescriptions: {
					DE: 'Group',
					FR: 'Group',
					IT: 'Group',
					RM: 'Group',
				},
				votesTexts: [
					{
						voteIdentification: 'vote-2',
						domainOfInfluence: 'doi',
						votePosition: 2,
						voteDescription: { DE: 'Vote 2', FR: '', IT: '', RM: '' },
						ballots: [],
						abstentionPositions: [],
					},
				],
				electionsTexts: [
					{
						electionGroupIdentification: 'eg-1',
						domainOfInfluence: 'doi',
						electionGroupPosition: 1,
						electionsInformation: [
							{
								election: {
									electionIdentification: 'e-2',
									typeOfElection: 1,
									electionDescription: {
										DE: 'Election B',
										FR: '',
										IT: '',
										RM: '',
									},
									electionPosition: 2,
									numberOfMandates: 1,
									writeInsAllowed: false,
									candidateAccumulation: 1,
									minimalCandidateSelectionInList: 0,
								},
								candidates: [],
								lists: [],
								emptyList: {
									listIdentification: '',
									listDescription: { DE: '', FR: '', IT: '', RM: '' },
									emptyPositions: [],
								},
								listUnions: [],
								writeInPositions: [],
								implicitWriteInCandidates: [],
								abstentionPositions: [],
							},
							{
								election: {
									electionIdentification: 'e-1',
									typeOfElection: 1,
									electionDescription: {
										DE: 'Election A',
										FR: '',
										IT: '',
										RM: '',
									},
									electionPosition: 1,
									numberOfMandates: 1,
									writeInsAllowed: false,
									candidateAccumulation: 1,
									minimalCandidateSelectionInList: 0,
								},
								candidates: [],
								lists: [],
								emptyList: {
									listIdentification: '',
									listDescription: { DE: '', FR: '', IT: '', RM: '' },
									emptyPositions: [],
								},
								listUnions: [],
								writeInPositions: [],
								implicitWriteInCandidates: [],
								abstentionPositions: [],
							},
						],
					},
				],
				abstentionAllowed: false,
			};

			host.context = group;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			).componentInstance as AbstentionSwitchComponent;
			const result = component.votationsOrElections();

			// electionGroupPosition=1 sorts before votePosition=2
			// Elections within the group are sorted by electionPosition: A(1) before B(2)
			expect(result).toEqual([
				{ DE: 'Election A', FR: '', IT: '', RM: '' },
				{ DE: 'Election B', FR: '', IT: '', RM: '' },
				{ DE: 'Vote 2', FR: '', IT: '', RM: '' },
			]);
		});
	});

	describe('confirmAbstention', () => {
		it('should not open modal when checkbox is unchecked', () => {
			const spy = jest.spyOn(modalService, 'open');

			const checkbox = fixture.debugElement.query(By.css('input'));
			const event = new MouseEvent('click');
			Object.defineProperty(event, 'target', {
				value: { checked: false },
			});

			checkbox.triggerEventHandler('click', event);

			expect(spy).not.toHaveBeenCalled();
		});

		it('should open modal when checkbox is checked', () => {
			const spy = jest
				.spyOn(modalService, 'open')
				.mockReturnValue(modalRef as NgbModalRef);

			const checkbox = fixture.debugElement.query(By.css('input'));
			const event = new MouseEvent('click');
			Object.defineProperty(event, 'target', {
				value: { checked: true },
			});
			const preventDefaultSpy = jest.spyOn(event, 'preventDefault');

			checkbox.triggerEventHandler('click', event);

			expect(preventDefaultSpy).toHaveBeenCalled();
			expect(spy).toHaveBeenCalledWith(expect.anything(), { size: 'lg' });
		});

		it('should set control to true when modal is confirmed', fakeAsync(() => {
			modalRef.result = Promise.resolve();
			jest.spyOn(modalService, 'open').mockReturnValue(modalRef as NgbModalRef);

			const checkbox = fixture.debugElement.query(By.css('input'));
			const event = new MouseEvent('click');
			Object.defineProperty(event, 'target', {
				value: { checked: true },
			});

			checkbox.triggerEventHandler('click', event);
			tick();

			expect(host.control.value).toBe(true);
		}));

		it('should not change control when modal is dismissed', fakeAsync(() => {
			modalRef.result = Promise.reject();
			jest.spyOn(modalService, 'open').mockReturnValue(modalRef as NgbModalRef);

			const checkbox = fixture.debugElement.query(By.css('input'));
			const event = new MouseEvent('click');
			Object.defineProperty(event, 'target', {
				value: { checked: true },
			});

			checkbox.triggerEventHandler('click', event);
			tick();

			expect(host.control.value).toBe(false);
		}));
	});
});
