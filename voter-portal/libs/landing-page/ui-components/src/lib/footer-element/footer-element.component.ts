/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import {
    FooterElement,
    isFooterContentFooterElements,
    isFooterLinkFooterElements,
    isHeadingFooterElement,
    isLinkFooterElement,
    isParagraphFooterElement,
} from '@vp/landing-page-utils-types';
import { ContentElementHeadingComponent } from '../content-element-heading/content-element-heading.component';
import { ContentElementLinkComponent } from '../content-element-link/content-element-link.component';
import { ContentElementParagraphComponent } from '../content-element-paragraph/content-element-paragraph.component';

@Component({
    selector: 'vp-footer-element',
    imports: [
        ContentElementLinkComponent,
        ContentElementHeadingComponent,
        ContentElementParagraphComponent,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './footer-element.component.html',
})
export class FooterElementComponent {
    readonly footerElement = input.required<FooterElement>();
    protected readonly isFooterContentFooterElements = isFooterContentFooterElements;
    protected readonly isFooterLinkFooterElements = isFooterLinkFooterElements;
    protected readonly isLinkFooterElement = isLinkFooterElement;
    protected readonly isHeadingFooterElement = isHeadingFooterElement;
    protected readonly isParagraphFooterElement = isParagraphFooterElement;
}
