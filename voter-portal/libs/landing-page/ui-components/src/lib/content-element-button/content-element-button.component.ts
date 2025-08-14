/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {IconComponent} from "@vp/shared-ui-components";
import {Component, inject, Input, OnInit} from '@angular/core';
import {TranslateTextPipe} from "e-voting-libraries-ui-kit";
import {ButtonItemContentElement} from "@vp/landing-page-utils-types";
import {NgClass, NgTemplateOutlet} from "@angular/common";
import {LangChangeEvent, TranslateService} from "@ngx-translate/core";

@Component({
	selector: 'vp-content-element-button',
	standalone: true,
	imports: [
		TranslateTextPipe,
		IconComponent,
		NgClass,
		NgTemplateOutlet
	],
	templateUrl: './content-element-button.component.html'
})
export class ContentElementButtonComponent implements OnInit {
	@Input({ required: true }) element!: ButtonItemContentElement;
	@Input({ required: false }) secondary: boolean = false;
	@Input({ required: false }) grid: boolean = false;
	@Input({ required: false }) disabled: boolean = false;

	private readonly translateService= inject(TranslateService);
	currentLanguage!: string;

	ngOnInit(): void {
		if (!this.element.addLanguageParameter) {
			return;
		}

		if (this.translateService.currentLang === 'en') {
			this.currentLanguage = this.translateService.getDefaultLang();
		} else {
			this.currentLanguage = this.translateService.currentLang || this.translateService.getDefaultLang();
		}

		this.translateService.onLangChange.subscribe((event: LangChangeEvent) => {
			this.currentLanguage = event.lang !== 'en' ? event.lang : this.translateService.getDefaultLang();
		});

	}
}
