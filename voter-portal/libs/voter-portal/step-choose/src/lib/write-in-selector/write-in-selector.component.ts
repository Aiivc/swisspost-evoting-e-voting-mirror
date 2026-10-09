/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    ElementRef,
    inject,
    input,
    output,
} from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';

let nextId = 0;

@Component({
    selector: 'vp-write-in-selector',
    templateUrl: './write-in-selector.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [AnswerComponent, IconComponent, TranslatePipe],
})
export class WriteInSelectorComponent {
    private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef, { self: true });

    readonly writeIn = input.required<string>();
    readonly allowedWriteIns = input<Set<string> | undefined>();

    readonly isModificationAllowed = input(true);
    readonly isSelected = input(false);
    readonly isReadonly = input(false);
    readonly isAtMandateLimit = input(false);
    readonly isEntryAnimated = input(false);

    readonly toggled = output<boolean>();
    readonly modified = output<void>();
    readonly deleted = output<void>();

    readonly checkboxId = `write-in-selector-${nextId++}`;

    readonly isDisabled = computed(() => {
        if (this.isSelected()) return false;
        if (this.isAtMandateLimit()) return true;

        const allowedWriteIns = this.allowedWriteIns();
        return allowedWriteIns && !allowedWriteIns.has(this.writeIn());
    });

    async deleteWriteIn(): Promise<void> {
        const el = this.elementRef.nativeElement;
        el.classList.add('candidate-exit-animated');
        el.setAttribute('inert', '');

        await Promise.all(el.getAnimations().map(a => a.finished));

        el.classList.remove('candidate-exit-animated');
        el.removeAttribute('inert');
        this.deleted.emit();
    }

    emit(e: Event) {
        if (this.isDisabled()) {
            e.preventDefault();
        }

        this.toggled.emit(!this.isSelected());
    }
}
