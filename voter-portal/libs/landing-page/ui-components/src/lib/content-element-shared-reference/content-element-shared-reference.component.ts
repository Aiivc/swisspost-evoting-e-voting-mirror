/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    Component,
    inject,
    input,
    OnDestroy,
    OnInit,
    ChangeDetectionStrategy,
} from '@angular/core';
import { TenantConfigurationService } from '@vp/landing-page-data-access';
import { SharedReferenceContentElement } from '@vp/landing-page-utils-types';
import { combineLatest, Subject, takeUntil } from 'rxjs';

@Component({
    selector: 'vp-content-element-shared-reference',
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-shared-reference.component.html',
})
export class ContentElementSharedReferenceComponent implements OnInit, OnDestroy {
    readonly element = input.required<SharedReferenceContentElement>();

    private readonly configurationService: TenantConfigurationService = inject(
        TenantConfigurationService,
    );
    private readonly destroy$ = new Subject<void>();

    ngOnInit(): void {
        combineLatest([this.configurationService.getShared()])
            .pipe(takeUntil(this.destroy$))
            .subscribe(([shared]) => {
                const sharedElement = shared.find(e => e.id === this.element().id);
                this.element().contentElements = sharedElement ? sharedElement.contentElements : [];
            });
    }

    ngOnDestroy(): void {
        this.destroy$.next();
        this.destroy$.complete();
    }
}
