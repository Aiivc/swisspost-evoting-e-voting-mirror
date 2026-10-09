/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { normalizeForSearch } from '@vp/voter-portal-util-helpers';

describe('normalizeForSearch', () => {
    const matches = (candidate: string, searchInput: string): boolean =>
        normalizeForSearch(candidate).includes(normalizeForSearch(searchInput));

    describe('accent- and diacritic-insensitive search', () => {
        it.each([
            ['Grégoire Dubois', 'Gregoire', 'Accent-insensitive'],
            ['Grégoire Dubois', 'Greg', 'Prefix matching'],
            ['José Silva', 'Jose', 'Accent-insensitive'],
            ['François Dupont', 'Fran', 'Prefix matching'],
            ['Müller Anna', 'Muller', 'German umlaut normalization'],
            ['Zoë Johnson', 'Zoe', 'Diaeresis normalization'],
            ['Søren Nielsen', 'Soren', 'Scandinavian character normalization'],
            ['Łukasz Kowalski', 'Lukasz', 'Polish character normalization'],
            ['Zieliński Krzysztof', 'Zielinski', 'Polish surname normalization'],
            ['Šimon Novák', 'Simon', 'Czech/Slovak character normalization'],
            ['Jiří Svoboda', 'Jiri', 'Czech character normalization'],
            ['Đorđe Petrović', 'Djordje', 'Serbian Latin variant'],
            ['Ana-Maria Popescu', 'Maria', 'Hyphenated name component'],
            ['Jean-Pierre Martin', 'Pierre', 'Hyphenated name component'],
            ['John Robert Smith', 'Robert', 'Middle name search'],
            ['Nguyễn Minh Anh', 'Minh', 'Multi-part given name'],
            ['Oleksii Shevchenko', 'Olek', 'Prefix matching'],
            ['Aleksandr Ivanov', 'Aleks', 'Prefix matching'],
            ['Chloé Bernard', 'Chloe', 'Accent-insensitive'],
            ['Håkon Berg', 'Hakon', 'Scandinavian character normalization'],
        ])('should match "%s" when searching for "%s" (%s)', (candidate, searchInput) => {
            expect(matches(candidate, searchInput)).toBe(true);
        });

        it('should match when the search term itself contains accents', () => {
            expect(matches('Jose Garcia', 'José')).toBe(true);
        });
    });

    describe('normalization result', () => {
        it.each([
            ['Grégoire', 'gregoire'],
            ['MÜLLER', 'muller'],
            ['Søren', 'soren'],
            ['François', 'francois'],
            ['Łukasz', 'lukasz'],
            ['Đorđe', 'djordje'],
            ['Nguyễn', 'nguyen'],
            ['Straße', 'strasse'],
            ['Ægir Œuvre', 'aegir oeuvre'],
        ])('should normalize "%s" to "%s"', (input, expected) => {
            expect(normalizeForSearch(input)).toBe(expected);
        });

        it('should leave an already normalized string unchanged', () => {
            expect(normalizeForSearch('robert')).toBe('robert');
        });

        it('should return an empty string for an empty input', () => {
            expect(normalizeForSearch('')).toBe('');
        });
    });

    describe('non-matching search terms', () => {
        it('should not match an unrelated search term', () => {
            expect(matches('Grégoire Dubois', 'Martin')).toBe(false);
        });

        it('should not turn distinct names into a match', () => {
            expect(matches('José Silva', 'Pedro')).toBe(false);
        });
    });
});
