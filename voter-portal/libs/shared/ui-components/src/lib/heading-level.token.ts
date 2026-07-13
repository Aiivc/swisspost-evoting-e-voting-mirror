/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	inject,
	InjectionToken,
	Provider,
	signal,
	Signal,
} from '@angular/core';

export type HeadingLevel = 1 | 2 | 3 | 4 | 5 | 6;

export const HEADING_LEVEL = new InjectionToken<Signal<HeadingLevel>>(
	'HEADING_LEVEL',
	{
		providedIn: 'root',
		factory: () => signal(1),
	},
);

export function provideHeadingLevel(level: HeadingLevel): Provider {
	return {
		provide: HEADING_LEVEL,
		useFactory: () => signal(level),
	};
}

export function provideNextHeadingLevel(): Provider {
	return {
		provide: HEADING_LEVEL,
		useFactory: () => {
			const parent = inject(HEADING_LEVEL, { skipSelf: true });
			return signal((parent() + 1) as HeadingLevel);
		},
	};
}
