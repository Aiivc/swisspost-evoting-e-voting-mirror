/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {TranslateModule} from '@ngx-translate/core';
import {CandidateModule} from '@vp/feature-candidate';
import {ListModule} from '@vp/feature-list';
import {QuestionModule} from '@vp/feature-question';
import {UiComponentsModule} from '@vp/ui-components';
import {ReviewRoutingModule} from './review-routing.module';
import {ReviewComponent} from './review/review.component';
import {ReviewVoteComponent} from './review-vote/review-vote.component';
import {ReviewVoteQuestionComponent} from './review-vote-question/review-vote-question.component';
import {ReviewElectionGroupComponent} from './review-election-group/review-election-group.component';
import {ReviewElectionComponent} from './review-election/review-election.component';
import {SendVoteModalComponent} from './send-vote-modal/send-vote-modal.component';
import {UiDirectivesModule} from '@vp/ui-directives';
import {UiPipesModule} from '@vp/ui-pipes';

@NgModule({
	imports: [
		CommonModule,
		TranslateModule,
		ReviewRoutingModule,
		QuestionModule,
		CandidateModule,
		ListModule,
		UiComponentsModule,
		UiDirectivesModule,
		UiPipesModule,
	],
	declarations: [
		ReviewComponent,
		ReviewVoteComponent,
		ReviewVoteQuestionComponent,
		ReviewElectionGroupComponent,
		ReviewElectionComponent,
		SendVoteModalComponent,
	],
})
export class ReviewModule {
}
