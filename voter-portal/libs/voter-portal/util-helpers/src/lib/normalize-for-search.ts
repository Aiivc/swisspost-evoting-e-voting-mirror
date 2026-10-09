/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/**
 * Latin letters that carry a diacritic as an inseparable part of their glyph and therefore are NOT split into a base letter plus a combining mark
 * by Unicode NFD decomposition. They must be transliterated explicitly so that a search remains insensitive to accents and diacritics.
 */
const NON_DECOMPOSABLE_CHARACTERS: Record<string, string> = {
    ø: 'o',
    ł: 'l',
    đ: 'dj',
    ð: 'd',
    æ: 'ae',
    œ: 'oe',
    ß: 'ss',
    þ: 'th',
};

const NON_DECOMPOSABLE_CHARACTERS_REGEX = new RegExp(
    `[${Object.keys(NON_DECOMPOSABLE_CHARACTERS).join('')}]`,
    'g',
);

/**
 * Normalizes a string so that it can be compared in a way that is insensitive to case, accents and diacritics.
 *
 * The normalization lower-cases the input, decomposes accented characters via Unicode NFD and strips the resulting combining marks, then replaces the
 * remaining non-decomposable Latin letters (for example ø, ł, đ) with their unaccented equivalent.
 *
 * @param text the string to normalize.
 * @returns the lower-cased, accent- and diacritic-free representation of {@link text}.
 */
export function normalizeForSearch(text: string): string {
    return text
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .replace(
            NON_DECOMPOSABLE_CHARACTERS_REGEX,
            character => NON_DECOMPOSABLE_CHARACTERS[character],
        );
}
