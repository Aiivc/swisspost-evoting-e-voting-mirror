/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormArray, FormControl, FormGroup } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import {
    DynamicHeadingComponent,
    HEADING_LEVEL,
    provideHeadingLevel,
} from '@vp/shared-ui-components';
import { mockTranslateText } from '@vp/shared-util-testing';
import {
    ElectionAnswers,
    PresentationGroup,
    PresentationGroupAnswers,
    TranslateTextPipe,
    VoteAnswers,
} from 'e-voting-libraries-ui-kit';
import { FormGroupFrom } from 'libs/voter-portal/util-types/src/lib/forms';
import { MockComponent, MockDirective, MockPipe } from 'ng-mocks';
import { ABSTENTION_CONTROL } from '../abstention-control.token';
import { AbstentionSwitchComponent } from '../abstention-switch/abstention-switch.component';
import { PresentationGroupComponent } from './presentation-group.component';

function createGroup(
	overrides: Partial<PresentationGroup> = {},
): PresentationGroup {
	return {
		presentationGroupIdentification: 'pg-1',
		position: 1,
		presentationGroupDescriptions: {
			DE: 'Group DE',
			FR: 'Group FR',
			IT: 'Group IT',
			RM: 'Group RM',
		},
		votesTexts: [],
		electionsTexts: [],
		abstentionAllowed: false,
		...overrides,
	};
}

const multiContentGroup = (): PresentationGroup =>
	createGroup({
		votesTexts: [
			{
				voteIdentification: 'v-1',
				domainOfInfluence: 'doi',
				votePosition: 1,
				voteDescription: { DE: 'Vote 1', FR: '', IT: '', RM: '' },
				ballots: [],
				abstentionPositions: [],
			},
			{
				voteIdentification: 'v-2',
				domainOfInfluence: 'doi',
				votePosition: 2,
				voteDescription: { DE: 'Vote 2', FR: '', IT: '', RM: '' },
				ballots: [],
				abstentionPositions: [],
			},
		],
	});

const singleVoteGroup = (): PresentationGroup =>
	createGroup({
		votesTexts: [
			{
				voteIdentification: 'v-1',
				domainOfInfluence: 'doi',
				votePosition: 1,
				voteDescription: { DE: 'Vote 1', FR: '', IT: '', RM: '' },
				ballots: [],
				abstentionPositions: [],
			},
		],
	});

const singleElectionGroup = (): PresentationGroup =>
	createGroup({
		electionsTexts: [
			{
				electionGroupIdentification: 'eg-1',
				domainOfInfluence: 'doi',
				electionGroupPosition: 1,
				electionsInformation: [
					{
						election: {
							electionIdentification: 'e-1',
							typeOfElection: 1,
							electionDescription: { DE: 'Election 1', FR: '', IT: '', RM: '' },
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
	});

function createAnswers(abstention = false): FormGroupFrom<PresentationGroupAnswers> {
	return new FormGroup({
		presentationGroupIdentification: new FormControl('pg-1', {
			nonNullable: true,
		}),
		position: new FormControl(1, { nonNullable: true }),
		abstention: new FormControl(abstention, { nonNullable: true }),
		voteAnswers: new FormArray<FormGroupFrom<VoteAnswers>>([]),
		electionAnswers: new FormArray<FormGroupFrom<ElectionAnswers>>([]),
	}) as FormGroupFrom<PresentationGroupAnswers>;
}

@Component({
	template: `
		<vp-presentation-group [group]="group" [answers]="answers">
			<span data-test="content">projected</span>
		</vp-presentation-group>
	`,
	standalone: false,
})
class TestingHost {
	group: PresentationGroup = multiContentGroup();
	answers?: FormGroupFrom<PresentationGroupAnswers>;
}

describe('PresentationGroupComponent', () => {
	let fixture: ComponentFixture<TestingHost>;
	let host: TestingHost;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				TestingHost,
				PresentationGroupComponent,
				MockComponent(AbstentionSwitchComponent),
				MockComponent(DynamicHeadingComponent),
				MockPipe(TranslateTextPipe, mockTranslateText),
			],
			imports: [MockDirective(NgbCollapse), NgTemplateOutlet],
			providers: [provideHeadingLevel(3)],
		}).compileComponents();

		fixture = TestBed.createComponent(TestingHost);
		host = fixture.componentInstance;

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(host).toBeTruthy();
	});

	describe('hasTitle', () => {
		it('should be true when group has multiple content items', () => {
			host.group = multiContentGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;
			expect(component.hasTitle()).toBe(true);
		});

		it('should be false when group has a single vote', () => {
			host.group = singleVoteGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;
			expect(component.hasTitle()).toBe(false);
		});

		it('should be false when group has a single election', () => {
			host.group = singleElectionGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;
			expect(component.hasTitle()).toBe(false);
		});
	});

	describe('template when hasTitle is true', () => {
		beforeEach(() => {
			host.group = multiContentGroup();
			fixture.detectChanges();
		});

		it('should render the title section', () => {
			const titleDiv = fixture.debugElement.query(
				By.css('.presentation-group-title'),
			);
			expect(titleDiv).toBeTruthy();
		});

		it('should render the dynamic heading with translated description', () => {
			const heading = fixture.debugElement.query(
				By.directive(DynamicHeadingComponent),
			);
			expect(heading).toBeTruthy();
			expect(heading.nativeElement.textContent).toContain('Group DE');
		});

		it('should render NgbCollapse directive', () => {
			const collapse = fixture.debugElement.query(By.directive(NgbCollapse));
			expect(collapse).toBeTruthy();
		});

		it('should project content inside the collapse', () => {
			const projected = fixture.debugElement.query(
				By.css('[data-test="content"]'),
			);
			expect(projected).toBeTruthy();
			expect(projected.nativeElement.textContent).toContain('projected');
		});
	});

	describe('template when hasTitle is false', () => {
		beforeEach(() => {
			host.group = singleVoteGroup();
			fixture.detectChanges();
		});

		it('should not render the title section', () => {
			const titleDiv = fixture.debugElement.query(
				By.css('.presentation-group-title'),
			);
			expect(titleDiv).toBeNull();
		});

		it('should not render NgbCollapse directive', () => {
			const collapse = fixture.debugElement.query(By.directive(NgbCollapse));
			expect(collapse).toBeNull();
		});

		it('should project content directly', () => {
			const projected = fixture.debugElement.query(
				By.css('[data-test="content"]'),
			);
			expect(projected).toBeTruthy();
		});
	});

	describe('abstentionControl and abstention switch rendering', () => {
		it('should render abstention switch when answers has abstention control and hasTitle', () => {
			host.group = multiContentGroup();
			host.answers = createAnswers();
			fixture.detectChanges();

			const abstentionSwitch = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			);
			expect(abstentionSwitch).toBeTruthy();
		});

		it('should not render abstention switch when answers is undefined', () => {
			host.group = multiContentGroup();
			host.answers = undefined;
			fixture.detectChanges();

			const abstentionSwitch = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			);
			expect(abstentionSwitch).toBeNull();
		});

		it('should not render abstention switch when hasTitle is false', () => {
			host.group = singleVoteGroup();
			host.answers = createAnswers();
			fixture.detectChanges();

			const abstentionSwitch = fixture.debugElement.query(
				By.directive(AbstentionSwitchComponent),
			);
			expect(abstentionSwitch).toBeNull();
		});
	});

	describe('hasAbstained', () => {
		it('should be false initially when no answers provided', () => {
			host.group = multiContentGroup();
			host.answers = undefined;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;
			expect(component.hasAbstained()).toBe(false);
		});

		it('should track abstention control value changes', () => {
			host.group = multiContentGroup();
			host.answers = createAnswers();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;
			expect(component.hasAbstained()).toBe(false);

			host.answers.controls.abstention.setValue(true);
			fixture.detectChanges();

			expect(component.hasAbstained()).toBe(true);
		});
	});

	describe('isContentHidden', () => {
		it('should be set to true on collapse hidden event', () => {
			host.group = multiContentGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;

			const collapse = fixture.debugElement.query(By.directive(NgbCollapse));
			collapse.triggerEventHandler('hidden', null);

			expect(component.isContentHidden).toBe(true);
		});

		it('should be set to false on collapse shown event', () => {
			host.group = multiContentGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;
			component.isContentHidden = true;

			const collapse = fixture.debugElement.query(By.directive(NgbCollapse));
			collapse.triggerEventHandler('shown', null);

			expect(component.isContentHidden).toBe(false);
		});
	});

	describe('rounded class on title div', () => {
		it('should apply rounded class when hasAbstained and isContentHidden', () => {
			host.group = multiContentGroup();
			host.answers = createAnswers();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			).componentInstance as PresentationGroupComponent;

			host.answers.controls.abstention.setValue(true);
			component.isContentHidden = true;
			fixture.detectChanges();

			const titleDiv = fixture.debugElement.query(
				By.css('.presentation-group-title'),
			);
			expect(titleDiv.nativeElement.classList).toContain('rounded');
		});

		it('should not apply rounded class when not abstained', () => {
			host.group = multiContentGroup();
			fixture.detectChanges();

			const titleDiv = fixture.debugElement.query(
				By.css('.presentation-group-title'),
			);
			expect(titleDiv.nativeElement.classList).not.toContain('rounded');
		});
	});

	describe('heading level effect', () => {
		it('should increment level when hasTitle is true', () => {
			host.group = multiContentGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			);
			const level = component.injector.get(HEADING_LEVEL);
			// Parent provides level 3, hasTitle increments by 1 → 4
			expect(level()).toBe(4);
		});

		it('should not increment level when hasTitle is false', () => {
			host.group = singleVoteGroup();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			);
			const level = component.injector.get(HEADING_LEVEL);
			// Parent provides level 3, hasTitle=false → stays 3
			expect(level()).toBe(3);
		});
	});

	describe('ABSTENTION_CONTROL provider', () => {
		it('should provide null when hasTitle is true', () => {
			host.group = multiContentGroup();
			host.answers = createAnswers();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			);
			const abstentionControl = component.injector.get(ABSTENTION_CONTROL);
			expect(abstentionControl).toBeNull();
		});

		it('should provide the abstention control when hasTitle is false', () => {
			host.group = singleVoteGroup();
			host.answers = createAnswers();
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			);
			const abstentionControl = component.injector.get(ABSTENTION_CONTROL);
			expect(abstentionControl).toBe(host.answers.controls.abstention);
		});

		it('should provide undefined when hasTitle is false and no answers', () => {
			host.group = singleVoteGroup();
			host.answers = undefined;
			fixture.detectChanges();

			const component = fixture.debugElement.query(
				By.directive(PresentationGroupComponent),
			);
			const abstentionControl = component.injector.get(ABSTENTION_CONTROL);
			expect(abstentionControl).toBeUndefined();
		});
	});
});

