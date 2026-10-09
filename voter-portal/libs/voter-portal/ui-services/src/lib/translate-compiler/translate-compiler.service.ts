/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import { Store } from '@ngrx/store';
import {
    InterpolatableTranslation,
    InterpolatableTranslationObject,
    InterpolationParameters,
    TranslateCompiler,
    TranslationObject,
} from '@ngx-translate/core';
import { getConfig } from '@vp/voter-portal-ui-state';
import { TranslatableText } from 'e-voting-libraries-ui-kit';

const CONFIG_PLACEHOLDER = /{{config:([^}]+)}}/g;
const INTERPOLATION_PLACEHOLDER = /{{\s*([^}]+?)\s*}}/g;
const PLURAL_BLOCK_HEADER = String.raw`\{\s*(\w+)\s*,\s*plural\s*,`;

const pluralRulesCache = new Map<string, Intl.PluralRules>();

/**
 * Injects the portal configuration placeholders into the translations
 * and resolves basic plural blocks (`{count, plural, one {…} other {…}}`).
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
        const parsedTranslations: InterpolatableTranslationObject = {};
        Object.entries(translations).forEach(([key, translation]) => {
            if (typeof translation === 'string') {
                parsedTranslations[key] = this.compileValue(translation, lang);
            } else if (
                translation &&
                typeof translation === 'object' &&
                !Array.isArray(translation)
            ) {
                parsedTranslations[key] = this.compileTranslations(
                    translation as TranslationObject,
                    lang,
                );
            } else {
                // For arrays, null, undefined, keep as is
                parsedTranslations[key] = translation;
            }
        });

        return parsedTranslations;
    }

    private compileValue(value: string, lang: string): InterpolatableTranslation {
        const withConfig = value.replaceAll(
            CONFIG_PLACEHOLDER,
            this.replacePlaceholder(lang.toUpperCase()),
        );

        if (!hasPluralBlock(withConfig)) {
            return withConfig;
        }

        const locale = lang.toLowerCase();
        return (params?: InterpolationParameters) =>
            interpolateParams(resolvePlurals(withConfig, locale, params), params);
    }

    private readonly replacePlaceholder =
        (lang: string) => (match: string, placeholderKey: string) => {
            const placeholders = this.config()?.translatePlaceholders;

            if (
                placeholders &&
                placeholderKey in placeholders &&
                lang in placeholders[placeholderKey]
            ) {
                return placeholders[placeholderKey][lang as keyof TranslatableText] ?? '';
            }

            // Add landingPageRedirectUrl in the placeholders
            const landingPageRedirectUrl = this.config()?.landingPageRedirectUrl;
            if (landingPageRedirectUrl && placeholderKey === 'landingPageRedirectUrl') {
                return landingPageRedirectUrl;
            }

            return match ?? '';
        };
}

function hasPluralBlock(value: string): boolean {
    return new RegExp(PLURAL_BLOCK_HEADER).test(value);
}

function getPluralRules(locale: string): Intl.PluralRules {
    let rules = pluralRulesCache.get(locale);
    if (!rules) {
        rules = new Intl.PluralRules(locale);
        pluralRulesCache.set(locale, rules);
    }
    return rules;
}

function resolvePlurals(input: string, locale: string, params?: InterpolationParameters): string {
    const headerRegex = new RegExp(PLURAL_BLOCK_HEADER, 'g');

    let result = '';
    let lastIndex = 0;
    let header: RegExpExecArray | null;

    while ((header = headerRegex.exec(input))) {
        const close = findMatchingBrace(input, header.index);
        if (close === -1) {
            break;
        }

        const count = Number(params?.[header[1]]);
        const branchSource = input.slice(headerRegex.lastIndex, close);
        const branch = resolvePlurals(selectBranch(branchSource, locale, count), locale, params);
        const resolved = Number.isFinite(count) ? branch.replaceAll('#', String(count)) : branch;

        result += input.slice(lastIndex, header.index) + resolved;

        lastIndex = close + 1;
        headerRegex.lastIndex = close + 1;
    }

    return result + input.slice(lastIndex);
}

function selectBranch(branchesSource: string, locale: string, count: number): string {
    const branches = parseBranches(branchesSource);
    const hasCount = Number.isFinite(count);

    return (
        (hasCount ? branches.get(`=${count}`) : undefined) ??
        branches.get(hasCount ? getPluralRules(locale).select(count) : 'other') ??
        branches.get('other') ??
        branches.values().next().value ??
        ''
    );
}

function parseBranches(source: string): Map<string, string> {
    const branches = new Map<string, string>();
    let i = 0;

    while (i < source.length) {
        while (i < source.length && /\s/.test(source[i])) i++;

        const start = i;
        while (i < source.length && !/\s|{/.test(source[i])) i++;
        const category = source.slice(start, i).trim();

        while (i < source.length && /\s/.test(source[i])) i++;
        if (source[i] !== '{' || !category) {
            break;
        }

        const close = findMatchingBrace(source, i);
        if (close === -1) {
            break;
        }

        branches.set(category, source.slice(i + 1, close));
        i = close + 1;
    }

    return branches;
}

function findMatchingBrace(source: string, openIndex: number): number {
    let depth = 0;
    for (let i = openIndex; i < source.length; i++) {
        if (source[i] === '{') {
            depth++;
        } else if (source[i] === '}' && --depth === 0) {
            return i;
        }
    }
    return -1;
}

function interpolateParams(value: string, params?: InterpolationParameters): string {
    return value.replaceAll(INTERPOLATION_PLACEHOLDER, (_, key: string) => {
        const replacement = params?.[key.trim()];
        return replacement === undefined || replacement === null ? '' : String(replacement);
    });
}
