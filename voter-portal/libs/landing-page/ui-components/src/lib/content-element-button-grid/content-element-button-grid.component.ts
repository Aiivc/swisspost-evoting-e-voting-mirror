/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { ButtonGridContentElement } from '@vp/landing-page-utils-types';
import { ContentElementButtonComponent } from '../content-element-button/content-element-button.component';

@Component({
    selector: 'vp-content-element-button-grid',
    imports: [ContentElementButtonComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-button-grid.component.html',
})
export class ContentElementButtonGridComponent {
    readonly element = input.required<ButtonGridContentElement>();
}
