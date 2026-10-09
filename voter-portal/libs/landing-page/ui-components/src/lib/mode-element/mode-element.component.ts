/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, ChangeDetectionStrategy } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { TenantConfigurationService } from '@vp/landing-page-data-access';
import { ModeElement } from '@vp/landing-page-utils-types';
import { Subject } from 'rxjs';
import { ContentElementComponent } from '../content-element/content-element.component';

@Component({
    selector: 'vp-mode-element',
    imports: [ContentElementComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './mode-element.component.html',
})
export class ModeElementComponent {
    element!: ModeElement;

    private readonly configurationService: TenantConfigurationService = inject(
        TenantConfigurationService,
    );
    private readonly destroy$ = new Subject<void>();

    constructor() {
        this.configurationService
            .getMode()
            .pipe(takeUntilDestroyed())
            .subscribe(mode => {
                this.element = mode || ({} as ModeElement);
            });
    }
}
