/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {PresentationGroupAnswers} from "e-voting-libraries-ui-kit";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";

/**
 * Gets and validates the selected abstentions from the voter's answers.
 *
 * @param {PresentationGroupAnswers[]} presentationGroupsAnswers - the voter's answers by presentation groups.
 * @returns {GroupVector<ZqElement, ZqGroup>} - the list of selected abstentions.
 */
export function getSelectedAbstentions(presentationGroupsAnswers: PresentationGroupAnswers[]): GroupVector<ZqElement, ZqGroup> {
	const Z_2 = new ZqGroup(ImmutableBigInteger.TWO);

	return GroupVector.from([...presentationGroupsAnswers]
		.sort((a, b) => Number(a.position) - Number(b.position))
		.map(presentationGroupAnswers => presentationGroupAnswers.abstention)
		.map(abstention => abstention ? 1 : 0)
		.map(element => ZqElement.create(element, Z_2)));
}