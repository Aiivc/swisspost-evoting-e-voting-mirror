/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterViewInit, Component, ElementRef, inject, viewChild } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import {
	RichTextPipe,
	TranslatableText,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-modal-list-change-confirm',
	templateUrl: './modal-list-change-confirm.component.html',
	imports: [TranslatePipe, RichTextPipe, TranslateTextPipe],
})
export class ModalListChangeConfirmComponent implements AfterViewInit {
	readonly activeModal = inject(NgbActiveModal);
	private readonly changeListButton = viewChild('changeListButton', {
		read: ElementRef,
	});

	listName!: TranslatableText;

	ngAfterViewInit(): void {
		setTimeout(() => this.changeListButton()?.nativeElement.focus());
	}
}
