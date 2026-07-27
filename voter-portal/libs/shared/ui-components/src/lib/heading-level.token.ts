/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, InjectionToken, Provider } from '@angular/core';

export type HeadingLevel = 1 | 2 | 3 | 4 | 5 | 6;

// Heading level token. Provided at component level to set the semantic heading depth
// for all descendant components that render headings.
export const HEADING_LEVEL = new InjectionToken<HeadingLevel>('HEADING_LEVEL', {
    providedIn: 'root',
    factory: () => 1,
});

// Provide a fixed heading level for all descendants.
export function provideHeadingLevel(level: HeadingLevel): Provider {
    return {
        provide: HEADING_LEVEL,
        useValue: level,
    };
}

// Provide a heading level that is one deeper than the parent.
export function provideNextHeadingLevel(): Provider {
    return {
        provide: HEADING_LEVEL,
        useFactory: () => {
            const parent = inject(HEADING_LEVEL, { skipSelf: true });
            return (parent + 1) as HeadingLevel;
        },
    };
}
