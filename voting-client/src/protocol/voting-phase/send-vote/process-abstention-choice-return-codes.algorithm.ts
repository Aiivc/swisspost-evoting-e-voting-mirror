/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {getMergedString} from "crypto-primitives-ts/lib/esm/strings";
import {BASE10_ALPHABET} from "crypto-primitives-ts/lib/esm/math/base10-alphabet";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {SHORT_CHOICE_RETURN_CODE_LENGTH} from "../../../domain/constants";
import {ProcessAbstentionChoiceReturnCodesContext, ProcessAbstentionChoiceReturnCodesInput} from "./process-abstention-choice-return-codes.types";

/**
 * Implements the ProcessAbstentionChoiceReturnCodes algorithm.
 *
 * <p>
 * For each presentation group where the voter chose to abstain (i.e. {@code abstentionVector[i]} has value 1 in Z_2),
 * the algorithm collects the short Choice Return Codes at the group's indices, merges them using
 * {@link getMergedString}, and appends the group's suffix to produce a single Abstention Choice Return Code.
 * </p>
 *
 * @param context - (pg, ag, &Psi;).
 * @param input   - (CC, a, s).
 *
 * @returns {string[]} the Abstention Choice Return Codes (ACC_i) for each abstaining presentation group.
 */
export function processAbstentionChoiceReturnCodes(
	context: ProcessAbstentionChoiceReturnCodesContext,
	input: ProcessAbstentionChoiceReturnCodesInput
): ImmutableArray<string> {
	checkNotNull(context, "context must not be null.");
	checkNotNull(input, "input must not be null.");

	// Context.
	const pg = checkNotNull(context.presentationGroups, "presentationGroups must not be null.");
	const ag = checkNotNull(context.abstentionGroups, "abstentionGroups must not be null.");
	const psi = checkNotNull(context.selectableVotingOptions, "selectableVotingOptions must not be null.");

	// Input.
	const CC = checkNotNull(input.shortChoiceReturnCodes, "shortChoiceReturnCodes must not be null.");
	const a = checkNotNull(input.abstentionVector, "abstentionVector must not be null.");
	const xi = checkNotNull(input.suffixes, "suffixes must not be null.");

	checkArgument(pg.length > 0, "presentationGroups must not be empty.");
	checkArgument(ag.length > 0, "abstentionGroups must not be empty.");
	checkArgument(psi.length > 0, "selectableVotingOptions must not be empty.");
	checkArgument(a.length > 0, "abstentionVector must not be empty.");
	checkArgument(xi.length > 0, "suffixes must not be empty.");

	const shortChoiceReturnCodePattern = new RegExp(`^\\d{${SHORT_CHOICE_RETURN_CODE_LENGTH}}$`);
	checkArgument(CC.every(cc_i => shortChoiceReturnCodePattern.test(cc_i)),
		`The shortChoiceReturnCodes must be base10 strings of length ${SHORT_CHOICE_RETURN_CODE_LENGTH}.`);
	checkArgument(xi.every(xi_i => /^\d{2}$/.test(xi_i)), "The suffixes must be base10 strings of length 2.");

	const eta: number = ag.length;

	// Precondition: presentationGroups must be non-decreasing with increments of at most 1.
	checkArgument(
		pg.every((pg_i, i) =>
			i === pg.length - 1 ||
			pg_i === pg.get(i + 1) ||
			pg_i + 1 === pg.get(i + 1)),
		"presentationGroups must be non-decreasing with increments of at most 1.");
	checkArgument(pg.get(0) === 0, `The first presentation group must be 0. [first presentation group: ${pg.get(0)}]`);
	checkArgument(pg.get(pg.length - 1) + 1 === ag.length, `The length of the abstentionGroup vector must correspond to the last presentation group [last presentation group: ${pg.get(pg.length - 1)}, abstentionGroups.length: ${ag.length}].`);

	// Precondition: all abstention groups elements and all abstention vector elements must belong to Z_2 (q=2).
	checkArgument(
		ag.every(ag_i => checkNotNull(ag_i, "abstentionGroups must not contain null elements.") && ag_i.group.q.equals(ImmutableBigInteger.TWO)),
		"All elements of abstentionGroups must belong to Z_2 (q=2).");
	checkArgument(
		a.every(a_i => checkNotNull(a_i, "abstentionVector must not contain null elements.") && a_i.group.q.equals(ImmutableBigInteger.TWO)),
		"All elements of abstentionVector must belong to Z_2 (q=2).");
	checkArgument(pg.length === psi.length,
		`There must be as many selectableVotingOptions as there are presentationGroups. [presentationGroups: ${pg.length}, selectableVotingOptions: ${psi.length}]`);
	checkArgument(psi.every(psi_i => psi_i > 0), "The number of selectableVotingOptions must be strictly positive for each election.");

	checkArgument(a.length === eta, `The abstentionVector length must equal the number of abstention groups. [abstentionVector.length: ${a.length}, abstentionGroups.length: ${eta}]`);
	checkArgument(xi.length === eta, `suffixes length must equal the number of abstention groups. [suffixes.length: ${xi.length}, abstentionGroups.length: ${eta}]`);

	// Require.
	checkArgument(CC.length === psi.elements().reduce((sum, psi_i) => sum + psi_i, 0), "The number of short Choice Return Codes must be equal to the sum of the selectable voting options.");
	checkArgument(a.every((a_i, i) => a_i.value.compareTo(ag.get(i).value) <= 0), "For all i in [0, eta), a_i must be smaller than or equal to ag_i.");

	const uniqueSuffixes: Set<string> = new Set(xi);
	checkArgument(uniqueSuffixes.size === eta, "Suffixes must be pairwise distinct.");

	// Operation.
	return ImmutableArray.from(Array.from({length: eta}, (_, i) => i)
		.filter(i => a.get(i).value.equals(ImmutableBigInteger.ONE))
		.map(i => {
			const pg_idx: ImmutableArray<number> = indices(i, pg, psi);
			const pg_CC: string[] = CC.elements().slice(pg_idx.get(0), pg_idx.get(1));
			const mACC: string = getMergedString(pg_CC, BASE10_ALPHABET);
			return mACC + xi.get(i);
		}));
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
export function indices(groupIndex: number, presentationGroups: ImmutableArray<number>, psi: ImmutableArray<number>): ImmutableArray<number> {
	const startIndex = presentationGroups.elements().reduce((sum, pg_j, j) => sum + (pg_j < groupIndex ? psi.get(j) : 0), 0);
	const endIndex = presentationGroups.elements().reduce((sum, pg_j, j) => sum + (pg_j <= groupIndex ? psi.get(j) : 0), 0);
	return ImmutableArray.of(startIndex, endIndex);
}

