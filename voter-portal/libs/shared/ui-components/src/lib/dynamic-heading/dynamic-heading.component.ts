/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, input } from '@angular/core';

@Component({
	selector: 'vp-dynamic-heading',
	imports: [NgTemplateOutlet],
	templateUrl: './dynamic-heading.component.html',
})
export class DynamicHeadingComponent {
	readonly level = input.required<number>();
}
