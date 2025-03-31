/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ReactiveFormsModule} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {NgbAccordionModule, NgbCollapseModule} from '@ng-bootstrap/ng-bootstrap';
import {ResultsModalComponent} from "@sdm/shared-feature-results";
import {ResultsVoteComponent} from "./results-vote/results-vote.component";
import {UiPipesModule} from "@sdm/shared-ui-pipes";
import {ResultsVoteQuestionComponent} from "./results-vote-question/results-vote-question.component";
import {ResultsElectionListsComponent} from "./results-election-lists/results-election-lists.component";
import {ResultsNumberComponent} from "./results-number/results-number.component";
import {ResultsElectionComponent} from "./results-election/results-election.component";
import {ResultsElectionWriteInsComponent} from "./results-election-write-ins/results-election-write-ins.component";

@NgModule({
	imports: [
		CommonModule,
		ReactiveFormsModule,
		UiPipesModule,
		TranslateModule,
		NgbAccordionModule,
		TranslateModule,
		NgbCollapseModule
	],
	declarations: [
		ResultsModalComponent,
		ResultsVoteComponent,
		ResultsVoteQuestionComponent,
		ResultsElectionListsComponent,
		ResultsElectionComponent,
		ResultsNumberComponent,
		ResultsElectionWriteInsComponent
	],
	exports: [ResultsModalComponent]
})
export class FeatureResultsModule {
}
