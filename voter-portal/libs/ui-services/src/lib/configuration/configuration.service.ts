/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {inject, Injectable} from '@angular/core';
import {
	AdditionalFAQs,
	AdditionalLegalTerms,
	ContestsCapabilities,
	ExtendedFactor,
	HeaderConfig,
	RequestTimeout,
	TranslatePlaceholders,
	VoterPortalConfig,
} from '@vp/util-types';
import {Store} from "@ngrx/store";
import {getConfig} from "@vp/ui-state";

@Injectable({
	providedIn: 'root',
})
export class ConfigurationService implements VoterPortalConfig {
	private readonly store = inject(Store);

	electionEventId!: string;
	identification!: ExtendedFactor;
	contestsCapabilities!: ContestsCapabilities;
	requestTimeout!: RequestTimeout;
	header!: HeaderConfig;
	translatePlaceholders?: TranslatePlaceholders;
	additionalLegalTerms?: AdditionalLegalTerms;
	additionalFAQs?: AdditionalFAQs;
	favicon!: string;

	constructor() {
		this.store.select(getConfig).subscribe((config) => {
			Object.assign(this, config);
		});
	}
}
