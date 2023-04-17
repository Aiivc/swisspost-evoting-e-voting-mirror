/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { ErrorStatus } from './error-status';

type OvApiNumberOfAttemptsError = {
  numberOfRemainingAttempts: number;
};

type OvApiShortValidationError = {
  errorStatus: string;
}

type OvApiValidationError = {
  validationError: { validationErrorType: string; errorArgs?: string[] };
  httpStatus: number;
};

export class BackendError extends Error {
  errorStatus: string = ErrorStatus.Default;
  numberOfRemainingAttempts?: number;

  constructor(error?: unknown) {
    super(`Backend Error: ${error}`);

    if (typeof error === 'number') {
      this.parseNumberError(error);
    }

    if (error && typeof error === 'object') {
      if ('numberOfRemainingAttempts' in error) {
        this.numberOfRemainingAttempts = (error as OvApiNumberOfAttemptsError).numberOfRemainingAttempts;
        this.errorStatus = ErrorStatus.ExtendedFactorInvalid;
      }

      if ('errorStatus' in error) {
        this.errorStatus = (error as OvApiShortValidationError).errorStatus;
      }

      if ('validationError' in error) {
        this.parseValidationError(error as OvApiValidationError);
      }
    }
  }

  private parseNumberError(error: number): void {
    switch (error) {
      case 0:
        this.errorStatus = ErrorStatus.ConnectionError;
        break;
      case 401:
        this.errorStatus = ErrorStatus.ExtendedFactorInvalid;
        break;
      case 403:
        this.errorStatus = ErrorStatus.AuthenticationAttemptsExceeded;
        break;
      case 404:
        this.errorStatus = ErrorStatus.StartVotingKeyInvalid;
    }
  }

  private parseValidationError(error: OvApiValidationError): void {
    const { validationErrorType, errorArgs } = error.validationError;

    this.errorStatus = validationErrorType;

    if (this.errorStatus === ErrorStatus.ConfirmationKeyInvalid && errorArgs?.length) {
      this.numberOfRemainingAttempts = parseInt(errorArgs[0]);
    }
  }
}
