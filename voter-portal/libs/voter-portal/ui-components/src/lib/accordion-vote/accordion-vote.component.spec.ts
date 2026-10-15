/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, DebugElement, TemplateRef, viewChild } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { AccordionComponent } from '@vp/shared-ui-components';
import { mockConcat, mockSortBy, mockTranslateText, MockVoteTexts } from '@vp/shared-util-testing';
import {
    ConcatPipe,
    RichTextPipe,
    SortByPipe,
    StandardBallot,
    StandardQuestion,
    TieBreakQuestion,
    TranslateTextPipe,
    VariantBallot,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ABSTENTION_INFO } from '../presentation-group/abstention-info.token';
import { AccordionVoteComponent } from './accordion-vote.component';

const ballotQuestion = { question: { DE: 'question-DE' } };

const standardBallot = {
    ballotIdentification: 'standard-ballot',
    questionNumber: '1',
    questionIdentification: 'standard-ballot-question',
    ballotQuestion,
} as StandardBallot;

const standardQuestion = {
    questionNumber: '2a',
    questionIdentification: 'variant-ballot-standard-question',
    ballotQuestion,
} as StandardQuestion;

const tieBreakQuestion = {
    questionNumber: '2b',
    questionIdentification: 'variant-ballot-tie-break-question',
    ballotQuestion,
} as TieBreakQuestion;

const variantBallot = {
    ballotIdentification: 'variant-ballot',
    standardQuestions: [standardQuestion],
    tieBreakQuestions: [tieBreakQuestion],
} as VariantBallot;

@Component({
    template: `
        <vp-accordion-vote [voteTexts]="voteTexts">
            <ng-template let-ballotIdentification="ballotIdentification" let-question="question">
                <div data-test="answer-template">
                    <strong>{{ question.questionNumber }}.</strong>
                    {{ question.questionIdentification }} {{ ballotIdentification }}
                </div>
            </ng-template>
        </vp-accordion-vote>
    `,
    standalone: false,
})
class TestingHost {
    voteTexts = MockVoteTexts();

    constructor() {
        this.voteTexts.ballots = [standardBallot, variantBallot];
    }
}

describe('AccordionVoteComponent', () => {
    let component: TestingHost;
    let fixture: ComponentFixture<TestingHost>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [
                TestingHost,
                AccordionVoteComponent,
                MockComponent(AccordionComponent),
                MockPipe(TranslatePipe),
                MockPipe(TranslateTextPipe, mockTranslateText),
                MockPipe(ConcatPipe, mockConcat),
                MockPipe(SortByPipe, mockSortBy),
                MockPipe(RichTextPipe),
            ],
            imports: [NgbAccordionModule],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHost);
        component = fixture.componentInstance;

        fixture.detectChanges();
    });

    function getQuestionNumber(listItem: DebugElement) {
        return listItem.query(By.css('strong')).nativeElement.textContent.trim();
    }

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should not render the abstention info when no template is provided', () => {
        expect(fixture.debugElement.query(By.css('[titleSuffix]'))).toBeNull();
    });

    it('should render an ordered list per vote', () => {
        const voteList = fixture.debugElement.queryAll(By.css('ol.vote'));
        expect(voteList.length).toBe(1);
    });

    it('should render standard ballots as list items', () => {
        const standardBallotListItems = fixture.debugElement.queryAll(
            By.css('.vote > li.standard-ballot'),
        );
        expect(standardBallotListItems.length).toBe(1);
    });

    it('should correctly set the question number on the standard ballot list items', () => {
        const standardBallotListItem = fixture.debugElement.query(
            By.css('.vote > li.standard-ballot'),
        );
        expect(getQuestionNumber(standardBallotListItem)).toBe(`${standardBallot.questionNumber}.`);
    });

    it('should render variant ballots as nested ordered lists', () => {
        const variantBallotLists = fixture.debugElement.queryAll(
            By.css('.vote > li > ol.variant-ballot'),
        );
        expect(variantBallotLists.length).toBe(1);
    });

    it('should correctly set the question number on the variant ballot list items', () => {
        const variantBallotListItems = fixture.debugElement.queryAll(
            By.css('.vote > li > ol.variant-ballot > li'),
        );
        expect(variantBallotListItems.length).toBe(2);
        expect(getQuestionNumber(variantBallotListItems[0])).toBe(
            `${standardQuestion.questionNumber}.`,
        );
        expect(getQuestionNumber(variantBallotListItems[1])).toBe(
            `${tieBreakQuestion.questionNumber}.`,
        );
    });

    it('should correctly display the answer templates', () => {
        const questions = [standardBallot, standardQuestion, tieBreakQuestion];
        const questionTemplates = fixture.debugElement.queryAll(
            By.css('[data-test="answer-template"]'),
        );
        expect(questionTemplates.length).toBe(questions.length);
        questions.forEach((question, i) => {
            expect(questionTemplates[i].nativeElement.textContent).toContain(
                question.questionIdentification,
            );
            expect(questionTemplates[i].nativeElement.textContent).toContain(
                'ballotIdentification' in question
                    ? standardBallot.ballotIdentification
                    : variantBallot.ballotIdentification,
            );
        });
    });
});

// Holds the abstention template so it can be resolved before the accordion injects the token.
@Component({
    template: `
        <ng-template #abstentionInfo>
            <div data-test="abstention-info">Abstention is allowed</div>
        </ng-template>
    `,
    standalone: false,
})
class AbstentionTemplateHost {
    readonly abstentionInfo = viewChild.required('abstentionInfo', { read: TemplateRef });
}

@Component({
    template: `
        <vp-accordion-vote [voteTexts]="voteTexts">
            <ng-template let-ballotIdentification="ballotIdentification" let-question="question">
                <div data-test="answer-template">
                    {{ question.questionIdentification }} {{ ballotIdentification }}
                </div>
            </ng-template>
        </vp-accordion-vote>
    `,
    standalone: false,
})
class AbstentionHost {
    voteTexts = MockVoteTexts();

    constructor() {
        this.voteTexts.ballots = [standardBallot, variantBallot];
    }
}

describe('AccordionVoteComponent with abstention info', () => {
    let fixture: ComponentFixture<AbstentionHost>;
    let abstentionTemplate: TemplateRef<void>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [
                AbstentionHost,
                AbstentionTemplateHost,
                AccordionVoteComponent,
                MockComponent(AccordionComponent),
                MockPipe(TranslatePipe),
                MockPipe(TranslateTextPipe, mockTranslateText),
                MockPipe(ConcatPipe, mockConcat),
                MockPipe(SortByPipe, mockSortBy),
                MockPipe(RichTextPipe),
            ],
            imports: [NgbAccordionModule],
            providers: [{ provide: ABSTENTION_INFO, useFactory: () => abstentionTemplate }],
        }).compileComponents();

        const templateFixture = TestBed.createComponent(AbstentionTemplateHost);
        templateFixture.detectChanges();
        abstentionTemplate = templateFixture.componentInstance.abstentionInfo();

        fixture = TestBed.createComponent(AbstentionHost);
        fixture.detectChanges();
    });

    it('should render the abstention info in the title suffix slot', () => {
        const titleSuffix = fixture.debugElement.query(By.css('[titleSuffix]'));
        expect(titleSuffix).toBeTruthy();
        expect(titleSuffix.query(By.css('[data-test="abstention-info"]'))).toBeTruthy();
    });
});
