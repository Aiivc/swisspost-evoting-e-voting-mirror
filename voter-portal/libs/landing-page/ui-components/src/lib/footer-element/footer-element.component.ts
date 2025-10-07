/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {FooterElement} from "@vp/landing-page-utils-types";
import {ContentElementComponent} from "../content-element/content-element.component";

@Component({
	selector: 'vp-footer-element',
	imports: [ContentElementComponent],
	templateUrl: './footer-element.component.html',
})
export class FooterElementComponent {
	@Input({required:true}) footerElements: FooterElement[] | undefined;
}
