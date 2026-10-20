/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    afterNextRender,
    ChangeDetectionStrategy,
    Component,
    DestroyRef,
    ElementRef,
    inject,
    input,
    output,
    signal,
    viewChild,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal, NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';

@Component({
    selector: 'vp-selection-modal',
    templateUrl: './selection-modal.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [FormsModule, TranslatePipe, IconComponent, NgbCollapse],
})
export class SelectionModalComponent {
    readonly activeModal = inject(NgbActiveModal);

    private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);
    private readonly destroyRef = inject(DestroyRef);

    readonly title = input.required<string>();
    readonly subtitle = input<string>();
    readonly footerMessage = input<string>();

    readonly confirm = output<void>();

    readonly scrollY = signal(0);
    readonly isCompact = signal(false);
    readonly isCollapsed = signal(true);
    readonly hasFilters = signal(false);
    readonly areFiltersHidden = signal(false);
    readonly activeFilterCount = signal(0);

    private readonly header = viewChild<ElementRef<HTMLElement>>('header');
    private readonly footer = viewChild<ElementRef<HTMLElement>>('footer');
    private readonly filterContent = viewChild<ElementRef<HTMLElement>>('filterContent');
    private readonly filterCollapse = viewChild<ElementRef<HTMLElement>>('filterCollapse');

    private dialog: HTMLElement | null = null;
    private pendingAnimationFrame: number | null = null;

    private readonly onOrientationChange = (): void => {
        this.pendingAnimationFrame = requestAnimationFrame(() => {
            this.pendingAnimationFrame = null;
            this.updateCompact();
        });
    };

    constructor() {
        afterNextRender(() => {
            this.updateActiveFilterCount();
            this.hasFilters.set((this.filterContent()?.nativeElement.childElementCount ?? 0) > 0);

            this.dialog = this.elementRef.nativeElement.closest('.selection-modal');
            this.updateCompact();

            globalThis.addEventListener('orientationchange', this.onOrientationChange);

            this.destroyRef.onDestroy(() => {
                globalThis.removeEventListener('orientationchange', this.onOrientationChange);

                if (this.pendingAnimationFrame !== null) {
                    cancelAnimationFrame(this.pendingAnimationFrame);
                    this.pendingAnimationFrame = null;
                }
            });
        });
    }

    private updateCompact(): void {
        const header = this.header()?.nativeElement;
        const footer = this.footer()?.nativeElement;

        if (!header || !footer || globalThis.innerHeight === 0) {
            return;
        }

        const compact = header.offsetHeight + footer.offsetHeight > globalThis.innerHeight / 3;

        this.isCompact.set(compact);
        this.dialog?.classList.toggle('compact', compact);
        this.scrollY.update(scrollY => (compact ? 0 : scrollY));
    }

    onScroll(event: Event): void {
        const y = (event.target as HTMLElement).scrollTop;
        this.areFiltersHidden.set(y > this.scrollY());
        this.scrollY.set(y);
    }

    updateActiveFilterCount(): void {
        const container = this.filterCollapse()?.nativeElement;

        if (!container) {
            this.activeFilterCount.set(0);
            return;
        }

        const controls = container.querySelectorAll<HTMLInputElement | HTMLSelectElement>(
            'input, select',
        );

        const count = Array.from(controls).filter(control => this.isFilterFilled(control)).length;

        this.activeFilterCount.set(count);
    }

    private isFilterFilled(control: HTMLInputElement | HTMLSelectElement): boolean {
        if (control instanceof HTMLSelectElement) {
            return control.selectedIndex > 0;
        }

        if (control.type === 'checkbox' || control.type === 'radio') {
            return control.checked;
        }

        return control.value.trim() !== '';
    }
}
