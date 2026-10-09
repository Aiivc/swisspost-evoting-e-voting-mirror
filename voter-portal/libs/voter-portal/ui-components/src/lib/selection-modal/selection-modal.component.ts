/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    afterNextRender,
    ChangeDetectionStrategy,
    Component,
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

    readonly title = input.required<string>();
    readonly subtitle = input<string>();
    readonly footerMessage = input<string>();

    readonly confirm = output<void>();

    readonly isCollapsed = signal(true);

    readonly scrollY = signal(0);
    readonly areFiltersHidden = signal(false);

    readonly activeFilterCount = signal(0);

    private readonly filtersSlot = viewChild<ElementRef<HTMLElement>>('filtersSlot');

    constructor() {
        afterNextRender(() => this.updateActiveFilterCount());
    }

    onScroll(event: Event): void {
        const y = (event.target as HTMLElement).scrollTop;
        this.areFiltersHidden.set(y > this.scrollY());
        this.scrollY.set(y);
    }

    updateActiveFilterCount(): void {
        const container = this.filtersSlot()?.nativeElement;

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
