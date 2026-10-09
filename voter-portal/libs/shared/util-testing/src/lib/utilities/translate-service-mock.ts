/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { EventEmitter } from '@angular/core';
import { LangChangeEvent, TranslateService, TranslationObject } from '@ngx-translate/core';
import { of } from 'rxjs';

/**
 * Mock implementation of TranslateService for testing purposes
 *
 * NOTE: This mock was created to replace TranslateTestingModule which is incompatible
 * with @ngx-translate/core v17. TranslateTestingModule v7.0.0 only supports up to
 * @ngx-translate/core v15. Once TranslateTestingModule is updated to support v17,
 * consider migrating back to using it.
 *
 * Migration from v16 → v17:
 * - setDefaultLang() → setFallbackLang()
 * - getDefaultLang() → getFallbackLang()
 * - onDefaultLangChange → onFallbackLangChange
 * - Properties like currentLang, defaultLang, langs are now accessed via methods
 *
 * @see https://ngx-translate.org/getting-started/migration-guide
 */
export class MockTranslateService implements Partial<TranslateService> {
    private _currentLang = 'en';
    private _fallbackLang = 'en';
    private translations: Record<string, TranslationObject> = {};

    onLangChange = new EventEmitter<LangChangeEvent>();
    onTranslationChange = new EventEmitter();
    onFallbackLangChange = new EventEmitter();

    constructor(translations?: Record<string, TranslationObject>, defaultLang = 'en') {
        if (translations) {
            this.translations = translations;
        }
        this._currentLang = defaultLang;
        this._fallbackLang = defaultLang;
    }

    // v17 API: Using methods instead of direct property access
    getCurrentLang(): string {
        return this._currentLang;
    }

    getFallbackLang(): string | null {
        return this._fallbackLang;
    }

    // Deprecated getters for backwards compatibility
    get currentLang(): string {
        return this._currentLang;
    }

    get defaultLang(): string | null {
        return this._fallbackLang;
    }

    get langs(): string[] {
        return this.getLangs();
    }

    setFallbackLang(lang: string) {
        this._fallbackLang = lang;
        const translations = this.translations[lang] || {};
        this.onFallbackLangChange.emit({
            lang,
            translations,
        });
        return of(translations);
    }

    getLangs(): string[] {
        return Object.keys(this.translations);
    }

    addLangs(langs: string[]): void {
        langs.forEach(lang => {
            if (!this.translations[lang]) {
                this.translations[lang] = {};
            }
        });
    }

    use(lang: string) {
        this._currentLang = lang;
        const translations = this.translations[lang] || {};
        this.onLangChange.emit({
            lang,
            translations,
        });
        return of(translations);
    }

    get(key: string | string[], interpolateParams?: object) {
        const translation = this.instant(key, interpolateParams);
        return of(translation);
    }

    instant(key: string | string[], interpolateParams?: object): any {
        if (Array.isArray(key)) {
            const result: Record<string, any> = {};
            key.forEach(k => {
                result[k] = this.getTranslationValue(k);
            });
            return result;
        }
        return this.getTranslationValue(key);
    }

    stream(key: string | string[], interpolateParams?: object) {
        return this.get(key, interpolateParams);
    }

    reloadLang(lang: string) {
        return of(this.translations[lang] || {});
    }

    resetLang(lang: string) {
        delete this.translations[lang];
    }

    setTranslation(lang: string, translations: TranslationObject, shouldMerge = false) {
        if (shouldMerge && this.translations[lang]) {
            this.translations[lang] = { ...this.translations[lang], ...translations };
        } else {
            this.translations[lang] = translations;
        }
    }

    getTranslation(lang: string) {
        return of(this.translations[lang] || {});
    }

    private getTranslationValue(key: string): any {
        const currentTranslations = this.translations[this._currentLang] || {};
        const keys = key.split('.');
        let result: any = currentTranslations;

        for (const k of keys) {
            if (result && typeof result === 'object' && k in result) {
                result = result[k];
            } else {
                return key; // Return key if translation not found
            }
        }

        return result || key;
    }
}

/**
 * Factory function to create a mock TranslateService provider
 *
 * Usage in tests:
 * ```typescript
 * TestBed.configureTestingModule({
 *   providers: [
 *     MockTranslateServiceProvider({
 *       'en': { 'hello': 'Hello', 'common.title': 'Title' }
 *     }, 'en')
 *   ]
 * });
 * ```
 */
export function MockTranslateServiceProvider(
    translations?: Record<string, TranslationObject>,
    defaultLang = 'en',
) {
    return {
        provide: TranslateService,
        useValue: new MockTranslateService(translations, defaultLang),
    };
}

/**
 * Factory function to create a shared TranslateService instance for tests using TranslateModule
 *
 * This is useful when you need to import TranslateModule (for pipes/directives) AND provide translations.
 *
 * Usage:
 * ```typescript
 * const mockTranslateService = createSharedMockTranslateService({ 'en': { 'hello': 'Hello' } }, 'en');
 *
 * TestBed.configureTestingModule({
 *   imports: [TranslateModule.forRoot()],
 *   providers: [
 *     { provide: TranslateService, useValue: mockTranslateService }
 *   ]
 * });
 * ```
 */
export function createSharedMockTranslateService(
    translations?: Record<string, TranslationObject>,
    defaultLang = 'en',
): MockTranslateService {
    return new MockTranslateService(translations, defaultLang);
}
