/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {checkArgument} from "crypto-primitives-ts/lib/esm/validation/preconditions";

/**
 * Computes the deterministic suffixes for the ProcessAbstentionChoiceReturnCodes algorithm.
 *
 * <p>Each suffix is computed as {@code String(10 + i)} where {@code i} is the presentation group index (0-based).</p>
 *
 * @param eta - the number of presentation groups (abstention groups).
 * @returns the suffixes vector (&xi;_0, ..., &xi;_{&eta;-1}).
 */
export function computeSuffixes(eta: number): ImmutableArray<string> {
	checkArgument(eta > 0, "eta must be strictly positive.");

	return ImmutableArray.from(Array.from({length: eta}, (_, i) => String(10 + i)));
}
