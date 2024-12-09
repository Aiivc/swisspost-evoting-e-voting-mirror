/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NgbCollapseModule} from '@ng-bootstrap/ng-bootstrap';
import {TranslateModule} from '@ngx-translate/core';
import {UiComponentsModule} from '@vp/ui-components';
import {UiPipesModule} from '@vp/ui-pipes';
import {ListContainerComponent} from './list-container/list-container.component';
import {ListTitleComponent} from './list-title/list-title.component';
import {ListChoiceComponent} from './list-choice/list-choice.component';

@NgModule({
	imports: [
		CommonModule,
		FormsModule,
		ReactiveFormsModule,
		RouterModule,
		NgbCollapseModule,
		TranslateModule,
		UiComponentsModule,
		UiPipesModule,
	],
	declarations: [
		ListContainerComponent,
		ListTitleComponent,
		ListChoiceComponent,
	],
	exports: [
		ListChoiceComponent,
		ListContainerComponent,
		ListTitleComponent
	],
})
export class ListModule {
}
