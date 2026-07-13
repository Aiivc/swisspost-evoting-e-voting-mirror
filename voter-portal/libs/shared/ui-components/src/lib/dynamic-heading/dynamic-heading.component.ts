/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, inject, input } from '@angular/core';
import { HEADING_LEVEL, HeadingLevel } from '../heading-level.token';

@Component({
	selector: 'vp-dynamic-heading',
	imports: [NgTemplateOutlet],
	templateUrl: './dynamic-heading.component.html',
})
export class DynamicHeadingComponent {
	// optional input to set the heading level explicitly
	readonly level = input<HeadingLevel>();

	// inject the heading level from the context, if available
	private readonly injectedLevel = inject(HEADING_LEVEL, { optional: true });

	// compute the resolved heading level, prioritizing the input
	protected readonly resolvedLevel = computed(() => {
		const level = this.level();
		if (level) {
			return level;
		}

		const injectedLevel = this.injectedLevel?.();
		if (injectedLevel !== undefined) {
			return injectedLevel;
		}

		return null;
	});
}
