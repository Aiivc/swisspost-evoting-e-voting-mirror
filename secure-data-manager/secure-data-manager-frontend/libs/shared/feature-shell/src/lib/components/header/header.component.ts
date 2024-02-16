/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {CommonModule} from '@angular/common';
import {Component, Inject, OnInit} from '@angular/core';
import {NgbDropdownModule} from '@ng-bootstrap/ng-bootstrap';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {environment} from '@sdm/shared-ui-config';
import {APP_NAME, Locale} from '@sdm/shared-util-types';

const LOCALE_ID = 'sdm.language';

@Component({
	selector: 'sdm-header',
	standalone: true,
	imports: [CommonModule, NgbDropdownModule, TranslateModule],
	templateUrl: './header.component.html',
})
export class HeaderComponent implements OnInit {
	readonly appLocales = environment.locales;
	currentLocale!: Locale;

	constructor(
		@Inject(APP_NAME) public readonly applicationName: string,
		public readonly translate: TranslateService,
	) {
	}

	private get initialLocale(): Locale {
		const storedLocaleId = localStorage.getItem(LOCALE_ID);
		const storedLocale =
			!!storedLocaleId &&
			this.appLocales.find((locale) => locale.id === storedLocaleId);

		if (storedLocale) return storedLocale;

		const navigatorLocale = this.appLocales.find((locale) =>
			navigator.language.startsWith(locale.id),
		);

		if (navigatorLocale) return navigatorLocale;

		const defaultLocale = this.appLocales.find(
			(locale) => locale.id === this.translate.defaultLang,
		);

		return defaultLocale as Locale;
	}

	ngOnInit() {
		this.setLocale(this.initialLocale);
	}

	setLocale(locale: Locale) {
		this.currentLocale = locale;
		this.translate.use(locale.id);
		document.documentElement.lang = locale.id;
		localStorage.setItem(LOCALE_ID, locale.id);
	}
}
