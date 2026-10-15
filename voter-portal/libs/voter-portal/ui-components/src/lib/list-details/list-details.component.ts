/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { EmptyList, List, TranslatableText, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-list-details',
    templateUrl: './list-details.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [NgbCollapse, TranslateTextPipe],
})
export class ListDetailsComponent {
    readonly list = input.required<List | EmptyList>();
    readonly showDetails = input.required<boolean>();

    readonly detailLines = computed<TranslatableText[]>(() => {
        const list = this.list();

        if (!('displayListLine1' in list)) return [];

        return [list.displayListLine2, list.displayListLine3].filter(
            (line): line is TranslatableText => !!line,
        );
    });
}
