/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Candidate, ElectionInformation, TranslatableText } from 'e-voting-libraries-ui-kit';

/**
 * Returns the name to display for a candidate.
 *
 * When the election has exactly one implicit write-in candidate named
 * `DYNAMIC-CANDIDATE-REFERENCE-TRUE` (used as a temporary flag)
 * the name is built as `<candidateReferenceOnPosition> <familyName> <callName>`.
 *
 * Otherwise the translated `displayCandidateLine1` of the candidate is returned.
 */
export function getCandidateDisplayName(
    electionInformation: ElectionInformation,
    candidate: Candidate,
    candidateListIdentification?: string | null,
): TranslatableText {
    const implicitWriteInCandidates = electionInformation.implicitWriteInCandidates ?? [];
    const hasDynamicCandidateReference =
        implicitWriteInCandidates.length === 1 &&
        implicitWriteInCandidates[0] === 'DYNAMIC-CANDIDATE-REFERENCE-TRUE';

    if (!hasDynamicCandidateReference || !candidateListIdentification) {
        return candidate.displayCandidateLine1;
    }

    const candidateReferenceOnPosition = electionInformation.lists
        .flatMap(list => list.candidatePositions)
        .find(
            position => position.candidateListIdentification === candidateListIdentification,
        )?.candidateReferenceOnPosition;

    if (!candidateReferenceOnPosition) {
        return candidate.displayCandidateLine1;
    }

    const name = `${candidateReferenceOnPosition} ${candidate.familyName} ${candidate.callName}`;
    return { DE: name, FR: name, IT: name, RM: name, EN: name };
}
