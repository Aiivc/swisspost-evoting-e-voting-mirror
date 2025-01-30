/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {inject, Injectable} from '@angular/core';
import {TranslateCompiler} from '@ngx-translate/core';
import {TranslatePlaceholders} from '@vp/util-types';
import {Store} from "@ngrx/store";
import {getConfig} from "@vp/ui-state";

type Translations = { [key: string]: string | Translations };

function replacePlaceholders<T extends string | Translations>(
	translations: T,
	placeholders: Record<string, string>
): T {
	if (typeof translations === 'string') {
		const replacer = (match: string, p: string) =>
			p in placeholders ? placeholders[p] : match;
		return <T>translations.replace(/\{\{config:(\S+)}}/g, replacer);
	}

	return <T>Object.entries(translations).reduce(
		(compilesTranslations, [key, value]) => {
			return {
				...compilesTranslations,
				[key]: replacePlaceholders(value, placeholders),
			};
		},
		{}
	);
}

/**
 * This service injects the placeholders defined by the portal configuration into the translations
 */
@Injectable()
export class SwpTranslateCompiler implements TranslateCompiler {
	private readonly store = inject(Store);


	compile(value: string): string {
		return value;
	}

	compileTranslations(translations: Translations, lang: string): Translations {
		const configuration = this.store.selectSignal(getConfig)();
		const allPlaceholders = configuration?.translatePlaceholders;
		const currentPlaceholders =
			allPlaceholders && allPlaceholders[lang as keyof TranslatePlaceholders];

		if (!currentPlaceholders) return translations;

		return replacePlaceholders(translations, currentPlaceholders);
	}
}
