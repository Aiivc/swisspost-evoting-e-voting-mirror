/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject} from '@angular/core';
import {RouterModule} from '@angular/router';
import {ExternalHeaderComponent, ExternalHeaderConfiguration} from "e-voting-libraries-ui-kit";
import {TranslateService} from "@ngx-translate/core";
import {TenantConfigurationService} from "@vp/landing-page-data-access";
import {FaviconService} from "@vp/shared-ui-services";
import {FooterComponent} from "@vp/shared-ui-components";
import {FooterElement} from "@vp/shared-util-types";
import {Locale} from "e-voting-libraries-ui-kit/lib/types/locale";
import localeDeCH from '@angular/common/locales/de-CH';
import localeFrCH from '@angular/common/locales/fr-CH';
import localeItCH from '@angular/common/locales/it-CH';
import localeRm from '@angular/common/locales/rm';
import localeEn from '@angular/common/locales/en-CH';
import {APP_ENVIRONMENT} from "@vp/landing-page-utils-types";

@Component({
	imports: [RouterModule, ExternalHeaderComponent, FooterComponent],
	selector: 'lp-root',
	templateUrl: './app.component.html',
	standalone: true
})
export class AppComponent {
	readonly translate: TranslateService = inject(TranslateService);
	private readonly configurationService: TenantConfigurationService = inject(TenantConfigurationService);
	private readonly faviconService = inject(FaviconService);
	private readonly environment = inject(APP_ENVIRONMENT);

	headerConfig: ExternalHeaderConfiguration | undefined;
	footerConfig!: FooterElement[];
	availableLocales!: Locale[];

	private readonly supportedLocales: Locale[] = [
		{
			id: 'de',
			name: 'Deutsch',
			data: localeDeCH,
		},
		{
			id: 'fr',
			name: 'Français',
			data: localeFrCH,
		},
		{
			id: 'it',
			name: 'Italiano',
			data: localeItCH,
		},
		{
			id: 'rm',
			name: 'Rumantsch',
			data: localeRm,
		},
		{
			id: 'en',
			name: 'English',
			data: localeEn,
		}
	];

	constructor() {
		// Register locale data for the supported languages
		this.availableLocales = (this.environment.availableLanguages && this.environment.availableLanguages.length > 0)
			? this.environment.availableLanguages
				.map(lang => this.supportedLocales.find(locale => locale.id === lang))
				.filter((locale): locale is Locale => !!locale)
			: this.supportedLocales;
		const availableLanguages = this.availableLocales.map(locale => locale.id);
		const defaultLanguage = this.environment.defaultLanguage as string ?? availableLanguages[0];
		this.translate.addLangs(availableLanguages);
		this.translate.setDefaultLang(defaultLanguage);
		this.translate.use(defaultLanguage);

		// Load configurations
		this.configurationService.getHeaderConfiguration().subscribe(configuration => this.headerConfig = configuration);
		this.configurationService.getFooterConfiguration().subscribe(configuration => this.footerConfig = configuration);
		this.configurationService.getFavicon().subscribe(favicon => this.faviconService.setFavicon(favicon));
	}
}
