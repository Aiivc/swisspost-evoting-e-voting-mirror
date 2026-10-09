/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { getMergedString } from 'crypto-primitives-ts/lib/esm/strings';
import { integerToString } from 'crypto-primitives-ts/lib/esm/conversions';
import { BASE10_ALPHABET } from 'crypto-primitives-ts/lib/esm/math/base10-alphabet';
import { checkArgument, checkNotNull } from 'crypto-primitives-ts/lib/esm/validation/preconditions';
import { ImmutableBigInteger } from 'crypto-primitives-ts/lib/esm/immutable_big_integer';
import { ImmutableArray } from 'crypto-primitives-ts/lib/esm/immutable_array';
import { SHORT_CHOICE_RETURN_CODE_LENGTH } from '../../../domain/constants';
import {
    ProcessAbstentionChoiceReturnCodesContext,
    ProcessAbstentionChoiceReturnCodesInput,
} from './process-abstention-choice-return-codes.types';
import { PresentationGroupsVector } from '../../../domain/election/presentation-groups-vector';
import { NumberOfSelectionsVector } from '../../../domain/election/number-of-selections-vector';

/**
 * Implements the ProcessAbstentionChoiceReturnCodes algorithm.
 *
 * <p>
 * For each presentation group where the voter chose to abstain (i.e. {@code selectedAbstentions[i]} has value 1 in Z_2),
 * the algorithm collects the short Choice Return Codes at the group's indices, merges them using
 * {@link getMergedString}, and appends the group's suffix to produce a single Abstention Choice Return Code.
 * </p>
 *
 * @param context - (&psi;, pg, ag).
 * @param input   - (CC, a&#770;_id).
 *
 * @returns {string[]} the Abstention Choice Return Codes (ACC_i) for each abstaining presentation group.
 */
export function processAbstentionChoiceReturnCodes(
    context: ProcessAbstentionChoiceReturnCodesContext,
    input: ProcessAbstentionChoiceReturnCodesInput,
): ImmutableArray<string> {
    checkNotNull(context);
    checkNotNull(input);

    // Context.
    const pg = checkNotNull(context.presentationGroupsVector);
    const ag = checkNotNull(context.abstentionGroupsVector);
    const psi = checkNotNull(context.numberOfSelectionsVector);

    // Input.
    const CC = checkNotNull(input.shortChoiceReturnCodes);
    const a_id_hat = checkNotNull(input.selectedAbstentions);

    checkArgument(pg.size > 0, 'presentationGroups must not be empty.');
    checkArgument(ag.size > 0, 'abstentionGroups must not be empty.');
    checkArgument(psi.size > 0, 'numberOfSelectionsVector must not be empty.');
    checkArgument(a_id_hat.size > 0, 'selectedAbstentions must not be empty.');

    const shortChoiceReturnCodePattern = new RegExp(
        String.raw`^\d{${SHORT_CHOICE_RETURN_CODE_LENGTH}}$`,
    );
    checkArgument(
        CC.every(cc_i => shortChoiceReturnCodePattern.test(cc_i)),
        `The shortChoiceReturnCodes must be base10 strings of length ${SHORT_CHOICE_RETURN_CODE_LENGTH}.`,
    );

    const eta: number = ag.size;

    // Precondition: presentationGroups must be non-decreasing.
    checkArgument(
        pg.values
            .elements()
            .every(
                (pg_i, i) =>
                    i === pg.size - 1 ||
                    pg_i === pg.values.get(i + 1) ||
                    pg_i + 1 === pg.values.get(i + 1),
            ),
        'presentationGroups must be non-decreasing with increments of at most 1.',
    );
    checkArgument(
        pg.values.get(0) === 0,
        `The first presentation group must be 0. [first presentation group: ${pg.values.get(0)}]`,
    );
    checkArgument(
        pg.values.get(pg.size - 1) + 1 === ag.size,
        `The size of the abstentionGroup vector must correspond to the last presentation group [last presentation group: ${pg.values.get(pg.size - 1)}, abstentionGroups.size: ${ag.size}].`,
    );

    // Precondition: all abstention groups elements and all abstention vector elements must belong to Z_2 (q=2).
    checkArgument(
        ag.values.group.q.equals(ImmutableBigInteger.TWO),
        'The abstentionGroups group must be Z_2 (q=2).',
    );
    checkArgument(
        a_id_hat.group.q.equals(ImmutableBigInteger.TWO),
        'The selectedAbstentions group must be Z_2 (q=2).',
    );
    checkArgument(
        pg.values.length === psi.values.length,
        `The numberOfSelectionVector must have the same size as the presentationGroups. [presentationGroups: ${pg.values.length}, numberOfSelectionsVector: ${psi.values.length}]`,
    );
    checkArgument(
        psi.values.every(psi_i => psi_i > 0),
        'The number of numberOfSelectionVector must be strictly positive for each election.',
    );

    checkArgument(
        a_id_hat.size === eta,
        `The selectedAbstentions length must equal the number of abstention groups. [selectedAbstentions.size: ${a_id_hat.size}, abstentionGroups.size: ${eta}]`,
    );

    // Require.
    checkArgument(
        CC.length === psi.values.elements().reduce((sum, psi_i) => sum + psi_i, 0),
        'The number of short Choice Return Codes must be equal to the sum of the selectable voting options.',
    );
    checkArgument(
        a_id_hat.elements.every(
            (a_id_i_hat, i) => a_id_i_hat.value.compareTo(ag.values.get(i).value) <= 0,
        ),
        'For all i in [0, eta), a_i must be smaller than or equal to ag_i.',
    );

    // Operation.
    return ImmutableArray.from(
        Array.from({ length: eta }, (_, i) => i)
            .filter(i => a_id_hat.get(i).value.equals(ImmutableBigInteger.ONE))
            .map(i => {
                const pg_idx: ImmutableArray<number> = indices(i, pg, psi);
                const pg_CC: string[] = CC.elements().slice(pg_idx.get(0), pg_idx.get(1));
                const mACC: string = getMergedString(pg_CC, BASE10_ALPHABET);
                const xi_i: string = integerToString(ImmutableBigInteger.fromNumber(i + 10));
                return mACC + xi_i;
            }),
    );
}

/**
 * Returns the start index (inclusive) and end index (exclusive) of presentation group {@code groupIndex}
 * within the flat short Choice Return Codes array &Psi;.
 *
 * <ul>
 *   <li>startIndex = &sum;_{j : pg[j] &lt; groupIndex} psi[j]</li>
 *   <li>endIndex   = &sum;_{j : pg[j] &le; groupIndex} psi[j]</li>
 * </ul>
 *
 * @param groupIndex - i, the presentation group index.
 * @param presentationGroups - pg, vector of length t (number of elections); pg[j] is the presentation group of election j.
 * @param psi - vector of selectable voting options per election j.
 */
export function indices(
    groupIndex: number,
    presentationGroups: PresentationGroupsVector,
    psi: NumberOfSelectionsVector,
): ImmutableArray<number> {
    const startIndex = presentationGroups.values
        .elements()
        .reduce((sum, pg_j, j) => sum + (pg_j < groupIndex ? psi.values.get(j) : 0), 0);
    const endIndex = presentationGroups.values
        .elements()
        .reduce((sum, pg_j, j) => sum + (pg_j <= groupIndex ? psi.values.get(j) : 0), 0);
    return ImmutableArray.of(startIndex, endIndex);
}
