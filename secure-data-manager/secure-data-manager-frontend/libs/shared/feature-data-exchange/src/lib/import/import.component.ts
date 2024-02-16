/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';
import {
  DropzoneComponent,
  PageActionsComponent,
} from '@sdm/shared-ui-components';
import {RouterLinkNextDirective} from '@sdm/shared-ui-directives';
import {DataExchangeService} from '../data-exchange.service';
import {ProgressComponent} from "@sdm/shared-feature-progress";

@Component({
  selector: 'sdm-import',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    DropzoneComponent,
    TranslateModule,
    PageActionsComponent,
    RouterLinkNextDirective,
    ProgressComponent,
  ],
  templateUrl: './import.component.html',
})
export class ImportComponent {
  exchangeIndex = '';
  sdmZipToUpload: File[] = [];

  constructor(
    private readonly dataExchangeService: DataExchangeService,
    private readonly route: ActivatedRoute,
  ) {
    this.exchangeIndex = this.route.snapshot.data['exchangeIndex'];
  }

  get isImportDisabled(): boolean {
    return this.sdmZipToUpload.length < 1;
  }

  import() {
    this.dataExchangeService.import(this.sdmZipToUpload[0], this.exchangeIndex);
  }
}
