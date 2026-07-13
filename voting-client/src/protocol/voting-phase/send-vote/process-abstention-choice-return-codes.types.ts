/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {AbstentionGroupsVector} from "../../../domain/election/abstention-groups-vector";
import {PresentationGroupsVector} from "../../../domain/election/presentation-groups-vector";
import {NumberOfSelectionsVector} from "../../../domain/election/number-of-selections-vector";

/**
 * Context for the ProcessAbstentionChoiceReturnCodes algorithm.
 * @property {NumberOfSelectionsVector} numberOfSelectionsVector - &psi; = (&psi;_0, ..., &psi;_{t-1}), number of selections vector.
 * @property {PresentationGroupsVector} presentationGroupsVector - pg = (pg_0, ..., pg_{t-1}) &in; [0, &eta;)^t, presentation groups vector.
 * @property {AbstentionGroupsVector} abstentionGroupsVector - ag &isin; &Zopf;_2^&eta;, for each group, 1 if abstention is allowed, 0 if not.
 *
 */
export interface ProcessAbstentionChoiceReturnCodesContext {
	readonly numberOfSelectionsVector: NumberOfSelectionsVector;
	readonly presentationGroupsVector: PresentationGroupsVector;
	readonly abstentionGroupsVector: AbstentionGroupsVector;
}

/**
 * Input for the ProcessAbstentionChoiceReturnCodes algorithm.
 * @property {ImmutableArray<string>} shortChoiceReturnCodes - CC, vector of short Choice Return Codes.
 * @property {GroupVector<ZqElement, ZqGroup>} selectedAbstentions - a&#770;_id &isin; Z_2^&eta;, abstention vector; 1 if the voter abstains from that group, 0 otherwise.
 */
export interface ProcessAbstentionChoiceReturnCodesInput {
	readonly shortChoiceReturnCodes: ImmutableArray<string>;
	readonly selectedAbstentions: GroupVector<ZqElement, ZqGroup>;
}
