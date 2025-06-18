/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule } from '@ngx-translate/core';
import { UiDirectivesModule } from '@vp/ui-directives';
import { BackendErrorComponent } from './backend-error/backend-error.component';
import { ClearableInputComponent } from './clearable-input/clearable-input.component';
import { FooterComponentComponent } from './footer/footer.component';
import { IconComponent } from './icon/icon.component';
import { AnswerComponent } from './answer/answer.component';
import { AccordionVoteComponent } from './accordion-vote/accordion-vote.component';
import { AccordionElectionComponent } from './accordion-election/accordion-election.component';
import { AccordionComponent } from './accordion/accordion.component';
import { DynamicHeadingComponent } from './dynamic-heading/dynamic-heading.component';
import { AnswerCandidateComponent } from './answer-candidate/answer-candidate.component';
import { AnswerListComponent } from './answer-list/answer-list.component';
import { ModalInvalidCodesComponent } from './modal-invalid-codes/modal-invalid-codes.component';
import {
	ConcatPipe,
	MarkdownPipe,
	SortByPipe,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@NgModule({
	imports: [
		CommonModule,
		NgbAccordionModule,
		TranslateModule,
		UiDirectivesModule,
		RouterLink,
		ReactiveFormsModule,
		TranslateTextPipe,
		MarkdownPipe,
		SortByPipe,
		ConcatPipe,
	],
	declarations: [
		IconComponent,
		BackendErrorComponent,
		ClearableInputComponent,
		FooterComponentComponent,
		AnswerComponent,
		AnswerCandidateComponent,
		AnswerListComponent,
		AccordionComponent,
		AccordionVoteComponent,
		AccordionElectionComponent,
		DynamicHeadingComponent,
		ModalInvalidCodesComponent,
	],
	exports: [
		IconComponent,
		BackendErrorComponent,
		ClearableInputComponent,
		FooterComponentComponent,
		AnswerComponent,
		AnswerCandidateComponent,
		AnswerListComponent,
		AccordionVoteComponent,
		AccordionElectionComponent,
		ModalInvalidCodesComponent,
	],
})
export class UiComponentsModule {}
