/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Signal, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ControlContainer, FormArray, FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Store } from '@ngrx/store';
import { By } from '@angular/platform-browser';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import {
    RichTextPipe,
    QuestionBase,
    StandardAnswer,
    TieBreakAnswer,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockModule, MockPipe, MockProvider } from 'ng-mocks';
import { ReviewVoteQuestionComponent } from './review-vote-question.component';

describe('ReviewVoteQuestionComponent', () => {
    type TestAnswerType = StandardAnswer | TieBreakAnswer;
    type TestQuestionType = QuestionBase<TestAnswerType>;

    let component: ReviewVoteQuestionComponent<TestQuestionType, TestAnswerType>;
    let fixture: ComponentFixture<ReviewVoteQuestionComponent<TestQuestionType, TestAnswerType>>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [
                ReviewVoteQuestionComponent,
                MockComponent(AnswerComponent),
                MockPipe(RichTextPipe),
                MockPipe(TranslateTextPipe),
            ],
            imports: [MockModule(ReactiveFormsModule)],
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

        fixture.componentRef.setInput('voteIdentification', 'test-vote-id');
        fixture.componentRef.setInput('ballotIdentification', 'test-ballot-id');
        fixture.componentRef.setInput('question', {
            questionIdentification: 'test-question-id',
            ballotQuestion: {},
            answers: [],
        } as unknown as TestQuestionType);

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should render answer when hideAnswer is false', () => {
        component.chosenAnswer = {
            answerIdentification: 'answer-id',
            answerInformation: {},
        } as unknown as TestAnswerType;
        fixture.componentRef.setInput('hideAnswer', false);
        fixture.detectChanges();

        expect(fixture.debugElement.query(By.css('vp-answer'))).toBeTruthy();
    });

    it('should hide answer when hideAnswer is true', () => {
        component.chosenAnswer = {
            answerIdentification: 'answer-id',
            answerInformation: {},
        } as unknown as TestAnswerType;
        fixture.componentRef.setInput('hideAnswer', true);
        fixture.detectChanges();

        expect(fixture.debugElement.query(By.css('vp-answer'))).toBeFalsy();
    });
});
