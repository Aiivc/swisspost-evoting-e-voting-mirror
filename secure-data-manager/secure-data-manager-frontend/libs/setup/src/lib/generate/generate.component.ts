/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {TranslateModule} from '@ngx-translate/core';
import {ProgressComponent} from '@sdm/shared-feature-progress';
import {NextButtonComponent, PageActionsComponent} from '@sdm/shared-ui-components';
import {GenerateService} from './generate.service';

@Component({
	selector: 'sdm-generate',
	standalone: true,
	imports: [
		CommonModule,
		TranslateModule,
		ProgressComponent,
		PageActionsComponent,
		NextButtonComponent,
	],
	templateUrl: './generate.component.html',
})
export class GenerateComponent {
	constructor(private readonly generateService: GenerateService) {}
  
	generate() {
	  this.generateService.generate();
	}
}
