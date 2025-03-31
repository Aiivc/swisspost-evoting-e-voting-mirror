/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {NgbAccordionModule} from '@ng-bootstrap/ng-bootstrap';
import {TranslateModule} from '@ngx-translate/core';
import {UiPipesModule} from '@vp/ui-pipes';
import {BackendErrorComponent} from './backend-error/backend-error.component';
import {ClearableInputComponent} from './clearable-input/clearable-input.component';
import {ContestAccordionComponent} from './contest-accordion/contest-accordion.component';
import {IconComponent} from './icon/icon.component';
import {UiDirectivesModule} from '@vp/ui-directives';
import {FooterComponentComponent} from './footer/footer.component';
import {RouterLink} from "@angular/router";

@NgModule({
	imports: [
		CommonModule,
		NgbAccordionModule,
		TranslateModule,
		UiDirectivesModule,
		UiPipesModule,
		RouterLink,
	],
	declarations: [
		IconComponent,
		BackendErrorComponent,
		ContestAccordionComponent,
		ClearableInputComponent,
		FooterComponentComponent,
	],
	exports: [
		IconComponent,
		BackendErrorComponent,
		ContestAccordionComponent,
		ClearableInputComponent,
		FooterComponentComponent,
	],
})
export class UiComponentsModule {
}
