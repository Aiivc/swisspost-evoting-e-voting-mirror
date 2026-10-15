/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Overlay, OverlayRef } from '@angular/cdk/overlay';
import { TemplatePortal } from '@angular/cdk/portal';
import {
    ChangeDetectionStrategy,
    Component,
    DestroyRef,
    inject,
    input,
    TemplateRef,
    viewChild,
    ViewContainerRef,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { IconComponent } from '@vp/shared-ui-components';
import { fromEvent, merge, takeUntil, timer } from 'rxjs';

const VIEWPORT_MARGIN = 8; // Minimum gap between the popover and the viewport edges.
const ORIGIN_OFFSET = 8; // Gap between the popover and its origin.
const AUTO_DISMISS_MS = 10_000;

@Component({
    selector: 'vp-alert-popover',
    changeDetection: ChangeDetectionStrategy.OnPush,
    templateUrl: './alert-popover.component.html',
    imports: [IconComponent],
})
export class AlertPopoverComponent {
    private readonly overlay = inject(Overlay);
    private readonly viewContainerRef = inject(ViewContainerRef);
    private readonly destroyRef = inject(DestroyRef);

    private readonly content = viewChild.required<TemplateRef<unknown>>('content');

    private overlayRef: OverlayRef | null = null;

    readonly message = input.required<string>();

    constructor() {
        this.destroyRef.onDestroy(() => this.close());
    }

    showAt(origin: { x: number; y: number }): void {
        this.close();

        const positionStrategy = this.overlay
            .position()
            .flexibleConnectedTo(origin)
            .withPush(true)
            .withViewportMargin(VIEWPORT_MARGIN)
            .withPositions([
                {
                    originX: 'center',
                    originY: 'top',
                    overlayX: 'center',
                    overlayY: 'bottom',
                    offsetY: -ORIGIN_OFFSET,
                },
                {
                    originX: 'center',
                    originY: 'bottom',
                    overlayX: 'center',
                    overlayY: 'top',
                    offsetY: ORIGIN_OFFSET,
                },
            ]);

        const overlayRef = this.overlay.create({ positionStrategy });
        overlayRef.attach(new TemplatePortal(this.content(), this.viewContainerRef));
        this.overlayRef = overlayRef;

        merge(
            overlayRef.outsidePointerEvents(),
            fromEvent(document, 'scroll', { capture: true }),
            fromEvent(document, 'keydown'),
            timer(AUTO_DISMISS_MS),
        )
            .pipe(takeUntil(overlayRef.detachments()), takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.close());
    }

    close(): void {
        this.overlayRef?.dispose();
        this.overlayRef = null;
    }
}
