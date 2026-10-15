/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    ElementRef,
    HostListener,
    inject,
    input,
} from '@angular/core';

const interactiveElements = [
    'a',
    'button',
    'input',
    'select',
    'textarea',
    'label',
    'fieldset',
    'optgroup',
    'option',
];

const supportedTargets = ['a', 'label[for]', 'input[type="checkbox"]', 'input[type="radio"]'];

function isDisabled(element: HTMLElement): boolean {
    const fieldset = element.closest<HTMLFieldSetElement>('fieldset');
    if (fieldset?.disabled) return true;

    return 'disabled' in element && Boolean(element.disabled);
}

@Component({
    selector: 'vp-answer',
    template: ` <ng-content /> `,
    changeDetection: ChangeDetectionStrategy.OnPush,
    host: {
        '[class.active]': 'isActive()',
        'class': 'notranslate',
        'translate': 'no',
    },
})
export class AnswerComponent {
    readonly isActive = input<boolean>();
    private readonly el = inject(ElementRef, { self: true });

    @HostListener('click', ['$event'])
    dispatchClick(event: MouseEvent) {
        // If a non-disabled interactive element was clicked directly, let the browser handle it
        const directTarget = this.getDirectTarget(event);
        if (directTarget && !isDisabled(directTarget)) return;

        // No delegate target or delegate target is disabled — nothing to forward
        const delegateTarget = this.getDelegateTarget();
        if (!delegateTarget || isDisabled(delegateTarget)) return;

        const { ctrlKey, shiftKey, altKey, metaKey, button } = event;
        delegateTarget.dispatchEvent(
            new MouseEvent('click', {
                cancelable: true,
                ctrlKey,
                shiftKey,
                altKey,
                metaKey,
                button,
            }),
        );
    }

    private getDirectTarget(event: Event): HTMLElement | null {
        for (const element of event.composedPath()) {
            if (element instanceof HTMLSlotElement) break;
            if (element === this.el.nativeElement) break;

            if (
                element instanceof HTMLElement &&
                element.matches(`:is(${interactiveElements.join(',')})`)
            ) {
                return element;
            }
        }

        return null;
    }

    private getDelegateTarget(): HTMLElement | null {
        return this.el.nativeElement.querySelector(`:is(${supportedTargets.join(',')})`);
    }
}
