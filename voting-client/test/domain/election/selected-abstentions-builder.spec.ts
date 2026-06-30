/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {PresentationGroupAnswers} from "e-voting-libraries-ui-kit";
import {createPresentationGroupAnswers} from "../mocks/mock-voter-answers";
import {getSelectedAbstentions} from "../../../src/domain/election/selected-abstentions-builder";
import presentationGroupAnswersJson from "../../tools/data/presentation-group-answers.json";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";

describe('Selected abstentions builder', function (): void {
	const presentationGroupAnswers: PresentationGroupAnswers[] = createPresentationGroupAnswers();

	test('with valid voter answers file should not throw', function (): void {
		expect(() => getSelectedAbstentions(presentationGroupAnswersJson)).not.toThrow();
	});

	test('with valid voter answers should not throw', function (): void {
		expect(() => getSelectedAbstentions(presentationGroupAnswers)).not.toThrow();
	});

	test('with wrong order voter answers should build sorted abstentions', function (): void {
		const wrongOrderPresentationGroupAnswers: PresentationGroupAnswers[] = [...presentationGroupAnswers].reverse();

		const selectedAbstentions: GroupVector<ZqElement, ZqGroup> = getSelectedAbstentions(wrongOrderPresentationGroupAnswers);
		presentationGroupAnswers.forEach(presentationGroupAnswers => {
			const selectedAbstention: ZqElement = selectedAbstentions.get(presentationGroupAnswers.position - 1);
			const expectedAbstention: ZqElement = ZqElement.create(presentationGroupAnswers.abstention ? 1 : 0, new ZqGroup(ImmutableBigInteger.TWO));
			expect(selectedAbstention).toStrictEqual(expectedAbstention);
		})
	});
});