/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { StepContentElement } from '@vp/landing-page-utils-types';
import { DynamicHeadingComponent } from '@vp/shared-ui-components';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { ContentElementContainerComponent } from '../content-element-container/content-element-container.component';

@Component({
    selector: 'vp-content-element-step',
    imports: [TranslateTextPipe, DynamicHeadingComponent, ContentElementContainerComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-step.component.html',
})
export class ContentElementStepComponent {
    readonly index = input.required<number>();
    readonly element = input.required<StepContentElement>();
}
