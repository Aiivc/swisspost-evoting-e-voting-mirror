/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { BootstrapIconName, IconComponent } from '@vp/shared-ui-components';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { RichTextPipe } from 'e-voting-libraries-ui-kit';

function checkContents(contents: string | string[]) {
    if (!contents || !contents.length) {
        throw new Error('The ConfirmationModalComponent requires contents.');
    }
}

@Component({
    selector: 'vp-confirmation-modal',
    templateUrl: './confirmation-modal.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslationListDirective, IconComponent, TranslatePipe, RichTextPipe],
})
export class ConfirmationModalComponent implements OnInit {
    readonly activeModal = inject(NgbActiveModal);

    title!: string;
    confirmIcon?: BootstrapIconName;
    confirmLabel!: string;
    cancelLabel!: string;

    private _content: string[] = [];

    get content(): string[] {
        return this._content;
    }

    set content(value: string | string[]) {
        checkContents(value);
        this._content = Array.isArray(value) ? value : [value];
    }

    ngOnInit() {
        checkContents(this._content);
    }
}
