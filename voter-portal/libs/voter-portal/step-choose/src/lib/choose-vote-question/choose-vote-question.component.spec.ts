/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import {
    QuestionBase,
    RichTextPipe,
    SortByPipe,
    StandardAnswer,
    TieBreakAnswer,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ChooseFormService } from '../choose-form.service';
import { ChooseVoteQuestionComponent } from './choose-vote-question.component';

const MockChooseFormService = {
    buildChosenAnswer: jest.fn().mockReturnValue(
        new FormGroup({
            answerIdentification: new FormControl(),
        }),
    ),
};

describe('ChooseVoteQuestionComponent', () => {
    type TestAnswerType = StandardAnswer | TieBreakAnswer;
    type TestQuestionType = QuestionBase<TestAnswerType>;

    let component: ChooseVoteQuestionComponent<TestQuestionType, TestAnswerType>;
    let fixture: ComponentFixture<ChooseVoteQuestionComponent<TestQuestionType, TestAnswerType>>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ChooseVoteQuestionComponent],
        })
            .overrideComponent(ChooseVoteQuestionComponent, {
                set: {
                    imports: [
                        ReactiveFormsModule,
                        MockComponent(AnswerComponent),
                        MockComponent(IconComponent),
                        MockPipe(RichTextPipe),
                        MockPipe(SortByPipe),
                        MockPipe(TranslateTextPipe),
                        MockPipe(TranslatePipe, (v: string) => v),
                    ],
                    providers: [MockProvider(ChooseFormService, MockChooseFormService)],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(
            ChooseVoteQuestionComponent<TestQuestionType, TestAnswerType>,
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

    describe('resetRadioButtons', () => {
        it('should clear the selected answer and announce the change', fakeAsync(() => {
            component.chosenAnswerFormGroup.controls.answerIdentification.setValue('answer-1');

            component.resetRadioButtons('mockId');

            expect(component.chosenAnswerFormGroup.controls.answerIdentification.value).toBeNull();

            tick();
            expect(component.showFeedback()).toBe(true);
        }));

        it('should return focus to the previously selected answer', fakeAsync(() => {
            const radio = document.createElement('input');
            radio.id = 'answer-answer-1';
            document.body.appendChild(radio);
            component.chosenAnswerFormGroup.controls.answerIdentification.setValue('answer-1');

            component.resetRadioButtons(radio.id);

            tick();
            expect(document.activeElement).toBe(radio);
            radio.remove();
        }));
    });
});
