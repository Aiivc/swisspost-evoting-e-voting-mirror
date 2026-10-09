/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { ParagraphContentElement } from '@vp/landing-page-utils-types';
import { RichTextPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-content-element-paragraph',
    imports: [TranslateTextPipe, RichTextPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-paragraph.component.html',
})
export class ContentElementParagraphComponent {
    readonly element = input.required<ParagraphContentElement>();
}
