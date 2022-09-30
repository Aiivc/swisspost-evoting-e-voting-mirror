/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {TranslateService} from '@ngx-translate/core';

import {BackendError, ITranslatePlaceholderObject} from '@swiss-post/types';
import {PlaceholderService} from '../../placeholder/placeholder.service';

@Component({
  selector: 'swp-backenderror',
  templateUrl: './backend-error.component.html',
  styleUrls: ['./backend-error.component.scss'],
})
export class BackendErrorComponent {
  @Input() error: BackendError | null | undefined;
  placeholderValues: ITranslatePlaceholderObject | undefined;

  get translateArgs(): object {
    const retries = this.error
      ? {retries: this.error.numberOfRemainingAttempts}
      : {};
    return {...(this.placeholders.currentValue ?? {}), ...retries};
  }

  constructor(
    public readonly translate: TranslateService,
    public readonly placeholders: PlaceholderService
  ) {
  }
}
