/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {IContestAndContestUserData} from '@swiss-post/types';

@Component({
  selector: 'swp-review-questions',
  templateUrl: './review-questions.component.html',
  styleUrls: ['./review-questions.component.scss'],
})
export class ReviewQuestionsComponent {
  @Input() contestAndValues: IContestAndContestUserData | undefined;
}
