/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input } from '@angular/core';
import { AccordionContentElement } from '@vp/landing-page-utils-types';
import { AccordionComponent, IconComponent } from '@vp/shared-ui-components';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-content-element-accordion',
	imports: [TranslateTextPipe, AccordionComponent, IconComponent],
	templateUrl: './content-element-accordion.component.html',
})
export class ContentElementAccordionComponent {
	readonly element = input.required<AccordionContentElement>();
}
