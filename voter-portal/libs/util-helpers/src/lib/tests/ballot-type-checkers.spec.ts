/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {isStandardBallot, isVariantBallot} from '../ballot-type-checkers';
import {StandardBallot, VariantBallot} from "@vp/util-types";

const standardBallot = {
	ballotIdentification: 'test-standard-ballot-id',
	ballotQuestion: []
} as unknown as StandardBallot;

const variantBallot = {
	ballotIdentification: 'test-variant-ballot-id',
	standardQuestions: []
} as unknown as VariantBallot;

describe('isStandardBallot', () => {
	it('should identify standard ballots correctly', () => {
		expect(isStandardBallot(standardBallot)).toBe(true);
		expect(isStandardBallot(variantBallot)).toBe(false);
	});
});

describe('isVariantBallot', () => {
	it('should identify variant ballots correctly', () => {
		expect(isVariantBallot(standardBallot)).toBe(false);
		expect(isVariantBallot(variantBallot)).toBe(true);
	});
});
