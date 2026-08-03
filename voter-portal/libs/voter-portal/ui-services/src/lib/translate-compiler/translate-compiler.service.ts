/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import {
	InterpolatableTranslation,
	InterpolatableTranslationObject,
	TranslateCompiler,
	TranslationObject,
} from '@ngx-translate/core';
import { Store } from '@ngrx/store';
import { getConfig } from '@vp/voter-portal-ui-state';
import { TranslatableText } from 'e-voting-libraries-ui-kit';

/**
 * This service injects the placeholders defined by the portal configuration into the translations
 */
@Injectable()
export class SwpTranslateCompiler implements TranslateCompiler {
	private readonly store = inject(Store);
	private readonly config = this.store.selectSignal(getConfig);

	compile(value: string): InterpolatableTranslation {
		return value;
	}

	compileTranslations(
		translations: TranslationObject,
		lang: string,
	): InterpolatableTranslationObject {
		const placeholderRegex = /{{config:([^}]+)}}/g;

		const parsedTranslations: InterpolatableTranslationObject = {};
		Object.entries(translations).forEach(([key, translation]) => {
			if (typeof translation === 'string') {
				parsedTranslations[key] = translation.replace(
					placeholderRegex,
					this.replacePlaceholder(lang.toUpperCase())
				);
			} else if (translation && typeof translation === 'object' && !Array.isArray(translation)) {
				parsedTranslations[key] = this.compileTranslations(translation as TranslationObject, lang);
			} else {
				// For arrays, null, undefined, keep as is
				parsedTranslations[key] = translation;
			}
		});

		return parsedTranslations;
	}

	private readonly replacePlaceholder =
		(lang: string) => (match: string, placeholderKey: string) => {
			const placeholders = this.config()?.translatePlaceholders;

			if (
				placeholders &&
				placeholderKey in placeholders &&
				lang in placeholders[placeholderKey]
			) {
				return placeholders[placeholderKey][lang as keyof TranslatableText] ?? "";
			}

			// Add landingPageRedirectUrl in the placeholders
			const landingPageRedirectUrl = this.config()?.landingPageRedirectUrl;
			if (landingPageRedirectUrl && placeholderKey === 'landingPageRedirectUrl') {
				return landingPageRedirectUrl;
			}

			return match ?? "";
		};
}
