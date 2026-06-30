/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";

/**
 * Context for the ProcessAbstentionChoiceReturnCodes algorithm.
 * @property {ImmutableArray<number>} presentationGroups - pg, ordered vector of elections; pg[j].value is the presentation group index of election j.
 * @property {ImmutableArray<ZqElement>} abstentionGroups - ag &isin; Z_2^&eta;, for each group, 1 if abstention is allowed, 0 if not.
 * @property {ImmutableArray<number>} selectableVotingOptions - &Psi; = (&Psi;_0, ..., &Psi;_{t-1}), selectable voting options per election.
 */
export interface ProcessAbstentionChoiceReturnCodesContext {
	readonly presentationGroups: ImmutableArray<number>;
	readonly abstentionGroups: ImmutableArray<ZqElement>;
	readonly selectableVotingOptions: ImmutableArray<number>;
}

/**
 * Input for the ProcessAbstentionChoiceReturnCodes algorithm.
 * @property {ImmutableArray<string>} shortChoiceReturnCodes - CC, vector of short Choice Return Codes.
 * @property {ImmutableArray<ZqElement>} abstentionVector - a &isin; Z_2^&eta;, abstention vector; 1 if the voter abstains from that group, 0 otherwise.
 * @property {ImmutableArray<string>} suffixes - &xi; = (&xi;_0, ..., &xi;_{&eta;-1}), two-digit decimal suffix per presentation group.
 */
export interface ProcessAbstentionChoiceReturnCodesInput {
	readonly shortChoiceReturnCodes: ImmutableArray<string>;
	readonly abstentionVector: ImmutableArray<ZqElement>;
	readonly suffixes: ImmutableArray<string>;
}
