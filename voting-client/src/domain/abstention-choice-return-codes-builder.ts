/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {PresentationGroup, PresentationGroupAnswers} from "e-voting-libraries-ui-kit";
import {
	ProcessAbstentionChoiceReturnCodesContext,
	ProcessAbstentionChoiceReturnCodesInput
} from "../protocol/voting-phase/send-vote/process-abstention-choice-return-codes.types";
import {
	processAbstentionChoiceReturnCodes
} from "../protocol/voting-phase/send-vote/process-abstention-choice-return-codes.algorithm";
import {AbstentionChoiceReturnCode} from "./abstention-choice-return-codes.types";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ElectoralModelContext} from "./election/electoral-model-context";

/**
 * Gets the abstention choice return codes mapped to the corresponding presentation group identifications.
 *
 * @param {PresentationGroup[]} presentationGroups - the presentation groups sorted by position.
 * @param {ElectoralModelContext} electoralModelContext - the electoral model context providing the vectors for the ProcessAbstentionChoiceReturnCodes algorithm.
 * @param {ImmutableArray<string>} shortChoiceReturnCodes - CC, vector of short Choice Return Codes.
 * @param {GroupVector<ZqElement, ZqGroup>} selectedAbstentions - a&#770;_id &isin; Z_2^&eta;, abstention vector; 1 if the voter abstains from that group, 0 otherwise.
 *
 * @returns {AbstentionChoiceReturnCode[]} - the list of abstention choice return codes.
 */
export function getAbstentionChoiceReturnCodes(
	presentationGroups: PresentationGroup[] | PresentationGroupAnswers[],
	electoralModelContext: ElectoralModelContext,
	shortChoiceReturnCodes: ImmutableArray<string>,
	selectedAbstentions: GroupVector<ZqElement, ZqGroup>
): AbstentionChoiceReturnCode[] {
	const context: ProcessAbstentionChoiceReturnCodesContext = {
		numberOfSelectionsVector: electoralModelContext.numberOfSelectionsVector,
		presentationGroupsVector: electoralModelContext.presentationGroupsVector,
		abstentionGroupsVector: electoralModelContext.abstentionGroupsVector,
	};

	const input: ProcessAbstentionChoiceReturnCodesInput = {
		shortChoiceReturnCodes: shortChoiceReturnCodes,
		selectedAbstentions: selectedAbstentions,
	};

	const codes = processAbstentionChoiceReturnCodes(context, input);

	// Determine which presentation group indices had abstention (same filter order as the algorithm).
	const abstainedGroupIndices: number[] = Array.from({length: selectedAbstentions.size}, (_, i) => i)
		.filter(i => selectedAbstentions.get(i).value.equals(ImmutableBigInteger.ONE));

	return codes.elements().map((choiceReturnCode, idx) => ({
		presentationGroupIdentification: presentationGroups[abstainedGroupIndices[idx]].presentationGroupIdentification,
		abstentionChoiceReturnCode: choiceReturnCode
	}));
}
