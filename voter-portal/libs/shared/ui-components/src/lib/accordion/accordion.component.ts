/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
    AfterViewInit,
    Component,
    computed,
    ElementRef,
    inject,
    input,
    OnDestroy,
    viewChild,
    ChangeDetectionStrategy,
} from '@angular/core';
import { NgbAccordionDirective, NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap';
import { ACCORDION_STATE } from 'libs/shared/ui-components/src/lib/accordion/accordion-state.token';
import { HEADING_LEVEL, HeadingLevel, provideNextHeadingLevel } from '../heading-level.token';

type NgClass = string | string[] | Set<string> | { [className: string]: any };

@Component({
    selector: 'vp-accordion',
    imports: [CommonModule, NgbAccordionModule],
    templateUrl: './accordion.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [provideNextHeadingLevel()],
})
export class AccordionComponent implements AfterViewInit, OnDestroy {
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

    private readonly mutationObserver = new MutationObserver(this.handleInvalidInput.bind(this));

    ngAfterViewInit(): void {
        this.mutationObserver.observe(this.accordionElement().nativeElement, {
            childList: true,
            subtree: true,
        });
    }

    public ngOnDestroy(): void {
        this.mutationObserver.disconnect();
    }

    private handleInvalidInput() {
        if (this.accordionElement().nativeElement.querySelector('input.ng-invalid')) {
            this.accordion().expandAll();
        }
    }
}
