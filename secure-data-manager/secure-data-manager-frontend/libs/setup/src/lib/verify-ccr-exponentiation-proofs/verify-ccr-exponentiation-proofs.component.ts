/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {TranslateModule} from '@ngx-translate/core';
import {NextButtonComponent, PageActionsComponent, PageTitleComponent} from '@sdm/shared-ui-components';
import {ProgressComponent} from '@sdm/shared-feature-progress';
import {VerifyCcrExponentiationProofsService} from './verify-ccr-exponentiation-proofs.service';

@Component({
	selector: 'sdm-verify-ccr-exponentiation-proofs',
	standalone: true,
	imports: [
		CommonModule,
		TranslateModule,
		ProgressComponent,
		PageActionsComponent,
		NextButtonComponent,
		PageTitleComponent
	],
	templateUrl: './verify-ccr-exponentiation-proofs.component.html',
})
export class VerifyCcrExponentiationProofsComponent {
	constructor(
		private readonly verifyCcrExponentiationProofsService: VerifyCcrExponentiationProofsService,
	) {
	}

	verify() {
		this.verifyCcrExponentiationProofsService.verify();
	}
}
