/*
 * Copyright 2022 by Swiss Post, Information Technology
 */
import {Pipe, PipeTransform} from '@angular/core';
import {ConfigurationService} from '@swiss-post/shared/configuration';
import {BackendError, ErrorMessage} from '@swiss-post/types';

@Pipe({
  name: 'errorMessage',
})
export class ErrorMessagePipe implements PipeTransform {
  public constructor(
    private readonly configurationService: ConfigurationService,
  ) {
  }

  transform(error: BackendError | null | undefined): string {
    let key = 'default';

    if (error && error.validationErrorMsg) {
      switch (error.validationErrorMsg) {
        case ErrorMessage.ELECTION_OVER_DATE:
        case ErrorMessage.AUTH_TOKEN_EXPIRED:
        case ErrorMessage.ELECTION_NOT_STARTED:
        case ErrorMessage.ERROR_NORETRIES:
        case ErrorMessage.INACTIVE_KEY:
        case ErrorMessage.CONNECTION_ERROR:
        case ErrorMessage.WRONG_BALLOT_CASTING_KEY_FORMAT:
        case ErrorMessage.WRONG_BALLOT_CASTING_KEY:
        case ErrorMessage.BCK_ATTEMPTS_EXCEEDED:
        case ErrorMessage.VALIDATION_ERROR:
          key = error.validationErrorMsg;
          break;
        case ErrorMessage.ERROR_RETRY:
          key = `ERROR_RETRY.${this.configurationService.configuration?.identification}`;
          break;
      }
    }
    return `backenderror.${key}`;
  }
}
