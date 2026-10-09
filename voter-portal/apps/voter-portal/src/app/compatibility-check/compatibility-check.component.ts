/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AsyncPipe } from '@angular/common';
import { Component, inject, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { BackendService } from '@vp/voter-portal-data-access';
import { from, Observable } from 'rxjs';
import { map, take } from 'rxjs/operators';

@Component({
    selector: 'vp-compatibility-check',
    templateUrl: './compatibility-check.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [AsyncPipe, TranslatePipe],
})
export class CompatibilityCheckComponent implements OnInit {
    private readonly backendService = inject(BackendService);

    isBrowserCompatible$!: Observable<boolean>;

    ngOnInit(): void {
        this.isBrowserCompatible$ = from(this.backendService.isBrowserCompatible()).pipe(
            take(1),
            map(isBrowserCompatible => isBrowserCompatible),
        );
    }
}
