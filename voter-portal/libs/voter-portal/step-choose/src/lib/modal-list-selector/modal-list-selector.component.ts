/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, computed, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	EmptyList,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-modal-list-selector',
	templateUrl: './modal-list-selector.component.html',
	standalone: true,
	imports: [
		FormsModule,
		NgbCollapse,
		TranslatePipe,
		TranslateTextPipe,
		AnswerComponent,
	],
})
export class ModalListSelectorComponent {
	readonly list = input.required<List | EmptyList>();
	readonly candidates = input.required<Candidate[]>();
	readonly isSelected = input.required<boolean>();
	readonly showDetails = input.required<boolean>();
	readonly wasPreviouslySelected = input.required<boolean>();

	readonly displayLabel = computed(() => {
		const list = this.list();
		return 'displayListLine1' in list
			? list.displayListLine1
			: list.listDescription;
	});

	readonly regularList = computed(() => {
		const list = this.list();
		return 'displayListLine1' in list ? list : null;
	});

	selectedChange = output<void>();

	selectList(): void {
		this.selectedChange.emit();
	}
}
