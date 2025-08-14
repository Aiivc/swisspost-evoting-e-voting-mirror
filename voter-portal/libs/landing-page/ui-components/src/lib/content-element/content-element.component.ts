/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {ContentElementAlertComponent} from "../content-element-alert/content-element-alert.component";
import {ContentElementContainerComponent} from "../content-element-container/content-element-container.component";
import {ContentElementParagraphComponent} from "../content-element-paragraph/content-element-paragraph.component";
import {
	ContentElement,
	isAccordionContentElement,
	isAlertContentElement,
	isButtonContentElement,
	isButtonGridContentElement,
	isCaptchaContentElement,
	isContainerContentElement,
	isHeadingContentElement,
	isParagraphContentElement
} from "@vp/landing-page-utils-types";
import {ContentElementButtonGridComponent} from "../content-element-button-grid/content-element-button-grid.component";
import {ContentElementButtonComponent} from "../content-element-button/content-element-button.component";
import {ContentElementCaptchaComponent} from "../content-element-captcha/content-element-captcha.component";
import {ContentElementAccordionComponent} from "../content-element-accordion/content-element-accordion.component";
import {ContentElementHeadingComponent} from "../content-element-heading/content-element-heading.component";


@Component({
	selector: 'vp-content-element',
	standalone: true,
	templateUrl: './content-element.component.html',
	imports: [
		ContentElementAlertComponent,
		ContentElementContainerComponent,
		ContentElementParagraphComponent,
		ContentElementButtonGridComponent,
		ContentElementButtonComponent,
		ContentElementAccordionComponent,
		ContentElementHeadingComponent,
		ContentElementCaptchaComponent
	]
})
export class ContentElementComponent {
	@Input({ required: true }) contentElement!: ContentElement;
	readonly isHeadingContentElement = isHeadingContentElement;
	readonly isParagraphContentElement = isParagraphContentElement;
	readonly isAlertContentElement = isAlertContentElement;
	readonly isContainerContentElement = isContainerContentElement;
	readonly isButtonGridContentElement = isButtonGridContentElement;
	readonly isButtonContentElement = isButtonContentElement;
	readonly isCaptchaContentElement = isCaptchaContentElement;
	readonly isAccordionContentElement = isAccordionContentElement;
}