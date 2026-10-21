/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { ContainerContentElement } from '@vp/landing-page-utils-types';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-content-element-container',
    imports: [TranslateTextPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-container.component.html',
})
export class ContentElementContainerComponent {
    readonly element = input<ContainerContentElement>();
}
