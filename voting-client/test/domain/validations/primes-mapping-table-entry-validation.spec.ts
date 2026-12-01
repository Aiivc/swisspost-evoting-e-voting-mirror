/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {FailedValidationError} from "../../../src/domain/validations/failed-validation-error";
import {
	validate,
	validateActualVotingOption,
	validateCorrectnessInformation,
	validateSemanticInformation
} from "../../../src/domain/validations/primes-mapping-table-entry-validation";

import authenticateVoterResponseJson from "../../tools/data/authenticate-voter-response.json";
import {PrimesMappingTableEntry} from "../../../src/domain/election/primes-mapping-table-entry";
import {
	ACTUAL_VOTING_OPTION_DELIMITER,
	CORRECTNESS_INFORMATION_CANDIDATE_PREFIX,
	CORRECTNESS_INFORMATION_DELIMITER,
	CORRECTNESS_INFORMATION_LIST_PREFIX,
	EMPTY_CANDIDATE_POSITION,
	SEMANTIC_INFORMATION_DELIMITER,
	WRITE_IN_POSITION
} from "../../../src/domain/constants";
import {VotingOptionType} from "../../../src/domain/election/voting-option.type";
import {PrimitivesParams} from "../../../src/domain/primitives-params.types";
import {parsePrimitivesParams} from "../../../src/domain/primitives-params-parser";

describe('Primes mapping table entry validation method', function (): void {

	let pTable: PrimesMappingTableEntry;

	beforeAll(() => {
		const primitivesParams: PrimitivesParams = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		);

		pTable = primitivesParams.primesMappingTable.pTable.get(0);
	});

	describe('validate', function (): void {
		test('should fail with null actual voting option', function (): void {
			expect(() => validate(null, pTable.encodedVotingOption, pTable.semanticInformation, pTable.correctnessInformation))
				.toThrow(NullPointerError);
		});

		test('should fail with null encoded voting option', function (): void {
			expect(() => validate(pTable.actualVotingOption, null, pTable.semanticInformation, pTable.correctnessInformation))
				.toThrow(NullPointerError);
		});

		test('should fail with null semantic information', function (): void {
			expect(() => validate(pTable.actualVotingOption, pTable.encodedVotingOption, null, pTable.correctnessInformation))
				.toThrow(NullPointerError);
		});

		test('should fail with null correctness information', function (): void {
			expect(() => validate(pTable.actualVotingOption, pTable.encodedVotingOption, pTable.semanticInformation, null))
				.toThrow(NullPointerError);
		});

		test('should fail with invalid actual voting option', function (): void {
			expect(() => validate('a|b|%', pTable.encodedVotingOption, pTable.semanticInformation, pTable.correctnessInformation))
				.toThrow(FailedValidationError);
		});

		test('should fail with invalid semantic information', function (): void {
			expect(() => validate(pTable.actualVotingOption, pTable.encodedVotingOption, 'invalidUTF8\uDFFF', pTable.correctnessInformation))
				.toThrow(FailedValidationError);
		});

		test('should fail with invalid correctness information', function (): void {
			expect(() => validate(pTable.actualVotingOption, pTable.encodedVotingOption, pTable.semanticInformation, '|%'))
				.toThrow(IllegalArgumentError);
		});

		test('should accept valid option and information', function (): void {
			expect(() => validate(pTable.actualVotingOption, pTable.encodedVotingOption, pTable.semanticInformation, pTable.correctnessInformation))
				.not.toThrow();
		});
	});

	describe('validateActualVotingOption', function (): void {
		test('should fail with null actual voting option', function (): void {
			expect(() => validateActualVotingOption(null)).toThrow(NullPointerError);
		});

		test.each(['', ' ', 'a', 'a|b|c|d', 'a|b||'])('should fail with invalid number of identifications', function (invalidActualVotingOption: string): void {
			expect(() => validateActualVotingOption(invalidActualVotingOption))
				.toThrow(new IllegalArgumentError(`The actual voting option should be either two or three identifications concatenated using ${ACTUAL_VOTING_OPTION_DELIMITER}.`));
		});

		test('should fail with non-integer candidate accumulation', function (): void {
			expect(() => validateActualVotingOption('a|b|c'))
				.toThrow(new IllegalArgumentError('The candidate accumulation must be a non-negative number converted to a string'));
		});

		test('should fail with negative candidate accumulation', function (): void {
			expect(() => validateActualVotingOption('a|b|-1'))
				.toThrow(new IllegalArgumentError('The candidate accumulation must be a non-negative number converted to a string'));
		});

		test.each([
			'8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF|0',
			'ap|éosidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ',
			'ch_test|abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY',
			'a|b|%'
		])('should fail with invalid xml xs:token', function (invalidActualVotingOption: string): void {
			expect(() => validateActualVotingOption(invalidActualVotingOption)).toThrow(FailedValidationError);
		});

		test.each(['|', '|a|b', 'a|', 'a||b', 'a|b|'])('should fail with malformed structure', function (invalidActualVotingOption: string): void {
			expect(() => validateActualVotingOption(invalidActualVotingOption)).toThrow(FailedValidationError);
		});

		test.each([
			'ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572',
			'ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572|0',
			'ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572|1'
		])('should accept actual voting option with allowed number of identifications as xml xs:tokens', function (validActualVotingOption: string): void {
			expect(() => validateActualVotingOption(validActualVotingOption)).not.toThrow();
		});
	});

	describe('validateSemanticInformation', function (): void {
		test('should fail with null semantic information', function (): void {
			expect(() => validateSemanticInformation(null)).toThrow(NullPointerError);
		});

		test('should fail with empty semantic information', function (): void {
			expect(() => validateSemanticInformation(''))
				.toThrow(new FailedValidationError('String to validate must not be blank.'));
		});

		test('should fail with blank semantic information', function (): void {
			expect(() => validateSemanticInformation(' '))
				.toThrow(new FailedValidationError('String to validate must not be blank.'));
		});

		test.each(['BLANK|b|', 'BLANK|b||'])('should fail with trailing spaces', function (invalidSemanticInformation: string): void {
			expect(() => validateSemanticInformation(invalidSemanticInformation)).toThrow(FailedValidationError);
		});

		test('should fail with leading spaces', function (): void {
			expect(() => validateSemanticInformation('|BLANK|b')).toThrow(IllegalArgumentError);
		});

		test('should fail with semantic information with invalid UTF8', function (): void {
			expect(() => validateSemanticInformation('invalidUTF8\uDFFF')).toThrow(FailedValidationError);
		});

		test('should fail with no concatenation of strings', function (): void {
			expect(() => validateSemanticInformation('description (de, fr, it, rm)'))
				.toThrow(new IllegalArgumentError(`The semantic information should be at least 2 strings concatenated using ${SEMANTIC_INFORMATION_DELIMITER}.`));
		});

		test('should fail with invalid prefix semantic information', function (): void {
			const invalidPrefix = 'NON__BLANK|First|Jack|JJ|1956-02-02';
			expect(() => validateSemanticInformation(invalidPrefix))
				.toThrow(new IllegalArgumentError(`The semantic information prefix is not valid. [semanticInformation: ${invalidPrefix}]`));
		});

		test('should fail with invalid format', function (): void {
			const invalidFormat = `${VotingOptionType.NON_BLANK}${SEMANTIC_INFORMATION_DELIMITER}${WRITE_IN_POSITION}1`;
			expect(() => validateSemanticInformation(invalidFormat))
				.toThrow(new IllegalArgumentError(`The semantic information does not conform to any of the expected formats. [semanticInformation: ${invalidFormat}]`));
		});

		test.each([
			['blank candidate', VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION, `${VotingOptionType.BLANK}${SEMANTIC_INFORMATION_DELIMITER}blank position 1`],
			['blank candidate', VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION, `${VotingOptionType.BLANK}${SEMANTIC_INFORMATION_DELIMITER}${EMPTY_CANDIDATE_POSITION}1 blank`],
			['blank candidate', VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION, `${VotingOptionType.BLANK}${SEMANTIC_INFORMATION_DELIMITER}${EMPTY_CANDIDATE_POSITION}-1`],
			['blank candidate', VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION, `${VotingOptionType.BLANK}${SEMANTIC_INFORMATION_DELIMITER}${WRITE_IN_POSITION}1`],
			['write-in', VotingOptionType.WRITE_IN, WRITE_IN_POSITION, `${VotingOptionType.WRITE_IN}${SEMANTIC_INFORMATION_DELIMITER} write-in position 1`],
			['write-in', VotingOptionType.WRITE_IN, WRITE_IN_POSITION, `${VotingOptionType.WRITE_IN}${SEMANTIC_INFORMATION_DELIMITER}${WRITE_IN_POSITION}1 write-in`],
			['write-in', VotingOptionType.WRITE_IN, WRITE_IN_POSITION, `${VotingOptionType.WRITE_IN}${SEMANTIC_INFORMATION_DELIMITER}${WRITE_IN_POSITION}-1`],
			['write-in', VotingOptionType.WRITE_IN, WRITE_IN_POSITION, `${VotingOptionType.WRITE_IN}${SEMANTIC_INFORMATION_DELIMITER}${EMPTY_CANDIDATE_POSITION}1`],
		])('should fail with invalid format for blank candidate or write-in position', function (positionType: string, prefix: VotingOptionType, constant: string, invalidFormatSemanticInformation: string): void {
			expect(() => validateSemanticInformation(invalidFormatSemanticInformation))
				.toThrow(new IllegalArgumentError(`The semantic information of a ${positionType} position should be in the format ${prefix}${SEMANTIC_INFORMATION_DELIMITER}${constant}[position number].`));
		});

		test.each([
			`${VotingOptionType.NON_BLANK}|DE: description|FR: description|IT: description|RM: description`,
			`${VotingOptionType.BLANK}|DE: description|FR: description|IT: description|RM: description`,
			`${VotingOptionType.WRITE_IN}${SEMANTIC_INFORMATION_DELIMITER}${WRITE_IN_POSITION}0`
		])('should accept semantic information when valid UTF8 and prefix', function (validSemanticInformation: string): void {
			expect(() => validateSemanticInformation(validSemanticInformation)).not.toThrow();
		});
	});

	describe('validateCorrectnessInformation', function (): void {
		test('should fail with null correctness information', function (): void {
			expect(() => validateCorrectnessInformation(null)).toThrow(NullPointerError);
		});

		test('should fail with empty correctness information', function (): void {
			expect(() => validateCorrectnessInformation('')).toThrow(FailedValidationError);
		});

		test.each([
			'||',
			`${CORRECTNESS_INFORMATION_CANDIDATE_PREFIX}||`,
			`${CORRECTNESS_INFORMATION_CANDIDATE_PREFIX}|3aa38c9e-6e93-3159-91e1-c3da90681572|3aa38c9e-6e93-3159-91e1-c3da90681572`
		])('should fail with invalid number of identifications', function (invalidCorrectnessInformation: string): void {
			expect(() => validateCorrectnessInformation(invalidCorrectnessInformation))
				.toThrow(new IllegalArgumentError(`The correctness information should be either one identification or one prefix and one identification concatenated using ${CORRECTNESS_INFORMATION_DELIMITER}.`));
		});

		test.each([
			['', '|3aa38c9e-6e93-3159-91e1-c3da90681572'],
			['M', 'M|3aa38c9e-6e93-3159-91e1-c3da90681572'],
			['l', 'l|3aa38c9e-6e93-3159-91e1-c3da90681572'],
			['LC', 'LC|3aa38c9e-6e93-3159-91e1-c3da90681572']
		])('should fail with invalid prefix', function (prefix: string, invalidCorrectnessInformation: string): void {
			expect(() => validateCorrectnessInformation(invalidCorrectnessInformation))
				.toThrow(new IllegalArgumentError(`The correctness information must have either ${CORRECTNESS_INFORMATION_LIST_PREFIX} or ${CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} as prefix. [prefix: ${prefix}]`));
		});

		test('should fail with invalid xml xs:token correctness information', function (): void {
			expect(() => validateCorrectnessInformation(CORRECTNESS_INFORMATION_LIST_PREFIX + '%')).toThrow(FailedValidationError);
		});

		test.each([
			`${CORRECTNESS_INFORMATION_LIST_PREFIX}${CORRECTNESS_INFORMATION_DELIMITER}`,
			`${CORRECTNESS_INFORMATION_CANDIDATE_PREFIX}${CORRECTNESS_INFORMATION_DELIMITER}`,
			''
		])('should fail with blank identification', function (blankIdentification): void {
			expect(() => validateCorrectnessInformation(blankIdentification)).toThrow(FailedValidationError);
		});

		test.each([
			'3aa38c9e-6e93-3159-91e1-c3da90681572',
			`${CORRECTNESS_INFORMATION_LIST_PREFIX}${CORRECTNESS_INFORMATION_DELIMITER}3aa38c9e-6e93-3159-91e1-c3da90681572`,
			`${CORRECTNESS_INFORMATION_CANDIDATE_PREFIX}${CORRECTNESS_INFORMATION_DELIMITER}3aa38c9e-6e93-3159-91e1-c3da90681572`,
		])('should accept correctness information with allowed number of identifications as xml xs:tokens', function (validCorrectnessInformation: string): void {
			expect(() => validateCorrectnessInformation(validCorrectnessInformation)).not.toThrow();
		});
	});
});
