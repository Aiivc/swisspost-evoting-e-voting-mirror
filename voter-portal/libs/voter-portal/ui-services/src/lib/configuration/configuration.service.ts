/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import {
	AdditionalFAQs,
	ExplanationSection,
	ContestsCapabilities,
	EmptyListPosition,
	ExtendedAuthenticationFactorType,
	HeaderConfig,
	RequestTimeout,
	ResponsiveConfig,
	TranslatePlaceholders,
	VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { Store } from '@ngrx/store';
import { getConfig } from '@vp/voter-portal-ui-state';
import { TranslateService, TranslateStore } from '@ngx-translate/core';

@Injectable({
	providedIn: 'root',
})
export class ConfigurationService implements VoterPortalConfig {
	private readonly store = inject(Store);
	private readonly translate = inject(TranslateService);
	private readonly translateStore = inject(TranslateStore);

	electionEventId!: string;
	extendedAuthenticationFactorType!: ExtendedAuthenticationFactorType;
	contestsCapabilities!: ContestsCapabilities;
	requestTimeout!: RequestTimeout;
	header?: HeaderConfig;
	translatePlaceholders?: TranslatePlaceholders;
	explanationSection?: ExplanationSection;
	additionalFAQs?: AdditionalFAQs;
	favicon?: string;
	eGovTokenRedirectUrl?: string;
	maxExtendedFactorAttempts?: number;
	emptyListPosition?: EmptyListPosition;
	landingPageRedirectUrl?: string;

	// Additional property to handle the header height, header height + bars height
	headerHeight: ResponsiveConfig<number> = {
		desktop: 0,
		mobile: 0,
	};

	constructor() {
		this.store.select(getConfig).subscribe((config) => {
			Object.assign(this, config);

			if (config.header) {
				this.headerHeight = { ...config.header.logoHeight };

				const headerBars = config.header.bars ?? [];
				headerBars.forEach((bar) => {
					this.headerHeight.desktop += bar.height.desktop;
					this.headerHeight.mobile += bar.height.mobile;
				});
			}

			// if the current translation is already loaded, reload it to recompile with the new placeholders
			const currentLang = this.translate.getCurrentLang();
			if (currentLang && this.translateStore.hasTranslationFor(currentLang)) {
				this.translate.reloadLang(currentLang).subscribe();
			}
		});
	}
}
