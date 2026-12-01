/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {FailedValidationError} from "./failed-validation-error";
import {checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {isWellFormedUtf16} from "crypto-primitives-ts/lib/esm/conversions";
import {BALLOT_CASTING_KEY_LENGTH, ID_LENGTH, MAXIMUM_XS_TOKEN_LENGTH} from "../constants";
import {TranslatableText} from "e-voting-libraries-ui-kit";

const BASE64_REGEX: string = "^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==|[A-Za-z0-9+/]{4})$";
const BASE16_ALPHABET: string = "a-fA-F0-9";
const BLANK_ALPHABET: string = String.raw`\u0009-\u000D\u001C-\u0020\u00A0\u1680\u2000-\u200A\u2028\u2029\u202F\u205F\u3000\uFEFF`;
const BLANK_REGEX: RegExp = new RegExp(`^[${BLANK_ALPHABET}]*$`);

/**
 * Validates that the input string is in Base16 alphabet with lowercase and has length of 32.
 * The alphabet corresponds to the uppercase and lowercase version of "Table 5: The Base 16 Alphabet" from RFC3548.
 *
 * @param {string} toValidate - the string to validate. Must be non-null.
 *
 * @throws NullPointerError if the input string is null.
 * @throws FailedValidationError if the input string validation fails.
 *
 * @returns {string} - the validated input string.
 */
export function validateUUID(toValidate: string): string {
	checkNotNull(toValidate);
	return validateInAlphabet(toValidate, `^[${BASE16_ALPHABET}]{${ID_LENGTH}}$`);
}

/**
 * Validates that the input string is in Base64 lowercase alphabet including padding "=".
 * The alphabet corresponds to "Table 1: The Base 64 Alphabet" from RFC3548.
 *
 * @param {string} toValidate - the string to validate. Must be non-null.
 *
 * @throws NullPointerError if the input string is null.
 * @throws FailedValidationError if the input length is not a multiple of 4 or if the input string validation fails.
 *
 * @returns {string} - the validated input string.
 */
export function validateBase64String(toValidate: string): string {
	checkNotNull(toValidate);
	if (toValidate.length % 4 !== 0) {
		throw new FailedValidationError(`The length of the Base64 string must be a multiple of 4. [length: ${toValidate.length}]`);
	}
	return validateInAlphabet(toValidate, BASE64_REGEX);
}

/**
 * Validates a Ballot Casting Key.
 * @param {string} ballotCastingKey - the ballot casting key. Must be non-null.
 *
 * @throws NullPointerError if the ballot casting key is null.
 * @throws FailedValidationError if the ballot casting key does not have the correct size, is not numeric or contains only zeros.
 */
export function validateBallotCastingKey(ballotCastingKey: string): void {
	checkNotNull(ballotCastingKey);
	if (ballotCastingKey.length !== BALLOT_CASTING_KEY_LENGTH) {
		throw new FailedValidationError("The ballot casting key must have the correct size");
	}
	if (!/^\d+$/.test(ballotCastingKey)) {
		throw new FailedValidationError("The ballot casting key must be a numeric value");
	}
	if (/^0+$/.test(ballotCastingKey)) {
		throw new FailedValidationError("The ballot casting key must contain at least one non-zero element");
	}
}

/**
 * Validates that the input string is a valid non blank UTF8 string.
 *
 * A string is blank if it is empty or if it contains only characters of the blank alphabet, according to the section "Blank Alphabet" in the
 * crypto-primitives specification. e-voting-libraries uses the same alphabet, so that both validations give the same result.
 *
 * @param {string} toValidate - the string to validate. Must be non-null.
 *
 * @throws NullPointerError if the input string is null.
 * @throws FailedValidationError if the input string is blank or is not a valid UTF-8 string.
 *
 * @return {string} - the validated input string.
 */
export function validateNonBlankUCS(toValidate: string): string {
	checkNotNull(toValidate);
	if (BLANK_REGEX.test(toValidate)) {
		throw new FailedValidationError("String to validate must not be blank.");
	}

	if (!isWellFormedUtf16(toValidate)) {
		throw new FailedValidationError("The string cannot be encoded as UTF-8 because it contains an unpaired UTF-16 surrogate.");
	}
	return toValidate;
}

/**
 * Validates that the input string is a valid xml xs:token.
 *
 * @param {string} toValidate - the string to validate. Must be non-null.
 *
 * @returns {string}
 */
export function validateXsToken(toValidate: string): string {
	checkNotNull(toValidate);

	return validateInAlphabet(toValidate, String.raw`^[\w-]{1,${MAXIMUM_XS_TOKEN_LENGTH}}$`);
}

/**
 * Validates the input string match the given pattern.
 *
 * @param {string} toValidate - the string to validate. Must be non-null.
 * @param {string} pattern - the pattern to match. Must be non-null.
 *
 * @returns {string}
 */
export function validateInAlphabet(toValidate: string, pattern: string): string {
	checkNotNull(toValidate);
	checkNotNull(pattern);

	const regExp: RegExp = new RegExp(pattern);
	if (!toValidate.match(regExp)) {
		throw new FailedValidationError(`The given string does not comply with the required format. [string: ${toValidate}, format: ${pattern}].`);
	}
	return toValidate;
}

/**
 * Validates that the translatable text contains the expected number of languages. And the values are valid non blank UTF8 string.
 *
 * @param {string} toValidate - the {@link TranslatableText} to validate. Must be non-null.
 *
 * @throws NullPointerError if the translatable text is null.
 * @throws FailedValidationError if the translatable text does not contain all supported languages, contains an unsupported language or if a
 * translation validation fails.
 *
 * @returns {string}
 */
export function validateTranslatableText(toValidate: TranslatableText): TranslatableText {
	checkNotNull(toValidate);

	const supportedLanguages: ImmutableArray<string> = ImmutableArray.of('DE', 'FR', 'IT', 'RM');
	if (supportedLanguages.length !== Object.entries(toValidate).length) {
		throw new FailedValidationError("The text must contain all languages.");
	}

	Object.entries(toValidate).forEach(([language, translation]) => {
		if (!supportedLanguages.elements().includes(language)) {
			throw new FailedValidationError(`The language ${language} is not supported.`);
		}
		validateNonBlankUCS(translation);
	});

	return toValidate;
}
