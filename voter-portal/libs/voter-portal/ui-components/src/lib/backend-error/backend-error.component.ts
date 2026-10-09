/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AsyncPipe } from '@angular/common';
import {
    Component,
    inject,
    input,
    OnDestroy,
    OnInit,
    ChangeDetectionStrategy,
} from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { getBackendError, getLoading } from '@vp/voter-portal-ui-state';
import {
    BackendError,
    ErrorStatus,
    ExtendedAuthenticationFactorType,
    Nullable,
} from '@vp/voter-portal-util-types';
import { RichTextPipe } from 'e-voting-libraries-ui-kit';
import { Observable, Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';

function matches(error: BackendError, errorMessages: ErrorStatus | ErrorStatus[]): boolean {
    return typeof errorMessages === 'string'
        ? error.errorStatus === errorMessages
        : errorMessages.includes(error.errorStatus as ErrorStatus);
}

@Component({
    selector: 'vp-backenderror',
    templateUrl: './backend-error.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslationListDirective, AsyncPipe, TranslatePipe, RichTextPipe],
})
export class BackendErrorComponent implements OnInit, OnDestroy {
    readonly translate = inject(TranslateService);
    private readonly configuration = inject(ConfigurationService);
    private readonly store = inject(Store);

    readonly exclude = input<ErrorStatus | ErrorStatus[]>([]);
    readonly includeOnly = input<ErrorStatus | ErrorStatus[]>(Object.values(ErrorStatus));
    readonly alertId = input<string>();
    readonly isStartBlocked = input<boolean>(false);
    loading$: Observable<boolean> = this.store.select(getLoading);
    error: Nullable<BackendError>;
    private subscription$!: Subscription;

    public ngOnInit(): void {
        this.subscription$ = this.store
            .select(getBackendError)
            .pipe(
                filter(error => {
                    return (
                        !error ||
                        (matches(error, this.includeOnly()) && !matches(error, this.exclude()))
                    );
                }),
            )
            .subscribe(error => {
                this.error = error ?? undefined;
            });
    }

    public ngOnDestroy(): void {
        this.subscription$.unsubscribe();
    }

    getErrorMessageKey({ errorStatus }: BackendError) {
        switch (errorStatus) {
            case ErrorStatus.StartVotingKeyInvalid:
            case ErrorStatus.BallotBoxEnded:
            case ErrorStatus.BallotBoxNotStarted:
            case ErrorStatus.BallotBoxMixed:
            case ErrorStatus.AuthenticationAttemptsExceeded:
            case ErrorStatus.VotingCardBlocked:
            case ErrorStatus.ConnectionError:
            case ErrorStatus.ConfirmationKeyIncorrect:
            case ErrorStatus.ConfirmationKeyInvalid:
            case ErrorStatus.ConfirmationAttemptsExceeded:
            case ErrorStatus.VoteInvalid:
                return `backenderror.${errorStatus}`;
            case ErrorStatus.TimestampMisaligned:
                return 'pagenotfound.VOTING_CLIENT_TIME_ERROR.message';
            case ErrorStatus.ExtendedFactorInvalid:
                return this.getExtendedFactorInvalidKey(errorStatus);
            default:
                return `backenderror.${ErrorStatus.Default}`;
        }
    }

    private getExtendedFactorInvalidKey(errorStatus: ErrorStatus): string {
        const factorType = this.configuration.extendedAuthenticationFactorType;

        if (factorType === ExtendedAuthenticationFactorType.EGovToken) {
            return this.isStartBlocked()
                ? `backenderror.${errorStatus}.${factorType.toLowerCase()}.blocked`
                : `backenderror.${errorStatus}.${factorType.toLowerCase()}`;
        }

        const attemptsSuffix = this.getAttemptsSuffix(
            this.error?.numberOfRemainingAttempts,
            this.isStartBlocked(),
        );
        return `backenderror.${errorStatus}.${factorType.toLowerCase()}.${attemptsSuffix}`;
    }

    private getAttemptsSuffix(
        remainingAttempts: number | undefined,
        isStartBlocked: boolean | undefined,
    ): string {
        if (isStartBlocked) {
            return 'blocked';
        } else if (remainingAttempts === 4) {
            return '1';
        } else if (remainingAttempts !== undefined && remainingAttempts >= 1) {
            return '2';
        } else {
            return '3';
        }
    }
}
