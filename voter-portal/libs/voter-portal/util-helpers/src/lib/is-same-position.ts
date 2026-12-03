/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { FilledPosition } from '@vp/voter-portal-util-types';
import { ChosenCandidate } from 'e-voting-libraries-ui-kit';
import { isChosenCandidate, isChosenWriteIn } from './position-type-checkers';

export function isSameCandidate(candidateA: ChosenCandidate, candidateB: ChosenCandidate): boolean {
    return (
        !!candidateA.candidateIdentification &&
        candidateA.candidateIdentification === candidateB.candidateIdentification &&
        candidateA.candidateListIdentification === candidateB.candidateListIdentification
    );
}

export function isSamePosition(positionA: FilledPosition, positionB: FilledPosition): boolean {
    if (isChosenCandidate(positionA) && isChosenCandidate(positionB)) {
        return isSameCandidate(positionA, positionB);
    }
    if (isChosenWriteIn(positionA) && isChosenWriteIn(positionB)) {
        return !!positionA.writeIn && positionA.writeIn === positionB.writeIn;
    }

    return false;
}
