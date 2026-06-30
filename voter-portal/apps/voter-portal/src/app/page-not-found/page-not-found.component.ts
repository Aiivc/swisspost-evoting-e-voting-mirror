/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { getBackendError } from '@vp/voter-portal-ui-state';
import {
	BackendError,
	ErrorStatus,
	Nullable,
} from '@vp/voter-portal-util-types';
import { filter } from 'rxjs/operators';

@Component({
	selector: 'vp-page-not-found',
	templateUrl: './page-not-found.component.html',
	imports: [IconComponent, TranslatePipe],
})
export class PageNotFoundComponent implements OnInit {
	private readonly store = inject(Store);
	private readonly destroyRef: DestroyRef = inject(DestroyRef);
	error: Nullable<BackendError>;

	public ngOnInit(): void {
		this.store
			.select(getBackendError)
			.pipe(
				takeUntilDestroyed(this.destroyRef),
				filter((error) => {
					return (
						!error || error?.errorStatus === ErrorStatus.VotingClientTimeError
					);
				}),
			)
			.subscribe((error) => {
				this.error = error ?? undefined;
			});
	}
}
