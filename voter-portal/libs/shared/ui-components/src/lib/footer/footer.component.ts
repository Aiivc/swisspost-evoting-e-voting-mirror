/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {NgClass} from "@angular/common";
import {FooterElement} from "@vp/shared-util-types";
import {TranslateTextPipe} from "e-voting-libraries-ui-kit";

@Component({
	selector: 'vp-shared-footer',
	standalone: true,
	imports: [
		NgClass,
		TranslateTextPipe
	],
	templateUrl: './footer.component.html'
})
export class FooterComponent {
	@Input({required:true}) footerElements: FooterElement[] | undefined;
}