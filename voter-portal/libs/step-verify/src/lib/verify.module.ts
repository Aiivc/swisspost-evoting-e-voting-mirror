/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {ReactiveFormsModule} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {CandidateModule} from '@vp/feature-candidate';
import {ListModule} from '@vp/feature-list';
import {QuestionModule} from '@vp/feature-question';
import {UiComponentsModule} from '@vp/ui-components';
import {NgxMaskDirective, provideNgxMask} from 'ngx-mask';
import {VerifyRoutingModule} from './verify-routing-module';
import {VerifyComponent} from './verify/verify.component';
import {UiDirectivesModule} from '@vp/ui-directives';
import {UiPipesModule} from '@vp/ui-pipes';
import {VerifyVoteComponent} from './verify-vote/verify-vote.component';
import {VerifyVoteQuestionComponent} from './verify-vote-question/verify-vote-question.component';
import {VerifyElectionGroupComponent} from './verify-election-group/verify-election-group.component';
import {VerifyElectionComponent} from './verify-election/verify-election.component';

@NgModule({
	imports: [
		// Warning, the order of the dependencies is important !
		// If the NgxMaskDirective is put 'at the wrong place', the input place older of textarea is not display when user input something.
		CandidateModule,
		CommonModule,
		ListModule,
		NgxMaskDirective,
		QuestionModule,
		ReactiveFormsModule,
		TranslateModule,
		UiComponentsModule,
		UiDirectivesModule,
		VerifyRoutingModule,
		UiPipesModule,
	],
	declarations: [
		VerifyComponent,
		VerifyVoteComponent,
		VerifyVoteQuestionComponent,
		VerifyElectionGroupComponent,
		VerifyElectionComponent,
	],
	providers: [provideNgxMask({validation: false})],
})
export class VerifyModule {
}
