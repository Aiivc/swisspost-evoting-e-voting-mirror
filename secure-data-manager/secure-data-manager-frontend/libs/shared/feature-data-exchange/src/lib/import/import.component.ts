/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import {
  DropzoneComponent,
  PageActionsComponent,
} from '@sdm/shared-ui-components';
import { RouterLinkNextDirective } from '@sdm/shared-ui-directives';
import { DataExchangeService } from '../data-exchange.service';
import { ProgressComponent } from '@sdm/shared-feature-progress';

type OnChangeFn = (files: File[]) => void;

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
  private onChange?: OnChangeFn;

  constructor(
    private readonly dataExchangeService: DataExchangeService,
    private readonly route: ActivatedRoute,
  ) {
    this.exchangeIndex = this.route.snapshot.data['exchangeIndex'];
  }

  onFileSelected(event: Event) {
    const target = event.target as HTMLInputElement;
    if (target.files && target.files.length > 0) {
      const file = target.files[0];
      this.sdmZipToUpload = [file];
      this.import();
    }
  }

  import() {
    this.dataExchangeService.import(this.sdmZipToUpload[0], this.exchangeIndex);
  }

  removeFileAt(index: number) {
    this.sdmZipToUpload.splice(index, 1);
    if (this.onChange) this.onChange(this.sdmZipToUpload);
  }
}
