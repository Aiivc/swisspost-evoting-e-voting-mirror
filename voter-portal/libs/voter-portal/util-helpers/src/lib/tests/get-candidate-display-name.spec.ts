/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Candidate, ElectionInformation } from 'e-voting-libraries-ui-kit';
import { getCandidateDisplayName } from '../get-candidate-display-name';

const LIST_ID = 'test-list-candidate-identification';
const DEFAULT_LINE_1 = { DE: 'default DE', FR: 'default FR', IT: 'default IT', RM: 'default RM' };

const candidate = {
    candidateIdentification: 'test-candidate-identification',
    callName: 'Alice',
    familyName: 'Muster',
    displayCandidateLine1: DEFAULT_LINE_1,
} as unknown as Candidate;

function electionInformation(
    overrides: Partial<Record<string, unknown>> = {},
): ElectionInformation {
    return {
        lists: [
            {
                candidatePositions: [
                    { candidateListIdentification: LIST_ID, candidateReferenceOnPosition: 'ref-1' },
                ],
            },
        ],
        implicitWriteInCandidates: ['DYNAMIC-CANDIDATE-REFERENCE-TRUE'],
        ...overrides,
    } as unknown as ElectionInformation;
}

describe('getCandidateDisplayName', () => {
    it('should return displayCandidateLine1 when the election has no lists', () => {
        const result = getCandidateDisplayName(
            electionInformation({ lists: [] }),
            candidate,
            LIST_ID,
        );

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return displayCandidateLine1 when there are no implicit write-in candidates', () => {
        const result = getCandidateDisplayName(
            electionInformation({ implicitWriteInCandidates: [] }),
            candidate,
            LIST_ID,
        );

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return displayCandidateLine1 when the implicit write-in candidate is not the dynamic reference flag', () => {
        const result = getCandidateDisplayName(
            electionInformation({ implicitWriteInCandidates: ['Write In'] }),
            candidate,
            LIST_ID,
        );

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return displayCandidateLine1 when the dynamic reference flag is not the only implicit write-in candidate', () => {
        const result = getCandidateDisplayName(
            electionInformation({
                implicitWriteInCandidates: ['DYNAMIC-CANDIDATE-REFERENCE-TRUE', 'Write In'],
            }),
            candidate,
            LIST_ID,
        );

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return displayCandidateLine1 when implicitWriteInCandidates is null', () => {
        const result = getCandidateDisplayName(
            electionInformation({ implicitWriteInCandidates: null }),
            candidate,
            LIST_ID,
        );

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return displayCandidateLine1 when the candidate list identification is missing', () => {
        expect(getCandidateDisplayName(electionInformation(), candidate)).toBe(DEFAULT_LINE_1);
        expect(getCandidateDisplayName(electionInformation(), candidate, null)).toBe(
            DEFAULT_LINE_1,
        );
    });

    it('should return displayCandidateLine1 when no candidate position matches', () => {
        const result = getCandidateDisplayName(electionInformation(), candidate, 'unknown-id');

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return displayCandidateLine1 when the matching position has no candidateReferenceOnPosition', () => {
        const result = getCandidateDisplayName(
            electionInformation({
                lists: [{ candidatePositions: [{ candidateListIdentification: LIST_ID }] }],
            }),
            candidate,
            LIST_ID,
        );

        expect(result).toBe(DEFAULT_LINE_1);
    });

    it('should return the custom name in all languages when all conditions are met', () => {
        const result = getCandidateDisplayName(electionInformation(), candidate, LIST_ID);

        expect(result).toEqual({
            DE: 'ref-1 Muster Alice',
            FR: 'ref-1 Muster Alice',
            IT: 'ref-1 Muster Alice',
            RM: 'ref-1 Muster Alice',
            EN: 'ref-1 Muster Alice',
        });
    });
});
