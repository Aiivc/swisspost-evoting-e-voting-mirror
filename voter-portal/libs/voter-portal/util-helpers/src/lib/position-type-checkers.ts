/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChosenCandidate, ChosenWriteIn } from 'e-voting-libraries-ui-kit';

type ChosenPosition = ChosenCandidate | ChosenWriteIn;

export function isChosenCandidate<T extends ChosenPosition>(
    item: T,
): item is Extract<T, ChosenCandidate> {
    return 'candidateIdentification' in item;
}

export function isChosenWriteIn<T extends ChosenPosition>(
    item: T,
): item is Extract<T, ChosenWriteIn> {
    return 'writeIn' in item;
}
