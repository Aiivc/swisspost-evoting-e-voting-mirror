/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {VerifyVoteComponent} from './verify-vote.component';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {StandardBallot, VariantBallot, VoteTexts} from 'electoral-model';
import {MockComponent, MockModule, MockPipe} from 'ng-mocks';
import {VerifyVoteQuestionComponent} from '../verify-vote-question/verify-vote-question.component';
import {ConcatPipe, SortByPipe} from '@vp/ui-pipes';
import {mockConcat, mockSortBy} from '@vp/util-testing';
import {UiComponentsModule} from '@vp/ui-components';
import {TranslateTestingModule} from 'ngx-translate-testing';
import {By} from '@angular/platform-browser';
import {range} from 'lodash';

describe('VerifyVoteComponent', () => {
	let component: VerifyVoteComponent;
	let fixture: ComponentFixture<VerifyVoteComponent>;

	const numberOfQuestions = 4;
	const answer = {
		answerIdentification: 'test-answer-id',
	};
	const variantBallot = {
		standardQuestions: range(numberOfQuestions - 1).map((i) => {
			return {
				questionIdentification: `test-question-id-${i}`,
				answers: [answer],
			};
		}),
	} as VariantBallot;
	const standardBallot = {
		questionIdentification: `test-question-id-${numberOfQuestions}`,
		answers: [answer],
	} as StandardBallot;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				VerifyVoteComponent,
				MockComponent(VerifyVoteQuestionComponent),
				MockPipe(SortByPipe, mockSortBy),
				MockPipe(ConcatPipe, mockConcat),
			],
			imports: [
				MockModule(UiComponentsModule),
				TranslateTestingModule.withTranslations({}),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(VerifyVoteComponent);
		component = fixture.componentInstance;

		component.voteTexts = {
			voteIdentification: 'test-vote-id',
			ballots: [variantBallot, standardBallot],
		} as unknown as VoteTexts;

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should render the correct number of vp-verify-vote-question components', () => {
		const verifyVoteQuestionComponents = fixture.debugElement.queryAll(
			By.css('vp-verify-vote-question'),
		);
		expect(verifyVoteQuestionComponents.length).toBe(numberOfQuestions);
	});
});
