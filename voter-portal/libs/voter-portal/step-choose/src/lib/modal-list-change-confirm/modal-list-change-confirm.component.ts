/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, ChangeDetectionStrategy } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { RichTextPipe, TranslatableText, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-modal-list-change-confirm',
    templateUrl: './modal-list-change-confirm.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslatePipe, RichTextPipe, TranslateTextPipe],
})
export class ModalListChangeConfirmComponent {
    readonly activeModal = inject(NgbActiveModal);

    listName!: TranslatableText;
}
