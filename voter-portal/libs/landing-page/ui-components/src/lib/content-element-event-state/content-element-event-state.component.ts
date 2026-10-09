/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { EventStateContentElement } from '@vp/landing-page-utils-types';
import { RichTextPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-content-element-event-state',
    imports: [RichTextPipe, TranslateTextPipe, NgClass],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-event-state.component.html',
})
export class ContentElementEventStateComponent {
    readonly element = input.required<EventStateContentElement>();
}
