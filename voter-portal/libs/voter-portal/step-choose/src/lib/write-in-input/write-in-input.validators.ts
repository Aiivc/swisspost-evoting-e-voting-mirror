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

function writeInFormatValidator(control: AbstractControl): ValidationErrors | null {
    const hasCorrectLength = !!control.value && control.value.length <= WRITE_IN_MAX_LENGTH;
    const hasCorrectFormat = /^\S+\s\S.*$/.test(control.value);
    return hasCorrectLength && hasCorrectFormat ? null : { incorrectFormat: true };
}

function writeInCharactersValidator(alphabet: string): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
        const matchAlphabet = new RegExp(`^[${alphabet}]+$`).test(control.value);
        return matchAlphabet ? null : { incorrectCharacters: true };
    };
}

function allowedWriteInValidator(
    allowedWriteIns: Set<string> | undefined,
    implicitWriteIns: Set<string>,
): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
        const isAllowed =
            !allowedWriteIns ||
            allowedWriteIns.has(control.value) ||
            implicitWriteIns.has(control.value);
        return isAllowed ? null : { notSelectedInPrimary: true };
    };
}
