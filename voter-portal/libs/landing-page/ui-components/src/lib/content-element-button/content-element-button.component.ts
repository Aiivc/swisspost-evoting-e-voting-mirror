/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import { ButtonItemContentElement } from '@vp/landing-page-utils-types';
import { ContentElementLinkComponent } from '../content-element-link/content-element-link.component';

@Component({
    selector: 'vp-content-element-button',
    imports: [NgTemplateOutlet, ContentElementLinkComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-button.component.html',
})
export class ContentElementButtonComponent {
    readonly element = input.required<ButtonItemContentElement>();
    readonly secondary = input<boolean>(false);
    readonly grid = input<boolean>(false);
    readonly disabled = input<boolean>(false);
}
