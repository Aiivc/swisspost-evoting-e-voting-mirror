/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';

@Component({
	selector: 'vp-list-title',
	templateUrl: './list-title.component.html',
})
export class ListTitleComponent {
	@Input({required: true}) headingLevel!: number;
}
