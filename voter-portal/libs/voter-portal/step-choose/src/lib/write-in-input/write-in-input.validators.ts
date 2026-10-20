/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

const WRITE_IN_MAX_LENGTH = 95;

export class WriteInValidators {
    static format(control: AbstractControl): ValidationErrors | null {
        return writeInFormatValidator(control);
    }

    static characters(alphabet: string): ValidatorFn {
        return writeInCharactersValidator(alphabet);
    }

    static allowed(
        allowedWriteIns: Set<string> | undefined,
        implicitWriteIns: Set<string>,
    ): ValidatorFn {
        return allowedWriteInValidator(allowedWriteIns, implicitWriteIns);
    }
}

export function normalizeWriteIn(rawValue: string | null | undefined): string {
    return (rawValue ?? '').trim().split(/\s+/).join(' ');
}

function writeInFormatValidator(control: AbstractControl): ValidationErrors | null {
    const normalizedValue = normalizeWriteIn(control.value);
    const hasCorrectLength = !!normalizedValue && normalizedValue.length <= WRITE_IN_MAX_LENGTH;
    const hasCorrectFormat = /^\S+\s\S.*$/.test(normalizedValue);
    return hasCorrectLength && hasCorrectFormat ? null : { incorrectFormat: true };
}

function writeInCharactersValidator(alphabet: string): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
        const normalizedValue = normalizeWriteIn(control.value);
        const matchAlphabet = new RegExp(`^[${alphabet}]+$`).test(normalizedValue);
        return matchAlphabet ? null : { incorrectCharacters: true };
    };
}

function allowedWriteInValidator(
    allowedWriteIns: Set<string> | undefined,
    implicitWriteIns: Set<string>,
): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
        const normalizedValue = normalizeWriteIn(control.value);
        const isAllowed =
            !allowedWriteIns ||
            allowedWriteIns.has(normalizedValue) ||
            implicitWriteIns.has(normalizedValue);
        return isAllowed ? null : { notSelectedInPrimary: true };
    };
}
