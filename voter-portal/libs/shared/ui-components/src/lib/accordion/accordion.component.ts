/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    ElementRef,
    inject,
    input,
    viewChild,
} from '@angular/core';
import { NgbAccordionDirective, NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap';
import { HEADING_LEVEL, HeadingLevel, provideNextHeadingLevel } from '../heading-level.token';
import { ACCORDION_STATE } from './accordion-state.token';

type NgClass = string | string[] | Set<string> | { [className: string]: any };

@Component({
    selector: 'vp-accordion',
    imports: [CommonModule, NgbAccordionModule],
    templateUrl: './accordion.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [provideNextHeadingLevel()],
})
export class AccordionComponent {
    readonly accordion = viewChild.required(NgbAccordionDirective);
    readonly accordionElement = viewChild.required(NgbAccordionDirective, {
        read: ElementRef,
    });

    readonly containerClass = input<NgClass>();
    readonly bodyClass = input<NgClass>();

    readonly collapsed = input<boolean>();
    readonly disabled = input<boolean>();
    private readonly injectedState = inject(ACCORDION_STATE, {
        optional: true,
    });
    protected readonly resolvedState = computed(() => ({
        disabled: this.disabled() ?? !!this.injectedState?.disabled(),
        collapsed: this.collapsed() ?? !!this.injectedState?.collapsed(),
    }));

    readonly headingLevel = input<HeadingLevel>(); // optional input to set the heading level explicitly
    private readonly injectedHeadingLevel = inject(HEADING_LEVEL, {
        skipSelf: true,
    });
    protected readonly resolvedHeadingLevel = computed(
        // compute the heading level, prioritizing the input, and falling back to the injected level from the context
        () => this.headingLevel() ?? this.injectedHeadingLevel,
    );
}
