/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ReviewVoteQuestionComponent} from './review-vote-question.component';
import {QuestionBase, StandardAnswer, TieBreakAnswer} from 'electoral-model';
import {ControlContainer, FormArray, FormBuilder, ReactiveFormsModule,} from '@angular/forms';
import {MockComponent, MockModule, MockProvider} from 'ng-mocks';
import {UiPipesModule} from '@vp/ui-pipes';
import {QuestionContainerComponent, QuestionTitleComponent,} from '@vp/feature-question';
import {Store} from '@ngrx/store';
import {Signal, signal} from '@angular/core';

describe('ReviewVoteQuestionComponent', () => {
	type TestAnswerType = StandardAnswer | TieBreakAnswer;
	type TestQuestionType = QuestionBase<TestAnswerType>;

	let component: ReviewVoteQuestionComponent<TestQuestionType, TestAnswerType>;
	let fixture: ComponentFixture<
		ReviewVoteQuestionComponent<TestQuestionType, TestAnswerType>
	>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ReviewVoteQuestionComponent,
				MockComponent(QuestionContainerComponent),
				MockComponent(QuestionTitleComponent),
			],
			imports: [MockModule(ReactiveFormsModule), MockModule(UiPipesModule)],
			providers: [
				FormBuilder,
				MockProvider(ControlContainer, {
					control: new FormArray([]),
				}),
				MockProvider(Store, {
					selectSignal: <K>() => signal(<K>null) as Signal<K>,
				}),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(
			ReviewVoteQuestionComponent<TestQuestionType, TestAnswerType>,
		);
		component = fixture.componentInstance;

		component.question = {
			questionIdentification: 'test-question-id',
			ballotQuestion: {},
			answers: [],
		} as unknown as TestQuestionType;

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});
});
