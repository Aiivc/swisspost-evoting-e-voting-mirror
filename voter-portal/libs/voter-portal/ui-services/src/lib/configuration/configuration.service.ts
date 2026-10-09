/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import {
    AdditionalFAQs,
    ExplanationSection,
    OptionalCandidateSortMode,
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
    optionalCandidateSortModes?: OptionalCandidateSortMode[];
    landingPageRedirectUrl?: string;
    private mobileHeaderExpansion = 0;
    private baseHeaderHeight: ResponsiveConfig<number> = {
        desktop: 0,
        mobile: 0,
    };

    // Additional property to handle the header height, header height + bars height
    headerHeight: ResponsiveConfig<number> = {
        desktop: 0,
        mobile: 0,
    };

    constructor() {
        this.store.select(getConfig).subscribe(config => {
            Object.assign(this, config);
            this.baseHeaderHeight = {
                desktop: 0,
                mobile: 0,
            };

            if (config.header) {
                this.baseHeaderHeight = { ...config.header.logoHeight };

                const headerBars = config.header.bars ?? [];
                headerBars.forEach(bar => {
                    this.baseHeaderHeight.desktop += bar.height.desktop;
                    this.baseHeaderHeight.mobile += bar.height.mobile;
                });
            }

            this.applyHeaderHeight();

            // if the current translation is already loaded, reload it to recompile with the new placeholders
            const currentLang = this.translate.getCurrentLang();
            if (currentLang && this.translateStore.hasTranslationFor(currentLang)) {
                this.translate.reloadLang(currentLang).subscribe();
            }
        });
    }

    setMobileHeaderExpansion(expansion: number): void {
        this.mobileHeaderExpansion = expansion;
        this.applyHeaderHeight();
    }

    private applyHeaderHeight(): void {
        this.headerHeight = {
            desktop: this.baseHeaderHeight.desktop,
            mobile: this.baseHeaderHeight.mobile + this.mobileHeaderExpansion,
        };
    }
}
