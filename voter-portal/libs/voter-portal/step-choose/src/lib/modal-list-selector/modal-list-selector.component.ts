/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, computed, input, output, ChangeDetectionStrategy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { AnswerComponent, ListDetailsComponent } from '@vp/voter-portal-ui-components';
import { ElectionInformation, EmptyList, List, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-modal-list-selector',
    templateUrl: './modal-list-selector.component.html',
    standalone: true,
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [FormsModule, TranslatePipe, TranslateTextPipe, AnswerComponent, ListDetailsComponent],
})
export class ModalListSelectorComponent {
    readonly electionInformation = input.required<ElectionInformation>();
    readonly list = input.required<List | EmptyList>();
    readonly showDetails = input.required<boolean>();
    readonly wasPreviouslySelected = input.required<boolean>();

    readonly displayLabel = computed(() => {
        const list = this.list();
        return 'displayListLine1' in list ? list.displayListLine1 : list.listDescription;
    });

    selectedChange = output<void>();

    selectList(): void {
        this.selectedChange.emit();
    }
}
