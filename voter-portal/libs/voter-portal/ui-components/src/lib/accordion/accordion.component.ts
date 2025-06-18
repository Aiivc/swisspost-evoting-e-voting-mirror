/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Component, Input } from '@angular/core';

type NgClass = string | string[] | Set<string> | { [className: string]: any };

@Component({
	selector: 'vp-accordion',
	standalone: false,
	templateUrl: './accordion.component.html',
})
export class AccordionComponent {
	@Input({ required: true }) headingLevel!: number;
	@Input() containerClass?: NgClass;
	@Input() bodyClass?: NgClass;
}
