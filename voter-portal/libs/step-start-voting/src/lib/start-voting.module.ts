/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {NgModule} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NgbDatepickerModule} from '@ng-bootstrap/ng-bootstrap';
import {TranslateModule} from '@ngx-translate/core';
import {UiComponentsModule} from '@vp/ui-components';
import {SharedStateModule} from '@vp/ui-state';
import {NgxMaskDirective, provideNgxMask} from 'ngx-mask';
import {ExtendedFactorComponent} from './extended-factor/extended-factor.component';
import {StartVotingRoutingModule} from './start-voting-routing.module';
import {StartVotingComponent} from './start-voting/start-voting.component';
import {UiDirectivesModule} from '@vp/ui-directives';

@NgModule({
	imports: [
		CommonModule,
		StartVotingRoutingModule,
		SharedStateModule,
		ReactiveFormsModule,
		NgbDatepickerModule,
		UiComponentsModule,
		TranslateModule,
		FormsModule,
		NgxMaskDirective,
		UiDirectivesModule,
	],
	declarations: [StartVotingComponent, ExtendedFactorComponent],
	providers: [provideNgxMask({ validation: false })],
})
export class StartVotingModule {}
