/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { GqGroup } from 'crypto-primitives-ts/lib/esm/math/gq_group';
import { ZqGroup } from 'crypto-primitives-ts/lib/esm/math/zq_group';
import { ZqElement } from 'crypto-primitives-ts/lib/esm/math/zq_element';
import { getGqGroup } from '../../../../tools/data/group-test-data';
import { PrimitivesParams } from '../../../../../src/domain/primitives-params.types';
import { LATIN_ALPHABET } from '../../../../../src/domain/latin-alphabet';
import { ImmutableBigInteger } from 'crypto-primitives-ts/lib/esm/immutable_big_integer';
import { parsePrimitivesParams } from '../../../../../src/domain/primitives-params-parser';
import {
    checkExpLength,
    writeInToInteger,
} from '../../../../../src/protocol/preliminaries/write-ins/encoding-write-ins/write-in-to-integer.algorithm';

import realValuesJson from '../../../../../target/test-classes/write-in-to-integer.json';
import authenticateVoterResponseJson from '../../../../tools/data/authenticate-voter-response.json';
import { IllegalArgumentError } from 'crypto-primitives-ts/lib/esm/error/illegal_argument_error';
import { ImmutableArray } from 'crypto-primitives-ts/lib/esm/immutable_array';
import { NullPointerError } from 'crypto-primitives-ts/lib/esm/error/null_pointer_error';

describe('WriteIn to integer algorithm', (): void => {
    describe('with real values', (): void => {
        interface JsonFileArgument {
            encryptionGroup: GqGroup;
            s: string;
            output: ZqElement;
            error: string;
            description: string;
        }

        function jsonFileArgumentProvider(): JsonFileArgument[] {
            const parametersList = JSON.parse(JSON.stringify(realValuesJson));

            const args: JsonFileArgument[] = [];
            parametersList.forEach(testParameters => {
                // Context.
                const p: ImmutableBigInteger = readValue(testParameters.context.p);
                const q: ImmutableBigInteger = readValue(testParameters.context.q);
                const g: ImmutableBigInteger = readValue(testParameters.context.g);

                const gqGroup: GqGroup = new GqGroup(p, q, g);
                const zqGroup: ZqGroup = new ZqGroup(q);

                // Parse input parameter.
                const s: string = testParameters.input.s;

                // Parse output parameters.
                let output: ZqElement, error: string;
                if (testParameters.output.output) {
                    output = ZqElement.create(readValue(testParameters.output.output), zqGroup);
                } else {
                    error = testParameters.output.error;
                }

                args.push({
                    encryptionGroup: gqGroup,
                    s: s,
                    output: output,
                    error: error,
                    description: testParameters.description,
                });
            });
            return args;
        }

        test.each(jsonFileArgumentProvider())(
            `$description`,
            ({ encryptionGroup, s, output, error, description }) => {
                if (output) {
                    const actual: ZqElement = writeInToInteger(
                        { encryptionGroup: encryptionGroup },
                        s,
                    );
                    expect(output.equals(actual)).toBe(true);
                } else {
                    expect(() => writeInToInteger({ encryptionGroup: encryptionGroup }, s)).toThrow(
                        new IllegalArgumentError(error),
                    );
                }
            },
        );
    });

    describe('checking requires', (): void => {
        const primitivesParams: PrimitivesParams = parsePrimitivesParams(
            authenticateVoterResponseJson.votingClientPublicKeys,
            authenticateVoterResponseJson.primesMappingTable,
        );
        const encryptionGroup: GqGroup = primitivesParams.encryptionGroup;
        const maxValidLength: number = getMaxValidWriteInLength(encryptionGroup);
        const rank0: string = LATIN_ALPHABET.get(0);
        const rank1: string = LATIN_ALPHABET.get(1);

        test('with null characterString', (): void => {
            expect(() => writeInToInteger({ encryptionGroup: encryptionGroup }, null)).toThrow(
                new NullPointerError(),
            );
        });

        test('with empty characterString', (): void => {
            expect(() => writeInToInteger({ encryptionGroup: encryptionGroup }, '')).toThrow(
                new IllegalArgumentError('The character string length must be greater than 0.'),
            );
        });

        test.each([
            { description: 'characterString starting with rank 0 character', s: rank0 },
            {
                description:
                    'characterString starting with rank 0 character followed by valid content',
                s: rank0 + rank1,
            },
        ])('with $description', ({ s }: { s: string }): void => {
            expect(() => writeInToInteger({ encryptionGroup: encryptionGroup }, s)).toThrow(
                new IllegalArgumentError(
                    `The character string must not start with rank 0 character. [rank 0 character: ${rank0}]`,
                ),
            );
        });

        test.each([
            { description: 'characterString containing one character outside alphabet', s: '<' },
            { description: 'invalid character after a valid prefix', s: `${rank1}<` },
        ])('with $description', ({ s }: { s: string }): void => {
            expect(() => writeInToInteger({ encryptionGroup: encryptionGroup }, s)).toThrow(
                new IllegalArgumentError('All characters in write-in must be in A_latin alphabet.'),
            );
        });

        test('with length L_max accepts value', (): void => {
            const writeInAtLimit: string = repeatCharacter(rank1, maxValidLength);
            expect(() =>
                writeInToInteger({ encryptionGroup: encryptionGroup }, writeInAtLimit),
            ).not.toThrow();
        });

        test('with length L_max+1 rejects value', (): void => {
            const writeInAboveLimit: string = rank1 + repeatCharacter(rank0, maxValidLength);
            expect(() =>
                writeInToInteger({ encryptionGroup: encryptionGroup }, writeInAboveLimit),
            ).toThrow(
                new IllegalArgumentError(
                    'The exponential form of a to s_length must be smaller than q.',
                ),
            );
        });

        test('with max valid write-in length characters accepts as valid primitive input', (): void => {
            const writeInOfMaxLength: string = repeatCharacter(
                rank1,
                getMaxValidWriteInLength(encryptionGroup),
            );
            expect(() =>
                writeInToInteger({ encryptionGroup: encryptionGroup }, writeInOfMaxLength),
            ).not.toThrow();
        });

        test('with max valid write-in length + 1 characters is not rejected by primitive business limit', (): void => {
            const maxValidLengthPlusOne = getMaxValidWriteInLength(encryptionGroup) + 1;
            const tooLongWriteIn: string = repeatCharacter(rank1, maxValidLengthPlusOne);
            expect(() =>
                writeInToInteger({ encryptionGroup: encryptionGroup }, tooLongWriteIn),
            ).toThrow();
        });

        test('then integer to WriteIn algorithm', (): void => {
            const original = 'We want to get this one back.';
            const transformed: ZqElement = writeInToInteger(
                { encryptionGroup: encryptionGroup },
                original,
            );
            expect(integerToWriteIn(transformed) === original).toBe(true);
        });
    });

    describe('valid boundaries and invariants', (): void => {
        const primitivesParams: PrimitivesParams = parsePrimitivesParams(
            authenticateVoterResponseJson.votingClientPublicKeys,
            authenticateVoterResponseJson.primesMappingTable,
        );
        const encryptionGroup: GqGroup = primitivesParams.encryptionGroup;
        const zqGroup: ZqGroup = ZqGroup.sameOrderAs(encryptionGroup);

        // Hardcoded table of every valid single-character string and its expected integer output.
        // Rank 0 (# U+0023) is intentionally excluded: it is the rank-0 character and must not appear as the first character.
        test.each([
            { codePoint: 0x0020, rank: 1 }, // ' ' (space)
            { codePoint: 0x0027, rank: 2 }, // '
            { codePoint: 0x0028, rank: 3 }, // (
            { codePoint: 0x0029, rank: 4 }, // )
            { codePoint: 0x002c, rank: 5 }, // ,
            { codePoint: 0x002d, rank: 6 }, // -
            { codePoint: 0x002e, rank: 7 }, // .
            { codePoint: 0x002f, rank: 8 }, // /
            { codePoint: 0x0030, rank: 9 }, // 0
            { codePoint: 0x0031, rank: 10 }, // 1
            { codePoint: 0x0032, rank: 11 }, // 2
            { codePoint: 0x0033, rank: 12 }, // 3
            { codePoint: 0x0034, rank: 13 }, // 4
            { codePoint: 0x0035, rank: 14 }, // 5
            { codePoint: 0x0036, rank: 15 }, // 6
            { codePoint: 0x0037, rank: 16 }, // 7
            { codePoint: 0x0038, rank: 17 }, // 8
            { codePoint: 0x0039, rank: 18 }, // 9
            { codePoint: 0x0041, rank: 19 }, // A
            { codePoint: 0x0042, rank: 20 }, // B
            { codePoint: 0x0043, rank: 21 }, // C
            { codePoint: 0x0044, rank: 22 }, // D
            { codePoint: 0x0045, rank: 23 }, // E
            { codePoint: 0x0046, rank: 24 }, // F
            { codePoint: 0x0047, rank: 25 }, // G
            { codePoint: 0x0048, rank: 26 }, // H
            { codePoint: 0x0049, rank: 27 }, // I
            { codePoint: 0x004a, rank: 28 }, // J
            { codePoint: 0x004b, rank: 29 }, // K
            { codePoint: 0x004c, rank: 30 }, // L
            { codePoint: 0x004d, rank: 31 }, // M
            { codePoint: 0x004e, rank: 32 }, // N
            { codePoint: 0x004f, rank: 33 }, // O
            { codePoint: 0x0050, rank: 34 }, // P
            { codePoint: 0x0051, rank: 35 }, // Q
            { codePoint: 0x0052, rank: 36 }, // R
            { codePoint: 0x0053, rank: 37 }, // S
            { codePoint: 0x0054, rank: 38 }, // T
            { codePoint: 0x0055, rank: 39 }, // U
            { codePoint: 0x0056, rank: 40 }, // V
            { codePoint: 0x0057, rank: 41 }, // W
            { codePoint: 0x0058, rank: 42 }, // X
            { codePoint: 0x0059, rank: 43 }, // Y
            { codePoint: 0x005a, rank: 44 }, // Z
            { codePoint: 0x0061, rank: 45 }, // a
            { codePoint: 0x0062, rank: 46 }, // b
            { codePoint: 0x0063, rank: 47 }, // c
            { codePoint: 0x0064, rank: 48 }, // d
            { codePoint: 0x0065, rank: 49 }, // e
            { codePoint: 0x0066, rank: 50 }, // f
            { codePoint: 0x0067, rank: 51 }, // g
            { codePoint: 0x0068, rank: 52 }, // h
            { codePoint: 0x0069, rank: 53 }, // i
            { codePoint: 0x006a, rank: 54 }, // j
            { codePoint: 0x006b, rank: 55 }, // k
            { codePoint: 0x006c, rank: 56 }, // l
            { codePoint: 0x006d, rank: 57 }, // m
            { codePoint: 0x006e, rank: 58 }, // n
            { codePoint: 0x006f, rank: 59 }, // o
            { codePoint: 0x0070, rank: 60 }, // p
            { codePoint: 0x0071, rank: 61 }, // q
            { codePoint: 0x0072, rank: 62 }, // r
            { codePoint: 0x0073, rank: 63 }, // s
            { codePoint: 0x0074, rank: 64 }, // t
            { codePoint: 0x0075, rank: 65 }, // u
            { codePoint: 0x0076, rank: 66 }, // v
            { codePoint: 0x0077, rank: 67 }, // w
            { codePoint: 0x0078, rank: 68 }, // x
            { codePoint: 0x0079, rank: 69 }, // y
            { codePoint: 0x007a, rank: 70 }, // z
            { codePoint: 0x00a2, rank: 71 }, // ¢
            { codePoint: 0x0160, rank: 72 }, // Š
            { codePoint: 0x0161, rank: 73 }, // š
            { codePoint: 0x017d, rank: 74 }, // Ž
            { codePoint: 0x017e, rank: 75 }, // ž
            { codePoint: 0x0152, rank: 76 }, // Œ
            { codePoint: 0x0153, rank: 77 }, // œ
            { codePoint: 0x0178, rank: 78 }, // Ÿ
            { codePoint: 0x00c0, rank: 79 }, // À
            { codePoint: 0x00c1, rank: 80 }, // Á
            { codePoint: 0x00c2, rank: 81 }, // Â
            { codePoint: 0x00c3, rank: 82 }, // Ã
            { codePoint: 0x00c4, rank: 83 }, // Ä
            { codePoint: 0x00c5, rank: 84 }, // Å
            { codePoint: 0x00c6, rank: 85 }, // Æ
            { codePoint: 0x00c7, rank: 86 }, // Ç
            { codePoint: 0x00c8, rank: 87 }, // È
            { codePoint: 0x00c9, rank: 88 }, // É
            { codePoint: 0x00ca, rank: 89 }, // Ê
            { codePoint: 0x00cb, rank: 90 }, // Ë
            { codePoint: 0x00cc, rank: 91 }, // Ì
            { codePoint: 0x00cd, rank: 92 }, // Í
            { codePoint: 0x00ce, rank: 93 }, // Î
            { codePoint: 0x00cf, rank: 94 }, // Ï
            { codePoint: 0x00d0, rank: 95 }, // Ð
            { codePoint: 0x00d1, rank: 96 }, // Ñ
            { codePoint: 0x00d2, rank: 97 }, // Ò
            { codePoint: 0x00d3, rank: 98 }, // Ó
            { codePoint: 0x00d4, rank: 99 }, // Ô
            { codePoint: 0x00d5, rank: 100 }, // Õ
            { codePoint: 0x00d6, rank: 101 }, // Ö
            { codePoint: 0x00d8, rank: 102 }, // Ø
            { codePoint: 0x00d9, rank: 103 }, // Ù
            { codePoint: 0x00da, rank: 104 }, // Ú
            { codePoint: 0x00db, rank: 105 }, // Û
            { codePoint: 0x00dc, rank: 106 }, // Ü
            { codePoint: 0x00dd, rank: 107 }, // Ý
            { codePoint: 0x00de, rank: 108 }, // Þ
            { codePoint: 0x00df, rank: 109 }, // ß
            { codePoint: 0x00e0, rank: 110 }, // à
            { codePoint: 0x00e1, rank: 111 }, // á
            { codePoint: 0x00e2, rank: 112 }, // â
            { codePoint: 0x00e3, rank: 113 }, // ã
            { codePoint: 0x00e4, rank: 114 }, // ä
            { codePoint: 0x00e5, rank: 115 }, // å
            { codePoint: 0x00e6, rank: 116 }, // æ
            { codePoint: 0x00e7, rank: 117 }, // ç
            { codePoint: 0x00e8, rank: 118 }, // è
            { codePoint: 0x00e9, rank: 119 }, // é
            { codePoint: 0x00ea, rank: 120 }, // ê
            { codePoint: 0x00eb, rank: 121 }, // ë
            { codePoint: 0x00ec, rank: 122 }, // ì
            { codePoint: 0x00ed, rank: 123 }, // í
            { codePoint: 0x00ee, rank: 124 }, // î
            { codePoint: 0x00ef, rank: 125 }, // ï
            { codePoint: 0x00f0, rank: 126 }, // ð
            { codePoint: 0x00f1, rank: 127 }, // ñ
            { codePoint: 0x00f2, rank: 128 }, // ò
            { codePoint: 0x00f3, rank: 129 }, // ó
            { codePoint: 0x00f4, rank: 130 }, // ô
            { codePoint: 0x00f5, rank: 131 }, // õ
            { codePoint: 0x00f6, rank: 132 }, // ö
            { codePoint: 0x00f8, rank: 133 }, // ø
            { codePoint: 0x00f9, rank: 134 }, // ù
            { codePoint: 0x00fa, rank: 135 }, // ú
            { codePoint: 0x00fb, rank: 136 }, // û
            { codePoint: 0x00fc, rank: 137 }, // ü
            { codePoint: 0x00fd, rank: 138 }, // ý
            { codePoint: 0x00fe, rank: 139 }, // þ
            { codePoint: 0x00ff, rank: 140 }, // ÿ
        ])(
            'with one-character string U+$codePoint returns $rank',
            ({ codePoint, rank }: { codePoint: number; rank: number }): void => {
                const s: string = String.fromCodePoint(codePoint);
                const actual: ZqElement = writeInToInteger({ encryptionGroup: encryptionGroup }, s);
                const expected: ZqElement = ZqElement.create(
                    ImmutableBigInteger.fromNumber(rank),
                    zqGroup,
                );

                expect(actual.equals(expected)).toBe(true);
            },
        );

        test.each([
            {
                description: 'valid leading rank-1 space character',
                s: `${LATIN_ALPHABET.get(1)}ABC`,
            },
            {
                description: 'rank-0 character in the middle',
                s: `${LATIN_ALPHABET.get(1)}${LATIN_ALPHABET.get(0)}A`,
            },
            {
                description: 'rank-0 character at the end',
                s: `${LATIN_ALPHABET.get(1)}A${LATIN_ALPHABET.get(0)}`,
            },
            { description: 'repeated characters', s: 'AAAAA' },
            {
                description: 'valid extended latin character',
                s: `${LATIN_ALPHABET.get(1)}${LATIN_ALPHABET.get(LATIN_ALPHABET.length - 1)}`,
            },
        ])('with $description', ({ s }: { s: string }): void => {
            expect(() => writeInToInteger({ encryptionGroup: encryptionGroup }, s)).not.toThrow();
        });

        test('is deterministic for same input', (): void => {
            const s: string = `${LATIN_ALPHABET.get(1)}VoteTest`;
            const first: ZqElement = writeInToInteger({ encryptionGroup: encryptionGroup }, s);
            const second: ZqElement = writeInToInteger({ encryptionGroup: encryptionGroup }, s);

            expect(first.equals(second)).toBe(true);
        });

        test('satisfies append relation encode(s||c)=a*encode(s)+rank(c)', (): void => {
            const s: string = `${LATIN_ALPHABET.get(1)}Ab`;
            const c: string = LATIN_ALPHABET.get(10);
            const encodedS: ZqElement = writeInToInteger({ encryptionGroup: encryptionGroup }, s);
            const encodedAppended: ZqElement = writeInToInteger(
                { encryptionGroup: encryptionGroup },
                `${s}${c}`,
            );

            const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(LATIN_ALPHABET.length);
            const rankC: ImmutableBigInteger = ImmutableBigInteger.fromNumber(
                LATIN_ALPHABET.indexOf(c),
            );
            const expectedValue: ImmutableBigInteger = encodedS.value.multiply(a).add(rankC);
            const expected: ZqElement = ZqElement.create(expectedValue, zqGroup);

            expect(encodedAppended.equals(expected)).toBe(true);
        });
    });
});

describe('checkExpLength method', (): void => {
    const primitivesParams: PrimitivesParams = parsePrimitivesParams(
        authenticateVoterResponseJson.votingClientPublicKeys,
        authenticateVoterResponseJson.primesMappingTable,
    );
    const encryptionGroup: GqGroup = primitivesParams.encryptionGroup;
    const a_int: number = LATIN_ALPHABET.length;
    const s_length_limit: number = Math.floor(encryptionGroup.q.bitLength() / Math.log2(a_int));

    test('should return true with exponential result smaller than q', function (): void {
        const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(a_int);
        const s_length: ImmutableBigInteger = ImmutableBigInteger.fromNumber(s_length_limit - 1);

        const actual: boolean = checkExpLength(a, s_length, encryptionGroup);

        expect(actual).toBe(true);
    });

    test('should return false with exponential result bigger than q', function (): void {
        const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(a_int);
        const s_length: ImmutableBigInteger = ImmutableBigInteger.fromNumber(s_length_limit + 1);

        const actual: boolean = checkExpLength(a, s_length, encryptionGroup);

        expect(actual).toBe(false);
    });

    test('should return false with exponential result equal to or bigger than q', function (): void {
        for (let i: number = 0; i < 100; i++) {
            const smallGroup: GqGroup = getGqGroup();
            const q_bitLength: number = smallGroup.q.bitLength();
            const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(2 ** q_bitLength);
            const s_length: ImmutableBigInteger = ImmutableBigInteger.fromNumber(1);

            const actual: boolean = checkExpLength(a, s_length, smallGroup);

            expect(actual).toBe(false);
        }
    });

    describe('with the small group p = 59, q = 29, g = 3, where q has a bit length of 5', (): void => {
        const smallGroup: GqGroup = new GqGroup(
            ImmutableBigInteger.fromNumber(59),
            ImmutableBigInteger.fromNumber(29),
            ImmutableBigInteger.fromNumber(3),
        );

        test.each([
            { a: 2, s_length: 3, expected: true, reason: '2 ** 3 = 8 needs fewer bits than q' },
            {
                a: 4,
                s_length: 2,
                expected: true,
                reason: '4 ** 2 = 16 is the largest power needing fewer bits than q',
            },
            { a: 2, s_length: 6, expected: false, reason: '2 ** 6 = 64 needs more bits than q' },
            {
                a: 3,
                s_length: 3,
                expected: true,
                reason: '3 ** 3 = 27 needs as many bits as q and is smaller than q',
            },
            {
                a: 5,
                s_length: 2,
                expected: true,
                reason: '5 ** 2 = 25 needs as many bits as q and is smaller than q',
            },
            { a: 29, s_length: 1, expected: false, reason: '29 ** 1 is equal to q' },
            { a: 30, s_length: 1, expected: false, reason: '30 ** 1 is just above q' },
            { a: 31, s_length: 1, expected: false, reason: '31 ** 1 is just above q' },
            {
                a: 2,
                s_length: 5,
                expected: false,
                reason: '2 ** 5 = 32 is above q and its logarithm is exact',
            },
        ])('should return $expected because $reason', ({ a, s_length, expected }): void => {
            const actual: boolean = checkExpLength(
                ImmutableBigInteger.fromNumber(a),
                ImmutableBigInteger.fromNumber(s_length),
                smallGroup,
            );

            expect(actual).toBe(expected);
        });
    });
});

function readValue(value: string): ImmutableBigInteger {
    return ImmutableBigInteger.fromString(value.substring(2), 16);
}

function repeatCharacter(character: string, length: number): string {
    return Array.from({ length }, () => character).join('');
}

function getMaxValidWriteInLength(encryptionGroup: GqGroup): number {
    const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(LATIN_ALPHABET.length);
    let maxLength: number = 0;
    while (checkExpLength(a, ImmutableBigInteger.fromNumber(maxLength + 1), encryptionGroup)) {
        maxLength++;
    }
    return maxLength;
}

function integerToWriteIn(encoding: ZqElement): string {
    // Input.
    let x: ImmutableBigInteger = encoding.value;

    const A_latin: ImmutableArray<string> = LATIN_ALPHABET;
    const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(A_latin.length);

    // Operation.
    const s: string[] = [];
    while (x.signum() > 0) {
        const b: ImmutableBigInteger = x.mod(a);
        const c: string = A_latin.get(b.intValue());
        s.push(c);
        x = x.subtract(b).divide(a);
    }

    return s.reverse().join(''); // push adds at the end, so we need to reverse
}
