/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {
	NgbAccordionBody,
	NgbAccordionButton,
	NgbAccordionCollapse,
	NgbAccordionDirective,
	NgbAccordionHeader,
	NgbAccordionItem,
	NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap';
import {TranslateModule} from '@ngx-translate/core';
import {UiComponentsModule} from '@vp/ui-components';
import {UiDirectivesModule} from '@vp/ui-directives';
import {UiPipesModule} from '@vp/ui-pipes';
import {CandidateContainerComponent} from './candidate-container/candidate-container.component';
import {CandidateTitleComponent} from './candidate-title/candidate-title.component';
import {CandidateChoiceComponent} from './candidate-choice/candidate-choice.component';

@NgModule({
	imports: [
		CommonModule,
		TranslateModule,
		RouterModule,
		FormsModule,
		NgbTooltipModule,
		UiComponentsModule,
		UiDirectivesModule,
		ReactiveFormsModule,
		NgbAccordionDirective,
		NgbAccordionItem,
		NgbAccordionHeader,
		NgbAccordionButton,
		NgbAccordionCollapse,
		NgbAccordionBody,
		UiPipesModule,
	],
	declarations: [
		CandidateContainerComponent,
		CandidateTitleComponent,
		CandidateChoiceComponent,
	],
	exports: [
		CandidateContainerComponent,
		CandidateTitleComponent,
		CandidateChoiceComponent,
	],
})
export class CandidateModule {
}
