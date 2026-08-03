/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, input } from '@angular/core';
import { IconComponent } from '@vp/shared-ui-components';

@Component({
	selector: 'vp-content-element-alert',
	templateUrl: './content-element-alert.component.html',
	imports: [NgTemplateOutlet, IconComponent],
})
export class ContentElementAlertComponent {
	readonly level = input.required<string>();
}
