/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, Signal} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {Store} from '@ngrx/store';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {selectDummyString} from '@sdm/shared-data-dummy';
import {ConfigurationFile} from '@sdm/shared-util-types';

@Component({
	selector: 'sdm-election-selection',
	standalone: true,
	imports: [CommonModule, TranslateModule, RouterLink, FormsModule],
	templateUrl: './election-selection.component.html',
})
export class ElectionSelectionComponent {
	storedConfigurationFile: Signal<string> =
		this.store.selectSignal(selectDummyString);
	selectedConfigurationFile: ConfigurationFile | null = null;

	constructor(
		private readonly router: Router,
		private readonly translate: TranslateService,
		private readonly store: Store,
	) {
	}

	select() {
		if (!this.selectedConfigurationFile) return;

		this.router.navigate(['setup-1/pre-configure']);
	}
}
