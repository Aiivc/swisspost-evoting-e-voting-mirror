/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Component, Input } from '@angular/core';

@Component({
	selector: 'vp-dynamic-heading',
	standalone: false,
	templateUrl: './dynamic-heading.component.html',
})
export class DynamicHeadingComponent {
	@Input({ required: true }) level!: number;
}
