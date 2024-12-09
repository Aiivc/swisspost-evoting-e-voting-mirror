/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {TranslateModule} from '@ngx-translate/core';
import {UiPipesModule} from '@vp/ui-pipes';

import {LegalTermsComponent} from './legal-terms/legal-terms.component';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';

@NgModule({
	imports: [
		CommonModule,
		TranslateModule,
		UiPipesModule,
		FormsModule,
		ReactiveFormsModule,
	],
	declarations: [LegalTermsComponent],
	exports: [LegalTermsComponent],
})
export class LegalTermsModule {}
