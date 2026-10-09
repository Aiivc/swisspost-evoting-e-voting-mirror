/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, ChangeDetectionStrategy } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { ProcessCancellationService } from '@vp/voter-portal-ui-services';
import { CancelMode } from '@vp/voter-portal-util-types';
import { RichTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-modal-invalid-codes',
    templateUrl: './modal-invalid-codes.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslationListDirective, IconComponent, TranslatePipe, RichTextPipe],
})
export class ModalInvalidCodesComponent {
    title!: string;
    message!: string;
    cancelMode!: CancelMode;

    private readonly activeModal = inject(NgbActiveModal);
    private readonly processCancellation = inject(ProcessCancellationService);

    checkAgain() {
        this.activeModal.close();
        setTimeout(() => {
            document.documentElement.scrollTo({ top: 0, behavior: 'smooth' });
        });
    }

    quit() {
        this.activeModal.close();
        this.processCancellation.confirm(this.cancelMode);
    }
}
