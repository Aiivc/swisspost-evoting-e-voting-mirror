/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { HeadingContentElement } from '@vp/landing-page-utils-types';
import { DynamicHeadingComponent } from '@vp/shared-ui-components';
import { RichTextPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-content-element-heading',
    imports: [TranslateTextPipe, DynamicHeadingComponent, RichTextPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-heading.component.html',
})
export class ContentElementHeadingComponent {
    readonly element = input.required<HeadingContentElement>();
}
