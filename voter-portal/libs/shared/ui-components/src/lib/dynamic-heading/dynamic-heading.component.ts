/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, inject, input, ChangeDetectionStrategy } from '@angular/core';
import { HEADING_LEVEL, HeadingLevel } from '../heading-level.token';

@Component({
    selector: 'vp-dynamic-heading',
    imports: [NgTemplateOutlet],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './dynamic-heading.component.html',
})
export class DynamicHeadingComponent {
    // Optional input to override the heading level explicitly.
    readonly level = input<HeadingLevel>();

    // Heading level inherited from the component tree via DI.
    private readonly injectedLevel = inject(HEADING_LEVEL, { optional: true });

    // Resolved heading level: input takes priority over injected context.
    protected readonly resolvedLevel = computed(() => {
        return this.level() ?? this.injectedLevel ?? null;
    });
}
