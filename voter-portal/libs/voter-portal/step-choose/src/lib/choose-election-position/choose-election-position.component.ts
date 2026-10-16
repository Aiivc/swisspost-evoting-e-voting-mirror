/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    contentChild,
    effect,
    ElementRef,
    inject,
    input,
    output,
} from '@angular/core';

import { ChooseElectionCandidateComponent } from '../choose-election-candidate/choose-election-candidate.component';
import { WriteInSelectorComponent } from '../write-in-selector/write-in-selector.component';

export class DeletionEvent {
    private isAnimationPending = false;

    constructor(private readonly element: HTMLElement) {}

    async animate(): Promise<void> {
        if (this.isAnimationPending) return;

        this.isAnimationPending = true;

        this.element.classList.add('candidate-exit-animated');
        this.element.setAttribute('inert', '');

        const animations = this.element
            .getAnimations()
            .filter(
                animation =>
                    (animation as CSSAnimation).animationName !== 'candidate-entry-animation',
            );

        await Promise.allSettled(animations.map(animation => animation.finished));

        this.element.classList.remove('candidate-exit-animated');
        this.element.removeAttribute('inert');
    }
}

@Component({
    selector: 'vp-choose-election-position',
    template: '<ng-content/>',
    changeDetection: ChangeDetectionStrategy.OnPush,
    host: {
        '[animate.enter]': 'entryAnimation()',
    },
})
export class ChooseElectionPositionComponent {
    readonly animatedEntry = input.required<boolean>();

    readonly deleted = output<DeletionEvent>();

    readonly entryAnimation = computed(() =>
        this.animatedEntry() ? 'candidate-entry-animated' : '',
    );

    private readonly element = inject<ElementRef<HTMLElement>>(ElementRef);

    private readonly candidate = contentChild(ChooseElectionCandidateComponent);
    private readonly writeIn = contentChild(WriteInSelectorComponent);

    constructor() {
        effect(onCleanup => {
            const child = this.candidate() ?? this.writeIn();
            if (!child) return;

            const subscription = child.deleted.subscribe(() =>
                this.deleted.emit(new DeletionEvent(this.element.nativeElement)),
            );

            onCleanup(() => subscription.unsubscribe());
        });
    }
}
