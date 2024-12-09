/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {FormGroup, ReactiveFormsModule} from '@angular/forms';
import {MockComponent, MockPipe, MockProvider} from 'ng-mocks';
import {ChooseVoteComponent} from './choose-vote.component';
import {ChooseVoteQuestionComponent} from '../choose-vote-question/choose-vote-question.component';
import {ConcatPipe, SortByPipe, TranslateTextPipe} from '@vp/ui-pipes';
import {StandardBallot, VariantBallot, VoteTexts} from 'electoral-model';
import {By} from '@angular/platform-browser';
import {mockConcat, mockSortBy, mockTranslateText} from '@vp/util-testing';
import {DebugElement} from '@angular/core';
import {ContestAccordionComponent} from '@vp/ui-components';
import {ChooseElectionComponent} from '../choose-election/choose-election.component';
import {ChooseFormService} from '../choose-form.service';

const MockChooseFormService = {
	createVoteAnswersFormGroup: jest.fn().mockReturnValue(new FormGroup({})),
};

describe('ChooseVoteComponent', () => {
	let component: ChooseVoteComponent;
	let fixture: ComponentFixture<ChooseVoteComponent>;
	let accordionComponent: DebugElement;

	const variantBallot = {
		ballotIdentification: 'test-variant-ballot-id',
		standardQuestions: [{questionPosition: 1}, {questionPosition: 2}],
		tieBreakQuestions: [],
	} as unknown as VariantBallot;

	const standardBallot = {
		ballotIdentification: 'test-standard-ballot-id',
		questionPosition: 3,
	} as unknown as StandardBallot;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ChooseVoteComponent,
				MockComponent(ContestAccordionComponent),
				MockComponent(ChooseVoteQuestionComponent),
				MockPipe(TranslateTextPipe, mockTranslateText),
				MockPipe(SortByPipe, mockSortBy),
				MockPipe(ConcatPipe, mockConcat),
			],
			imports: [ReactiveFormsModule],
		})
			.overrideComponent(ChooseElectionComponent, {
				set: {
					providers: [MockProvider(ChooseFormService, MockChooseFormService)],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ChooseVoteComponent);
		component = fixture.componentInstance;

		accordionComponent = fixture.debugElement.query(
			By.css('vp-contest-accordion'),
		);

		component.voteTexts = {
			votePosition: 1,
			voteIdentification: 'test-vote-id',
			voteDescription: {
				DE: 'DE: vote description',
				FR: 'FR: vote description',
				IT: 'IT: vote description',
				RM: 'RM: vote description',
			},
			ballots: [variantBallot, standardBallot],
		} as unknown as VoteTexts;

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should render the correct number of vp-choose-vote-question components', () => {
		const chooseVoteQuestionComponents = fixture.debugElement.queryAll(
			By.css('vp-choose-vote-question'),
		);
		expect(chooseVoteQuestionComponents.length).toBe(3);
	});

	it('should pass the provided vote description as the title of the accordion component', () => {
		expect(accordionComponent.componentInstance.title).toContain(
			component.voteTexts.voteDescription.DE,
		);
	});

	it('should not pass a subtitle to the accordion component', () => {
		expect(accordionComponent.componentInstance.subtitle).toBeFalsy();
	});
});
