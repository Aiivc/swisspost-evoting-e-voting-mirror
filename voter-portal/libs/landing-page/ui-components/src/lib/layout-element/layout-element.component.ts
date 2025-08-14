/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {EventElementComponent} from "../event-element/event-element.component";
import {ContentElementComponent} from "../content-element/content-element.component";
import {isContentElement, isEventElement, LayoutElement} from "@vp/landing-page-utils-types";

@Component({
	selector: 'vp-layout-element',
	standalone: true,
	templateUrl: './layout-element.component.html',
	imports: [
		ContentElementComponent,
		EventElementComponent
	]
})
export class LayoutElementComponent {
	@Input({ required: true }) layoutElement!: LayoutElement;
	protected readonly isContentElement = isContentElement;
	protected readonly isEventElement = isEventElement;
}