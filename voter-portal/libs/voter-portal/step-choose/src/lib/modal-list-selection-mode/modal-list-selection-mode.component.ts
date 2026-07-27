/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { ListSelectionMode } from '@vp/voter-portal-util-types';

@Component({
	selector: 'vp-modal-list-selection-mode',
	templateUrl: './modal-list-selection-mode.component.html',
	imports: [TranslatePipe],
})
export class ModalListSelectionModeComponent {
	protected readonly activeModal = inject(NgbActiveModal);
	protected readonly listSelectionMode = ListSelectionMode;

	selectMode(mode: ListSelectionMode): void {
		this.activeModal.close(mode);
	}
}