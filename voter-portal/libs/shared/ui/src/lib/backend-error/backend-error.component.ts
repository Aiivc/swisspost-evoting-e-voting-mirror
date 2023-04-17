/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Component, Input } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslateService } from '@ngx-translate/core';
import { ConfigurationService } from '@swiss-post/shared/configuration';
import { getBackendError, getLoading } from '@swiss-post/shared/state';
import { BackendError, ErrorStatus } from '@swiss-post/types';
import { Observable } from 'rxjs';
import { filter } from 'rxjs/operators';

function matches(error: BackendError, errorMessages: ErrorStatus | ErrorStatus[]): boolean {
  return typeof errorMessages === 'string'
    ? error.errorStatus === errorMessages
    : errorMessages.includes(error.errorStatus as ErrorStatus);
}

@Component({
  selector: 'swp-backenderror',
  templateUrl: './backend-error.component.html',
  styleUrls: [ './backend-error.component.scss' ],
})
export class BackendErrorComponent {
  @Input() exclude: ErrorStatus | ErrorStatus[] = [];
  @Input() includeOnly: ErrorStatus | ErrorStatus[] = Object.values(ErrorStatus);
  @Input() alertId: string | undefined;
  loading$: Observable<boolean> = this.store.select(getLoading);
  error$: Observable<BackendError | null | undefined>;

  constructor(
    public readonly translate: TranslateService,
    private readonly configuration: ConfigurationService,
    private readonly store: Store,
  ) {
    this.error$ = this.store.select(getBackendError)
      .pipe(
        filter(error => {
          return !error || (matches(error, this.includeOnly) && !matches(error, this.exclude));
        }),
      );
  }

  getErrorMessageKey({ errorStatus }: BackendError) {
    switch (errorStatus) {
      case ErrorStatus.StartVotingKeyInvalid:
      case ErrorStatus.BallotBoxEnded:
      case ErrorStatus.BallotBoxNotStarted:
      case ErrorStatus.AuthenticationAttemptsExceeded:
      case ErrorStatus.VotingCardBlocked:
      case ErrorStatus.ConnectionError:
      case ErrorStatus.ConfirmationKeyInvalid:
      case ErrorStatus.ConfirmationAttemptsExceeded:
      case ErrorStatus.VoteInvalid:
        return `backenderror.${errorStatus}`;
      case ErrorStatus.ExtendedFactorInvalid:
        return `backenderror.${errorStatus}.${this.configuration.identification}`;
      default:
        return `backenderror.${ErrorStatus.Default}`;
    }
  }
}
