/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { NgbAccordionModule, NgbModalModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule } from '@ngx-translate/core';
import { SharedConfigurationModule } from '@swiss-post/shared/configuration';
import { SharedIconsModule } from '@swiss-post/shared/icons';
import { AccordionAccessibilityDirective } from './accordion/accordion-accessibility.directive';
import { ContestAccordionComponent } from './accordion/contest-accordion/contest-accordion.component';
import { BackendErrorComponent } from './backend-error/backend-error.component';
import { ClearableInputComponent } from './clearable-input/clearable-input.component';
import { ConditionallyDescribedByDirective } from './conditionally-described-by.directive';
import { ConfirmationModalComponent } from './confirmation/confirmation-modal/confirmation-modal.component';
import { FAQModalComponent } from './faq/faq-modal/faq-modal.component';
import { MarkdownPipe } from './markdown/markdown.pipe';
import { MultilineInputDirective } from './multiline-input/multiline-input.directive';
import { MultilineMaskDirective } from './multiline-input/multiline-mask.directive';
import { ParagraphsDirective } from './paragraphs/paragraphs.directive';
import { ProgressModalComponent } from './progress/progress-modal/progress-modal.component';

@NgModule({
  imports: [
    CommonModule,
    RouterModule,
    TranslateModule,
    NgbModalModule,
    NgbAccordionModule,
    SharedIconsModule,
    SharedConfigurationModule,
  ],
  declarations: [
    FAQModalComponent,
    BackendErrorComponent,
    ProgressModalComponent,
    MarkdownPipe,
    ContestAccordionComponent,
    ClearableInputComponent,
    ConfirmationModalComponent,
    ParagraphsDirective,
    AccordionAccessibilityDirective,
    ConditionallyDescribedByDirective,
    MultilineInputDirective,
    MultilineMaskDirective,
  ],
  exports: [
    FAQModalComponent,
    BackendErrorComponent,
    ProgressModalComponent,
    MarkdownPipe,
    ContestAccordionComponent,
    ClearableInputComponent,
    ConfirmationModalComponent,
    ParagraphsDirective,
    AccordionAccessibilityDirective,
    ConditionallyDescribedByDirective,
    MultilineInputDirective,
    MultilineMaskDirective,
  ],
})
export class SharedUiModule {
}
