/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {ReactiveFormsModule} from '@angular/forms';
import {ActivatedRoute} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';
import {RouterLinkNextDirective} from '@sdm/shared-ui-directives';
import {ExportInfo} from '@sdm/shared-util-types';
import {DataExchangeService} from '../data-exchange.service';
import {PageActionsComponent} from '@sdm/shared-ui-components';
import {ProgressComponent} from "@sdm/shared-feature-progress";

@Component({
	selector: 'sdm-export',
	standalone: true,
	imports: [
		CommonModule,
		ReactiveFormsModule,
		TranslateModule,
		PageActionsComponent,
		RouterLinkNextDirective,
		ProgressComponent,
	],
	templateUrl: './export.component.html',
})
export class ExportComponent {
	exchangeIndex = '';
	exportInfo?: ExportInfo;

	constructor(
		private readonly dataExchangeService: DataExchangeService,
		private readonly activatedRoute: ActivatedRoute,
	) {
		this.exchangeIndex = this.activatedRoute.snapshot.data['exchangeIndex'];
		this.dataExchangeService
			.getExportInfo(this.exchangeIndex)
			.subscribe((exportInfo) => {
				this.exportInfo = exportInfo;
			});
	}

	export() {
		this.dataExchangeService.export(this.exchangeIndex);
	}
}
