/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {Base64Service} from "crypto-primitives-ts/lib/esm/math/base64_service";
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {BASE64_ALPHABET} from "crypto-primitives-ts/lib/esm/math/base64-alphabet";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {stringToByteArray} from "crypto-primitives-ts/lib/esm/conversions";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ImmutableUint8Array} from "crypto-primitives-ts/lib/esm/immutable_uint8Array";
import {FailedValidationError} from "../../../src/domain/validations/failed-validation-error";
import {
	validateBallotCastingKey,
	validateBase64String,
	validateNonBlankUCS,
	validateUUID,
	validateXsToken
} from "../../../src/domain/validations/validations";

import authenticateVoterResponseJson from "../../tools/data/authenticate-voter-response.json";

describe('Validations methods', function (): void {
	describe('validateUUID', function (): void {
		test('with valid argument should validate and return a UUID', function (): void {
			expect(() => validateUUID(authenticateVoterResponseJson.voterAuthenticationData.electionEventId)).not.toThrow();
		});

		test('with null argument should throw a NullPointerError', function (): void {
			expect(() => validateUUID(null)).toThrow(new NullPointerError());
		});
	})

	describe('validateBase64String', function (): void {
		test('with null argument should throw NullPointerError', function (): void {
			expect(() => validateBase64String(null))
				.toThrow(new NullPointerError());
		});

		test('with argument of invalid size should throw a FailedValidationError', function (): void {
			const invalidSizeStrings = ['ab=', 'abcdef='];

			invalidSizeStrings.forEach(invalidSizeString => {
				expect(() => validateBase64String(invalidSizeString))
					.toThrow(new FailedValidationError(`The length of the Base64 string must be a multiple of 4. [length: ${invalidSizeString.length}]`));
			});
		});

		test('with empty argument should throw an FailedValidationError', function (): void {
			expect(() => validateBase64String(''))
				.toThrow(FailedValidationError);
		});

		test('with arguments not in alphabet should throw a FailedValidationError', function (): void {
			const invalidBase64Strings = ['àb==', 'àbç=', 'àbçd'];

			invalidBase64Strings.forEach(invalidBase64String => {
				expect(() => validateBase64String(invalidBase64String))
					.toThrow(FailedValidationError);
			});
		});

		test('with valid arguments should validate and return a base64 string', function (): void {
			const validBase64Strings = ['ab==', 'abc=', 'abcd', 'abcdef==', 'abcdefg=', 'abcdefgh'];

			validBase64Strings.forEach(validBase64String => {
				expect(validateBase64String(validBase64String))
					.toBe(validBase64String);
			});
		});

		test('with 100 random arguments should validate and return a base64 string or throw', (): void => {
			const randomService: RandomService = new RandomService();
			const base64service: Base64Service = new Base64Service();
			for (let i = 0; i < 100; i++) {
				const randomInteger: ImmutableBigInteger = randomService.genRandomInteger(ImmutableBigInteger.fromNumber(100));
				const randomString: string = randomService.genRandomString(randomInteger.intValue(), BASE64_ALPHABET);
				const convertedToByteArray: ImmutableUint8Array = stringToByteArray(randomString);
				const randomBase64String: string = base64service.base64Encode(convertedToByteArray.value());
				if (randomBase64String.length === 0) {
					expect(() => validateBase64String(randomBase64String)).toThrow(FailedValidationError);
				} else if (randomBase64String.length % 4 === 0) {
					expect(validateBase64String(randomBase64String)).toBe(randomBase64String);
				}
			}
		});


	});

	describe('validateBallotCastingKey', function () {
		test('with null argument should throw a NullPointerError', () => {
			expect(() => validateBallotCastingKey(null)).toThrow(new NullPointerError());
		});

		test('with ballot casting key wrong size should throw a FailedValidationError', () => {
			expect(() => validateBallotCastingKey('12345678')).toThrow(new FailedValidationError("The ballot casting key must have the correct size"));
			expect(() => validateBallotCastingKey('1234567890')).toThrow(new FailedValidationError("The ballot casting key must have the correct size"));
		});

		test('with non numerical values should throw a FailedValidationError', function (): void {
			expect(() => validateBallotCastingKey('1234P6789')).toThrow(new FailedValidationError("The ballot casting key must be a numeric value"));
		});

		test(' with all zero string should throw a FailedValidationError', function (): void {
			expect(() => validateBallotCastingKey('000000000')).toThrow(new FailedValidationError("The ballot casting key must contain at least one non-zero element"));
		});
	});

	describe('validateNonBlankUCS', function (): void {
		const blankCharacters: string[] = [0x0009, 0x000A, 0x000B, 0x000C, 0x000D, 0x001C, 0x001D, 0x001E, 0x001F, 0x0020, 0x00A0, 0x1680, 0x2000,
			0x2001, 0x2002, 0x2003, 0x2004, 0x2005, 0x2006, 0x2007, 0x2008, 0x2009, 0x200A, 0x2028, 0x2029, 0x202F, 0x205F, 0x3000, 0xFEFF]
			.map(codePoint => String.fromCodePoint(codePoint));

		test('with null argument should throw a NullPointerError', function (): void {
			expect(() => validateNonBlankUCS(null)).toThrow(new NullPointerError());
		});

		test('with empty argument should throw a FailedValidationError', function (): void {
			expect(() => validateNonBlankUCS('')).toThrow(new FailedValidationError("String to validate must not be blank."));
		});

		test.each(blankCharacters)('with a string made only of the blank character %p should throw a FailedValidationError',
			function (blankCharacter: string): void {
				expect(() => validateNonBlankUCS(blankCharacter)).toThrow(new FailedValidationError("String to validate must not be blank."));
				expect(() => validateNonBlankUCS(blankCharacter.repeat(3)))
					.toThrow(new FailedValidationError("String to validate must not be blank."));
			});

		test.each(['\u0008', '\u001B', '\u0021', '\u0085', '\u009F', '\u167F', '\u1681', '\u180E', '\u200B', '\u2027', '\u202A', '\u205E', '\u2060',
			'\u2FFF', '\u3001', '\uFEFE'])(
			'with a string made only of the non-blank character %p adjacent to or historically confused with the blank alphabet should return input',
			function (nonBlankCharacter: string): void {
				expect(validateNonBlankUCS(nonBlankCharacter)).toBe(nonBlankCharacter);
			});

		test('with a blank character between non-blank characters should return input', function (): void {
			const validInput: string = 'a\u00A0b';
			expect(validateNonBlankUCS(validInput)).toBe(validInput);
		});

		test.each(['x\u00A0\uFEFF', '\u001C\u2007x'])('with a non-blank character next to blank characters (%p) should return input',
			function (input: string): void {
				expect(validateNonBlankUCS(input)).toBe(input);
			});

		test('with valid input should return input', function (): void {
			const validInput = 'Valid input with (€&%)';
			expect(validateNonBlankUCS(validInput)).toBe(validInput);
		});

		test('with an unpaired surrogate should throw a FailedValidationError', function (): void {
			const unpairedSurrogateInputs = ['a\uD800b', 'a\uDBFFb', 'a\uDC00b', 'a\uDFFFb', 'a\uDC00\uD800b', '\uD800', '\uDFFF', '\uD83Dab',
				'ab\uDE00'];

			unpairedSurrogateInputs.forEach(unpairedSurrogateInput => {
				expect(() => validateNonBlankUCS(unpairedSurrogateInput))
					.toThrow(new FailedValidationError("The string cannot be encoded as UTF-8 because it contains an unpaired UTF-16 surrogate."));
			});
		});

		test('with a valid surrogate pair should return input', function (): void {
			const surrogatePairInputs = ['\uD83D\uDE00', 'a\uD83D\uDE00b', '\uD83D\uDE00 at the start', 'at the end \uD83D\uDE00'];

			surrogatePairInputs.forEach(surrogatePairInput => {
				expect(validateNonBlankUCS(surrogatePairInput)).toBe(surrogatePairInput);
			});
		});
	});

	describe('validateXsToken', function (): void {
		test('with null argument should throw a NullPointerError', function (): void {
			expect(() => validateXsToken(null)).toThrow(new NullPointerError());
		});

		test('with an invalid token should throw a FailedValidationError', function (): void {
			const invalidXMLTokens = [' a  b', 'abc  ', 'aposidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ', ' spacestart', 'space between', 'spaceend ', 'pk23]', 'asdacà!32', ' a p2o3m', '<xyz>'];

			invalidXMLTokens.forEach(invalidXMLToken => {
				expect(() => validateXsToken(invalidXMLToken))
					.toThrow(FailedValidationError);
			});
		});

		test('with a valid xs:token should return that token', function (): void {
			const validXMLTokens = ['123-456', 'abc123', '789xyz', 'xyz', 'a_token', 'another-token', 'aposidvnbq13458z'];

			validXMLTokens.forEach(validXMLToken => {
				expect(validateXsToken(validXMLToken)).toBe(validXMLToken);
			});
		});
	});

});
