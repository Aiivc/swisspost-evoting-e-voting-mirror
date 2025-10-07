/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import {
	AdditionalFAQs,
	AdditionalLegalTerms,
	ContestsCapabilities,
	ExtendedFactor,
	HeaderConfig,
	RequestTimeout,
	TranslatePlaceholders,
	VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { Store } from '@ngrx/store';
import { getConfig } from '@vp/voter-portal-ui-state';
import { TranslateService } from '@ngx-translate/core';

@Injectable({
	providedIn: 'root',
})
export class ConfigurationService implements VoterPortalConfig {
	private readonly store = inject(Store);
	private readonly translate = inject(TranslateService);

	electionEventId!: string;
	identification!: ExtendedFactor;
	contestsCapabilities!: ContestsCapabilities;
	requestTimeout!: RequestTimeout;
	header?: HeaderConfig;
	translatePlaceholders?: TranslatePlaceholders;
	additionalLegalTerms?: AdditionalLegalTerms;
	additionalFAQs?: AdditionalFAQs;
	favicon?: string;

	desktopHeaderHeight = 0;

	constructor() {
		this.store.select(getConfig).subscribe((config) => {
			Object.assign(this, config);

			if (config.header) {
				this.desktopHeaderHeight = config.header.logoHeight.desktop;

				const headerBars = config.header.bars ?? [];
				headerBars.forEach(bar => {
					this.desktopHeaderHeight += bar.height.desktop;
				});
			}

			// if the current translation is already loaded, recompile it with the new placeholders
			const { currentLang, translations, compiler } = this.translate;
			if (currentLang in translations) {
				const compiledTranslations = compiler.compileTranslations(
					translations,
					currentLang,
				);
				this.translate.setTranslation(
					currentLang,
					compiledTranslations[currentLang],
					false,
				);
			}
		});
	}
}
