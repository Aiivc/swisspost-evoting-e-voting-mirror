/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AbstractControl } from '@angular/forms';
import { normalizeWriteIn, WriteInValidators } from './write-in-input.validators';

describe('WriteInValidators', () => {
    describe('normalizeWriteIn', () => {
        it('should trim leading and trailing whitespace', () => {
            expect(normalizeWriteIn('  John Doe  ')).toBe('John Doe');
        });

        it('should collapse inner whitespace runs into a single space', () => {
            expect(normalizeWriteIn('john    doe')).toBe('john doe');
        });

        it('should normalize tabs and newlines', () => {
            expect(normalizeWriteIn('john\t\ndoe')).toBe('john doe');
        });

        it('should return an empty string for blank values', () => {
            ['', '   ', null, undefined].forEach(value => {
                expect(normalizeWriteIn(value)).toBe('');
            });
        });
    });

    describe('format', () => {
        it('should return null if the control value is valid', () => {
            const control = { value: 'John Doe' } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(result).toBeNull();
        });

        it('should return null if the control value is only valid once normalized', () => {
            const control = { value: '  John   Doe  ' } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(result).toBeNull();
        });

        it('should return an error if the control value is empty', () => {
            const control = { value: '' } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(result).toEqual({ incorrectFormat: true });
        });

        it('should return an error if the control value only contains whitespace', () => {
            const control = { value: '   ' } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(result).toEqual({ incorrectFormat: true });
        });

        it('should return an error if the control value is nullish', () => {
            [null, undefined].forEach(value => {
                const control = { value } as AbstractControl;
                const result = WriteInValidators.format(control);
                expect(result).toEqual({ incorrectFormat: true });
            });
        });

        it('should return an error if the control value exceeds the max length', () => {
            const longString = `${'a'.repeat(47)} ${'a'.repeat(48)}`;
            const control = { value: longString } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(longString.length).toBe(96);
            expect(result).toEqual({ incorrectFormat: true });
        });

        it('should return null if the control value only fits the max length once normalized', () => {
            const rawValue = `  ${'a'.repeat(47)}   ${'a'.repeat(47)}  `;
            const control = { value: rawValue } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(rawValue.length).toBeGreaterThan(95);
            expect(normalizeWriteIn(rawValue).length).toBe(95);
            expect(result).toBeNull();
        });

        it('should return an error if the control value has incorrect format', () => {
            const control = { value: 'JohnDoe' } as AbstractControl;
            const result = WriteInValidators.format(control);
            expect(result).toEqual({ incorrectFormat: true });
        });
    });

    describe('characters', () => {
        const alphabet = ' abcdefghijklmnopqrstuvwxyz';

        it('should return null if the control value contains only valid characters', () => {
            const control = { value: 'abc' } as AbstractControl;
            const validator = WriteInValidators.characters(alphabet);
            const result = validator(control);
            expect(result).toBeNull();
        });

        it('should return null if the control value contains only valid characters once normalized', () => {
            ['  abc  ', 'abc   def'].forEach(value => {
                const control = { value } as AbstractControl;
                const validator = WriteInValidators.characters(alphabet);
                const result = validator(control);
                expect(result).toBeNull();
            });
        });

        it('should return an error if the control value contains invalid characters', () => {
            ['abc!', 'ab-cd'].forEach(value => {
                const control = { value } as AbstractControl;
                const validator = WriteInValidators.characters(alphabet);
                const result = validator(control);
                expect(result).toEqual({ incorrectCharacters: true });
            });
        });
    });

    describe('allowed', () => {
        const allowedWriteIns = new Set(['John Doe', 'Jane Smith']);

        it('should return null if no chosen write-ins are provided', () => {
            const control = { value: 'John Doe' } as AbstractControl;
            const validator = WriteInValidators.allowed(undefined, new Set());
            const result = validator(control);
            expect(result).toBeNull();
        });

        it('should return null if the control value is allowed', () => {
            ['John Doe', 'John Snow'].forEach(v => {
                const control = { value: v } as AbstractControl;
                const validator = WriteInValidators.allowed(
                    allowedWriteIns,
                    new Set(['John Snow']),
                );
                const result = validator(control);
                expect(result).toBeNull();
            });
        });

        it('should return null if the control value is allowed once normalized', () => {
            ['  John   Doe  ', ' John    Snow '].forEach(v => {
                const control = { value: v } as AbstractControl;
                const validator = WriteInValidators.allowed(
                    allowedWriteIns,
                    new Set(['John Snow']),
                );
                const result = validator(control);
                expect(result).toBeNull();
            });
        });

        it('should return an error if the control value is not allowed', () => {
            const control = { value: 'John Snow' } as AbstractControl;
            const validator = WriteInValidators.allowed(allowedWriteIns, new Set());
            const result = validator(control);
            expect(result).toEqual({ notSelectedInPrimary: true });
        });
    });
});
