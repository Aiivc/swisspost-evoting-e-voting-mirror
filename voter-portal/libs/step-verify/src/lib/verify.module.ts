/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {TranslateModule} from '@ngx-translate/core';
import {CandidateModule} from '@vp/feature-candidate';
import {ListModule} from '@vp/feature-list';
import {QuestionModule} from '@vp/feature-question';
import {UiComponentsModule} from '@vp/ui-components';
import {VerifyComponent} from './verify/verify.component';
import {UiDirectivesModule} from '@vp/ui-directives';
import {UiPipesModule} from '@vp/ui-pipes';
import {VerifyVoteComponent} from './verify-vote/verify-vote.component';
import {VerifyVoteQuestionComponent} from './verify-vote-question/verify-vote-question.component';
import {VerifyElectionGroupComponent} from './verify-election-group/verify-election-group.component';
import {VerifyElectionComponent} from './verify-election/verify-election.component';
import {RouterLink} from '@angular/router';
import {ModalInvalidCodesComponent} from './modal-invalid-codes/modal-invalid-codes.component';

@NgModule({
	imports: [
		CandidateModule,
		CommonModule,
		ListModule,
		QuestionModule,
		TranslateModule,
		UiComponentsModule,
		UiDirectivesModule,
		UiPipesModule,
		RouterLink,
	],
	declarations: [
		VerifyComponent,
		VerifyVoteComponent,
		VerifyVoteQuestionComponent,
		VerifyElectionGroupComponent,
		VerifyElectionComponent,
		ModalInvalidCodesComponent,
	],
})
export class VerifyModule {
}
