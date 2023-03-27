/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {IContestVerifyData} from '@swiss-post/types';

@Component({
  selector: 'swp-verify-questions',
  templateUrl: './verify-questions.component.html',
  styleUrls: ['./verify-questions.component.scss'],
})
export class VerifyQuestionsComponent {
  @Input() contestVerifyData: IContestVerifyData | undefined;
}
