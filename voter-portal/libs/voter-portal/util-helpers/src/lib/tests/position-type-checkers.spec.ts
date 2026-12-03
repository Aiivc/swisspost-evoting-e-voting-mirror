/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { isChosenCandidate, isChosenWriteIn } from '../position-type-checkers';

const candidate = { candidateIdentification: 'candidate-1', candidateListIdentification: 'list-1' };
const writeIn = { writeInPositionIdentification: 'write-in-position-1', writeIn: 'Jane Doe' };

describe('isChosenCandidate', () => {
    it('should return true for a candidate', () => {
        expect(isChosenCandidate(candidate)).toBe(true);
    });

    it('should return true for a candidate without an identification', () => {
        expect(isChosenCandidate({ candidateIdentification: null })).toBe(true);
    });

    it('should return false for a write-in', () => {
        expect(isChosenCandidate(writeIn)).toBe(false);
    });
});

describe('isChosenWriteIn', () => {
    it('should return true for a write-in', () => {
        expect(isChosenWriteIn(writeIn)).toBe(true);
    });

    it('should return true for a write-in without a value', () => {
        expect(isChosenWriteIn({ ...writeIn, writeIn: null })).toBe(true);
    });

    it('should return false for a candidate', () => {
        expect(isChosenWriteIn(candidate)).toBe(false);
    });
});
