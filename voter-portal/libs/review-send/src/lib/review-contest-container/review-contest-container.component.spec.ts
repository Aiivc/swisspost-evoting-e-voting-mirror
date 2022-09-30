/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {DebugElement} from '@angular/core';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {By} from '@angular/platform-browser';
import {provideMockStore} from '@ngrx/store/testing';
import {MockContest, MockContestUserData, MockQuestions} from '@swiss-post/shared/testing';
import {AccordionComponent} from '@swiss-post/shared/ui';
import {IContestAndContestUserData, IContestUserData, IQuestion, TemplateType} from '@swiss-post/types';
import {MockComponent} from 'ng-mocks';
import {ReviewCandidateListComponent} from '../review-candidate-list/review-candidate-list.component';
import {ReviewQuestionListComponent} from '../review-question-list/review-question-list.component';

import {ReviewContestContainerComponent} from './review-contest-container.component';

describe('ContestReviewContainerComponent', () => {
  let component: ReviewContestContainerComponent;
  let fixture: ComponentFixture<ReviewContestContainerComponent>;
  let accordionComponent: DebugElement;
  let questionListComponent: DebugElement;
  let questions: IQuestion[];
  let contestAndValues: IContestAndContestUserData;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [
        ReviewContestContainerComponent,
        MockComponent(AccordionComponent),
        MockComponent(ReviewQuestionListComponent),
        MockComponent(ReviewCandidateListComponent),
      ],
      providers: [provideMockStore({})],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ReviewContestContainerComponent);
    component = fixture.componentInstance;

    questions = MockQuestions(['Choose Container Question A', 'Choose Container Question B']);
    contestAndValues = component.contestAndValues = {
      contest: MockContest(questions),
      contestUserData: MockContestUserData(questions),
    }

    fixture.detectChanges();

    accordionComponent = fixture.debugElement.query(By.css('swp-accordion'));
    questionListComponent = fixture.debugElement.query(By.css('swp-review-question-list'));
  });

  function setContestUserData(newContesUserData: IContestUserData) {
    component.contestAndValues = {...contestAndValues, contestUserData: newContesUserData};
    fixture.detectChanges();
  }

  it('should pass an id derived from that of the contest provided to the accordion component', () => {
    expect(accordionComponent.componentInstance.id).toContain(component.contestAndValues?.contest?.id);
  });

  it('should pass the provided contest title as the title of the accordion component', () => {
    expect(accordionComponent.componentInstance.title).toContain(component.contestAndValues?.contest?.title);
  });

  it('should pass the provided contest and contest user data to the question list component', () => {
    expect(questionListComponent.componentInstance.contestAndValues).toBe(component.contestAndValues);
  });

  it('should not pass a card class to the accordion component if not all questions are blank', () => {
    setContestUserData(MockContestUserData(questions, {blankAnswerOnly: false}));

    accordionComponent = fixture.debugElement.query(By.css('swp-accordion'));
    expect(accordionComponent.componentInstance.cardClass).toBeFalsy();
  });

  it('should pass a card class to the accordion component if all questions are blank', () => {
    setContestUserData(MockContestUserData(questions, {blankAnswerOnly: true}));

    accordionComponent = fixture.debugElement.query(By.css('swp-accordion'));
    expect(accordionComponent.componentInstance.cardClass).toBe('bg-warning bg-opacity-10');
  });

  it('should not show the question list component if the provided contest has candidate choices', () => {
    contestAndValues.contest.template = TemplateType.LISTS_AND_CANDIDATES;

    fixture.detectChanges();

    questionListComponent = fixture.debugElement.query(By.css('swp-choose-question-list'));
    expect(questionListComponent).toBeFalsy();
  });
});
