/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { GqGroup } from 'crypto-primitives-ts/lib/esm/math/gq_group';
import { ZqGroup } from 'crypto-primitives-ts/lib/esm/math/zq_group';
import { LATIN_ALPHABET } from '../../../../../src/domain/latin-alphabet';
import { GqElement } from 'crypto-primitives-ts/lib/esm/math/gq_element';
import { ZqElement } from 'crypto-primitives-ts/lib/esm/math/zq_element';
import { ImmutableArray } from 'crypto-primitives-ts/lib/esm/immutable_array';
import { PrimitivesParams } from '../../../../../src/domain/primitives-params.types';
import { parsePrimitivesParams } from '../../../../../src/domain/primitives-params-parser';
import { ImmutableBigInteger } from 'crypto-primitives-ts/lib/esm/immutable_big_integer';
import { IllegalArgumentError } from 'crypto-primitives-ts/lib/esm/error/illegal_argument_error';
import { NullPointerError } from 'crypto-primitives-ts/lib/esm/error/null_pointer_error';
import { writeInToQuadraticResidue } from '../../../../../src/protocol/preliminaries/write-ins/encoding-write-ins/write-in-to-quadratic-residue.algorithm';
import {
    checkExpLength,
    writeInToInteger,
} from '../../../../../src/protocol/preliminaries/write-ins/encoding-write-ins/write-in-to-integer.algorithm';

import realValuesJson from '../../../../../target/test-classes/write-in-to-quadratic-residue.json';
import authenticateVoterResponseJson from '../../../../tools/data/authenticate-voter-response.json';

describe('WriteIn to quadratic residue algorithm', (): void => {
    interface JsonFileArgument {
        encryptionGroup: GqGroup;
        s: string;
        output: GqElement;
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

            // Parse input parameter.
            const s: string = testParameters.input.s;

            // Parse output parameters.
            let output: GqElement, error: string;
            if (testParameters.output.output) {
                output = GqElement.fromValue(readValue(testParameters.output.output), gqGroup);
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
        '$description',
        ({ encryptionGroup, s, output, error }) => {
            if (output) {
                const actual: GqElement = writeInToQuadraticResidue(
                    { encryptionGroup: encryptionGroup },
                    s,
                );
                expect(output.equals(actual)).toBe(true);
            } else {
                expect(() =>
                    writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, s),
                ).toThrow(new IllegalArgumentError(error));
            }
        },
    );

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
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, null),
            ).toThrow(new NullPointerError());
        });

        test('with empty characterString', (): void => {
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, ''),
            ).toThrow(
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
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, s),
            ).toThrow(
                new IllegalArgumentError(
                    `The character string must not start with rank 0 character. [rank 0 character: ${rank0}]`,
                ),
            );
        });

        test.each([
            { description: 'characterString containing one character outside alphabet', s: '<' },
            { description: 'invalid character after a valid prefix', s: `${rank1}<` },
        ])('with $description', ({ s }: { s: string }): void => {
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, s),
            ).toThrow(
                new IllegalArgumentError('All characters in write-in must be in A_latin alphabet.'),
            );
        });

        test('with max valid writ-in length characters accepts as valid primitive input', (): void => {
            const writeInOfMaxLength: string = repeatCharacter(rank1, maxValidLength);
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, writeInOfMaxLength),
            ).not.toThrow();
        });

        test('with max valid writ-in length + 1 characters is not rejected by primitive business limit', (): void => {
            const tooLongWriteIn: string = repeatCharacter(rank1, maxValidLength + 1);
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, tooLongWriteIn),
            ).toThrow();
        });

        test('then quadratic residue to WriteIn algorithm', (): void => {
            const original = 'We want to get this one back.';
            const transformed: GqElement = writeInToQuadraticResidue(
                { encryptionGroup: encryptionGroup },
                original,
            );
            expect(quadraticResidueToWriteIn(transformed) === original).toBe(true);
        });
    });

    describe('valid boundaries and invariants', (): void => {
        const primitivesParams: PrimitivesParams = parsePrimitivesParams(
            authenticateVoterResponseJson.votingClientPublicKeys,
            authenticateVoterResponseJson.primesMappingTable,
        );
        const encryptionGroup: GqGroup = primitivesParams.encryptionGroup;

        test.each([
            { description: 'one-character string at rank 1', s: LATIN_ALPHABET.get(1) },
            {
                description: 'one-character string at rank a-1',
                s: LATIN_ALPHABET.get(LATIN_ALPHABET.length - 1),
            },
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
            expect(() =>
                writeInToQuadraticResidue({ encryptionGroup: encryptionGroup }, s),
            ).not.toThrow();
        });

        test('is deterministic for same input', (): void => {
            const s: string = `${LATIN_ALPHABET.get(1)}VoteTest`;
            const first: GqElement = writeInToQuadraticResidue(
                { encryptionGroup: encryptionGroup },
                s,
            );
            const second: GqElement = writeInToQuadraticResidue(
                { encryptionGroup: encryptionGroup },
                s,
            );

            expect(first.equals(second)).toBe(true);
        });

        test('is equivalent to fromSquareRoot(writeInToInteger(s))', (): void => {
            const s: string = `${LATIN_ALPHABET.get(1)}Ab`;
            const encoded: ZqElement = writeInToInteger({ encryptionGroup: encryptionGroup }, s);
            const expected: GqElement = GqElement.fromSquareRoot(encoded.value, encryptionGroup);
            const actual: GqElement = writeInToQuadraticResidue(
                { encryptionGroup: encryptionGroup },
                s,
            );

            expect(actual.equals(expected)).toBe(true);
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

function quadraticResidueToWriteIn(quadraticResidue: GqElement): string {
    const gqGroup: GqGroup = quadraticResidue.group;
    const zqGroup = ZqGroup.sameOrderAs(gqGroup);
    const p: ImmutableBigInteger = gqGroup.p;
    const q: ImmutableBigInteger = gqGroup.q;

    // Input.
    const y: ImmutableBigInteger = quadraticResidue.value;

    // Operation.
    let x: ImmutableBigInteger = y.modPow(
        p.add(ImmutableBigInteger.ONE).divide(ImmutableBigInteger.fromNumber(4)),
        p,
    );
    if (x.compareTo(q) > 0) {
        x = p.subtract(x);
    }

    return integerToWriteIn(ZqElement.create(x, zqGroup));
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
