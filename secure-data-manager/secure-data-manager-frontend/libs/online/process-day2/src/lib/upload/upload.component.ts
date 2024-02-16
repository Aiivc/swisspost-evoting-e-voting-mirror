/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';
import {PageActionsComponent} from '@sdm/shared-ui-components';
import {RouterLinkNextDirective} from '@sdm/shared-ui-directives';
import {ProgressComponent} from '@sdm/shared-feature-progress';
import {UploadService} from './upload.service';

@Component({
  selector: 'sdm-upload',
  standalone: true,
  imports: [
    CommonModule,
    TranslateModule,
    ProgressComponent,
    PageActionsComponent,
    RouterLinkNextDirective,
  ],
  templateUrl: './upload.component.html',
})
export class UploadComponent {
  day = 1;

  constructor(
    readonly route: ActivatedRoute,
    private readonly uploadService: UploadService,
  ) {
    this.day = this.route.snapshot.data['day'];
  }

  upload() {
    this.uploadService.upload(this.day);
  }
}
