/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { MockStore } from '@ngrx/store/testing';
import { MockStoreProvider, RandomItem, RandomString, setState } from '@vp/shared-util-testing';
import { VoterPortalConfig } from '@vp/voter-portal-util-types';

import { SwpTranslateCompiler } from './translate-compiler.service';

describe('TranslateCompilerService', () => {
    let service: SwpTranslateCompiler;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [SwpTranslateCompiler, MockStoreProvider()],
        });
        service = TestBed.inject(SwpTranslateCompiler);
    });

    describe('compile', () => {
        it('should return the value as-is', () => {
            const value = 'mockValue';
            expect(service.compile(value)).toBe(value);
        });
    });

    describe('compileTranslations', () => {
        let lang: string;
        let store: MockStore;
        let mockPlaceholder: string;

        beforeEach(() => {
            store = TestBed.inject(MockStore);

            lang = RandomItem(['DE', 'FR', 'IT', 'EN']);
            mockPlaceholder = RandomString();

            setPlaceholders();
        });

        function setPlaceholders(placeholders = { placeholder: { [lang]: mockPlaceholder } }) {
            setState(store, {
                config: {
                    translatePlaceholders: placeholders,
                } as unknown as VoterPortalConfig,
            });
        }

        it('should return the translations as-is if no placeholder is found for current language', () => {
            const translations = { mockTranslation: 'mockTranslation' };

            setPlaceholders(undefined);

            expect(service.compileTranslations(translations, lang)).toEqual(translations);
        });

        it('should inject the placeholder from the configuration service into the translations', () => {
            const translations = {
                mockTranslation: 'I am a translation with a {{config:placeholder}}',
            };
            const expectedTranslations = {
                mockTranslation: `I am a translation with a ${mockPlaceholder}`,
            };

            expect(service.compileTranslations(translations, lang)).toEqual(expectedTranslations);
        });

        it('should not replace the translation params', () => {
            const translations = {
                mockTranslation: 'I am a translation with a {{translationParam}}',
            };

            expect(service.compileTranslations(translations, lang)).toEqual(translations);
        });

        it('should work with nested translations', () => {
            const translations = {
                mockTranslationKey: {
                    mockNestedTranslationKey:
                        'I am a nested translation with a {{config:placeholder}}',
                },
            };
            const expectedTranslations = {
                mockTranslationKey: {
                    mockNestedTranslationKey: `I am a nested translation with a ${mockPlaceholder}`,
                },
            };

            expect(service.compileTranslations(translations, lang)).toEqual(expectedTranslations);
        });
    });

    describe('pluralization', () => {
        function compileOne(value: string, lang: string): (params?: object) => string {
            return service.compileTranslations({ k: value }, lang)['k'] as (
                params?: object,
            ) => string;
        }

        it('selects the singular/plural branch from the count and replaces #', () => {
            const fn = compileOne('{count, plural, one {# item} other {# items}}', 'EN');

            expect(fn({ count: 1 })).toBe('1 item');
            expect(fn({ count: 3 })).toBe('3 items');
        });

        it('treats 0 as plural in English but singular in French', () => {
            const value = '{count, plural, one {one} other {many}}';

            expect(compileOne(value, 'EN')({ count: 0 })).toBe('many');
            expect(compileOne(value, 'FR')({ count: 0 })).toBe('one');
        });

        it('honours exact =n branches', () => {
            const fn = compileOne('{count, plural, =0 {none} one {one} other {#}}', 'EN');

            expect(fn({ count: 0 })).toBe('none');
            expect(fn({ count: 5 })).toBe('5');
        });

        it('interpolates {{params}} inside a branch', () => {
            const fn = compileOne(
                '{found, plural, one {# of {{total}}} other {# of {{total}}}}',
                'EN',
            );

            expect(fn({ found: 2, total: 5 })).toBe('2 of 5');
        });

        it('resolves nested plural blocks', () => {
            const value =
                '{votes, plural, =0 {{elections, plural, one {E} other {Es}}} other {V{elections, plural, =0 {} other { and Es}}}}';

            expect(compileOne(value, 'EN')({ votes: 0, elections: 1 })).toBe('E');
            expect(compileOne(value, 'EN')({ votes: 2, elections: 2 })).toBe('V and Es');
        });

        it('keeps non-plural strings as plain strings', () => {
            expect(service.compileTranslations({ k: 'plain {{x}}' }, 'EN')['k']).toBe(
                'plain {{x}}',
            );
        });
    });
});
