/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ControlContainer, FormArray} from '@angular/forms';
import {MockComponent, MockModule, MockPipe, MockProvider} from 'ng-mocks';
import {ReviewVoteComponent} from './review-vote.component';
import {ReviewVoteQuestionComponent} from '../review-vote-question/review-vote-question.component';
import {ConcatPipe, SortByPipe, TranslateTextPipe} from '@vp/ui-pipes';
import {StandardAnswer, StandardBallot, VariantBallot, VoteTexts} from 'electoral-model';
import {By} from '@angular/platform-browser';
import {mockConcat, mockSortBy, mockTranslateText} from '@vp/util-testing';
import {DebugElement} from '@angular/core';
import {UiComponentsModule} from '@vp/ui-components';
import {TranslateTestingModule} from 'ngx-translate-testing';

describe('ReviewVoteComponent', () => {
	let component: ReviewVoteComponent;
	let fixture: ComponentFixture<ReviewVoteComponent>;
	let accordionComponent: DebugElement;

	const answer = {
		answerIdentification: 'test-answer-id',
	} as StandardAnswer;
	const variantBallot = {
		ballotIdentification: 'test-variant-ballot-id',
		ballotPosition: 2,
		standardQuestions: [
			{questionPosition: 1, answers: [answer]},
			{questionPosition: 2, answers: [answer]},
		],
		tieBreakQuestions: [],
	} as unknown as VariantBallot;

	const standardBallot = {
		ballotIdentification: 'test-standard-ballot-id',
		ballotPosition: 1,
		answers: [answer],
	} as unknown as StandardBallot;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ReviewVoteComponent,
				MockComponent(ReviewVoteQuestionComponent),
				MockPipe(TranslateTextPipe, mockTranslateText),
				MockPipe(SortByPipe, mockSortBy),
				MockPipe(ConcatPipe, mockConcat),
			],
			imports: [
				MockModule(UiComponentsModule),
				TranslateTestingModule.withTranslations({}),
			],
			providers: [
				MockProvider(ControlContainer, {
					control: new FormArray([]),
				}),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(ReviewVoteComponent);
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

	it('should render the correct number of vp-review-vote-question components', () => {
		const reviewVoteQuestionComponents = fixture.debugElement.queryAll(
			By.css('vp-review-vote-question'),
		);
		expect(reviewVoteQuestionComponents.length).toBe(3);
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
