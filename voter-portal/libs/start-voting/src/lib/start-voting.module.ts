/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ReactiveFormsModule} from '@angular/forms';
import {InputMaskModule} from '@ngneat/input-mask';
import {SharedIconsModule} from '@swiss-post/shared/icons';
import {SharedUiModule} from '@swiss-post/shared/ui';

import {StartVotingComponent} from './start-voting/start-voting.component';
import {StartVotingRoutingModule} from './start-voting-routing.module';
import {SharedStateModule} from '@swiss-post/shared/state';
import {TranslateModule} from '@ngx-translate/core';
import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {IdentificationComponent} from './identification/identification.component';

@NgModule({
  imports: [
    CommonModule,
    StartVotingRoutingModule,
    SharedStateModule,
    ReactiveFormsModule,
    InputMaskModule,
    SharedIconsModule,
    SharedUiModule,
    TranslateModule,
    NgbModule,
  ],
  declarations: [StartVotingComponent, IdentificationComponent],
})
export class StartVotingModule {
}
