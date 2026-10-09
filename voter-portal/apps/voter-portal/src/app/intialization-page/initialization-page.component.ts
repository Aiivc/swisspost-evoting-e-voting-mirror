/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { InitializationActions } from '@vp/voter-portal-ui-state';

@Component({
    selector: 'vp-initialization-page',
    templateUrl: './initialization-page.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslatePipe],
})
export class InitializationPageComponent implements OnInit {
    private readonly route = inject(ActivatedRoute);
    private readonly store = inject(Store);

    ngOnInit(): void {
        const electionEventId = this.route.snapshot.paramMap.get('electionEventId') as string;
        const eGovToken = this.route.snapshot.paramMap.get('eGovToken') ?? undefined;
        const rawRequestId = this.route.snapshot.paramMap.get('requestId');
        const requestId = rawRequestId ? decodeURIComponent(rawRequestId) : undefined;

        this.store.dispatch(
            InitializationActions.initializationLoading({
                electionEventId,
                requestId,
                eGovToken,
            }),
        );
    }
}
