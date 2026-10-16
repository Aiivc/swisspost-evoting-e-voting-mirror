/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, DestroyRef, inject, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { getBackendError } from '@vp/voter-portal-ui-state';
import { BackendError, ErrorStatus, Nullable } from '@vp/voter-portal-util-types';
import { fromEvent } from 'rxjs';
import { filter } from 'rxjs/operators';

@Component({
    selector: 'vp-page-not-found',
    templateUrl: './page-not-found.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [IconComponent, TranslatePipe],
})
export class PageNotFoundComponent implements OnInit {
    private readonly store = inject(Store);
    private readonly destroyRef: DestroyRef = inject(DestroyRef);
    error: Nullable<BackendError>;

    public ngOnInit(): void {
        if (typeof window !== 'undefined') {
            // Keep user on the error page and block browser back/forward navigation.
            globalThis.history.pushState(null, '', globalThis.location.href);
            fromEvent(globalThis, 'popstate')
                .pipe(takeUntilDestroyed(this.destroyRef))
                .subscribe(() => {
                    globalThis.history.pushState(null, '', globalThis.location.href);
                });
        }

        this.store
            .select(getBackendError)
            .pipe(
                takeUntilDestroyed(this.destroyRef),
                filter(error => {
                    return !error || error?.errorStatus === ErrorStatus.VotingClientTimeError;
                }),
            )
            .subscribe(error => {
                this.error = error ?? undefined;
            });
    }
}
