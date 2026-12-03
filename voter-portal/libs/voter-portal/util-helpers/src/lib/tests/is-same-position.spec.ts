/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { FilledCandidate, FilledWriteIn } from '@vp/voter-portal-util-types';
import { isSameCandidate, isSamePosition } from '../is-same-position';

function candidate(candidateIdentification: string, candidateListIdentification?: string) {
    return { candidateIdentification, candidateListIdentification } as FilledCandidate;
}

function writeIn(value: string, writeInPositionIdentification = 'write-in-position-1') {
    return { writeInPositionIdentification, writeIn: value } as FilledWriteIn;
}

describe('isSameCandidate', () => {
    it('should return true for the same candidate on the same list', () => {
        expect(
            isSameCandidate(candidate('candidate-1', 'list-1'), candidate('candidate-1', 'list-1')),
        ).toBe(true);
    });

    it('should return true for the same candidate when neither has a list', () => {
        expect(isSameCandidate(candidate('candidate-1'), candidate('candidate-1'))).toBe(true);
    });

    it('should return false for different candidates on the same list', () => {
        expect(
            isSameCandidate(candidate('candidate-1', 'list-1'), candidate('candidate-2', 'list-1')),
        ).toBe(false);
    });

    it('should return false for the same candidate on different lists', () => {
        expect(
            isSameCandidate(candidate('candidate-1', 'list-1'), candidate('candidate-1', 'list-2')),
        ).toBe(false);
    });

    it('should return false when neither has a candidate identification', () => {
        expect(
            isSameCandidate({ candidateIdentification: null }, { candidateIdentification: null }),
        ).toBe(false);
    });
});

describe('isSamePosition', () => {
    it('should compare candidates by candidate and list identification', () => {
        expect(
            isSamePosition(candidate('candidate-1', 'list-1'), candidate('candidate-1', 'list-1')),
        ).toBe(true);
        expect(
            isSamePosition(candidate('candidate-1', 'list-1'), candidate('candidate-1', 'list-2')),
        ).toBe(false);
    });

    it('should return true for write-ins with the same value', () => {
        expect(
            isSamePosition(writeIn('Jane Doe'), writeIn('Jane Doe', 'write-in-position-2')),
        ).toBe(true);
    });

    it('should return false for write-ins with different values', () => {
        expect(isSamePosition(writeIn('Jane Doe'), writeIn('John Doe'))).toBe(false);
    });

    it('should return false for empty write-ins', () => {
        expect(isSamePosition(writeIn(''), writeIn(''))).toBe(false);
    });

    it('should return false for a candidate and a write-in', () => {
        expect(isSamePosition(candidate('candidate-1'), writeIn('candidate-1'))).toBe(false);
        expect(isSamePosition(writeIn('candidate-1'), candidate('candidate-1'))).toBe(false);
    });
});
