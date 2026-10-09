/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { HashContentElement } from '@vp/landing-page-utils-types';

@Component({
    selector: 'vp-content-element-hashes',
    imports: [TranslatePipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-hashes.component.html',
})
export class ContentElementHashesComponent {
    readonly element = input.required<HashContentElement[]>();
}
