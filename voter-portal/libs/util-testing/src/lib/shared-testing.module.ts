/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {TranslationListTestingDirective} from './directives/translation-list-testing.directive';

@NgModule({
	declarations: [TranslationListTestingDirective],
	imports: [CommonModule],
	exports: [TranslationListTestingDirective],
})
export class SharedTestingModule {
}
