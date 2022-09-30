/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {IContestAndContestUserData, IContestUserData, TemplateType} from '@swiss-post/types';

@Component({
  selector: 'swp-review-contest-container',
  templateUrl: './review-contest-container.component.html',
  styleUrls: ['./review-contest-container.component.scss'],
})
export class ReviewContestContainerComponent {
  readonly TemplateType = TemplateType;
  onlyEmptyAnswers = false;

  private _contestAndValues: IContestAndContestUserData | undefined;

  get contestAndValues(): IContestAndContestUserData | undefined {
    return this._contestAndValues;
  }

  @Input() set contestAndValues(contestAndValues: IContestAndContestUserData | undefined) {
    if (contestAndValues) {
      this._contestAndValues = contestAndValues;
      this.onlyEmptyAnswers = this.hasOnlyEmptyAnswers(contestAndValues.contestUserData, contestAndValues.contest.template)
    }
  }

  private hasOnlyEmptyAnswers(contestUserData: IContestUserData, template: string): boolean {
    switch (template) {
      case TemplateType.OPTIONS:
        return contestUserData.questions?.every(question => !question.chosenOption) ?? false;
      case TemplateType.LISTS_AND_CANDIDATES:
        return contestUserData.candidates?.every(candidate => !candidate.candidateId) ?? false;
      default:
        return false;
    }
  }
}
