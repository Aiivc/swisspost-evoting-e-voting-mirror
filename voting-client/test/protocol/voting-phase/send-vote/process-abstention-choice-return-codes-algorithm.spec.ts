/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {
	indices,
	processAbstentionChoiceReturnCodes
} from "../../../../src/protocol/voting-phase/send-vote/process-abstention-choice-return-codes.algorithm";
import {
	ProcessAbstentionChoiceReturnCodesContext,
	ProcessAbstentionChoiceReturnCodesInput
} from "../../../../src/protocol/voting-phase/send-vote/process-abstention-choice-return-codes.types";
import {ABSTENTION_CHOICE_RETURN_CODE_LENGTH} from "../../../../src/domain/constants";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {BASE10_ALPHABET} from "crypto-primitives-ts/lib/esm/math/base10-alphabet";
import {integerToString} from "crypto-primitives-ts/lib/esm/conversions";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {AbstentionGroupsVector} from "../../../../src/domain/election/abstention-groups-vector";
import {NumberOfSelectionsVector} from "../../../../src/domain/election/number-of-selections-vector";
import {PresentationGroupsVector} from "../../../../src/domain/election/presentation-groups-vector";
const randomService = new RandomService();

describe("ProcessAbstentionChoiceReturnCodes algorithm", function (): void {

	// Z_2 group for abstention group and abstention vector elements.
	const z2: ZqGroup = new ZqGroup(ImmutableBigInteger.TWO);
	const zero: ZqElement = ZqElement.create(0, z2);
	const one: ZqElement = ZqElement.create(1, z2);

	const pg1: number = 0;
	const pg2: number = 1;
	const pg3: number = 2;

	// Three elections, one per group:
	//   election 0 → group 0  (abstention not allowed)
	//   election 1 → group 1  (abstention allowed)
	//   election 2 → group 2  (abstention allowed)
	const presentationGroupsVector: PresentationGroupsVector = new PresentationGroupsVector(ImmutableArray.of(pg1, pg2, pg3));
	const abstentionGroupsVector: AbstentionGroupsVector = new AbstentionGroupsVector(GroupVector.of(zero, one, one));
	const numberOfSelectionsVector: NumberOfSelectionsVector = new NumberOfSelectionsVector(presentationGroupsVector.values.map(() => randomService.nextInt(10) + 1));

	const totalCRCs: number = numberOfSelectionsVector.values.elements().reduce((sum, psi_i) => sum + psi_i, 0);
	const shortChoiceReturnCodes: ImmutableArray<string> = ImmutableArray.from(Array.from({length: totalCRCs}, () => randomService.genRandomString(4, BASE10_ALPHABET)));

	const selectedAbstentions: GroupVector<ZqElement, ZqGroup> = GroupVector.of(zero, one, one);

	const context: ProcessAbstentionChoiceReturnCodesContext = {
		presentationGroupsVector,
		abstentionGroupsVector,
		numberOfSelectionsVector
	};

	describe("happy path", function (): void {

		test("should return no codes when abstention vector is all zeros", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(zero, zero, zero)}
			);
			expect(result).toHaveLength(0);
		});

		test("should return one ACC when exactly one group abstains", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(zero, one, zero)}
			);
			expect(result).toHaveLength(1);
		});

		test("should return one ACC per abstaining group when multiple groups abstain", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions}
			);
			expect(result).toHaveLength(2);
		});

		test("each ACC must have length ABSTENTION_CHOICE_RETURN_CODE_LENGTH", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions}
			);
			result.forEach(acc => {
				expect(acc).toHaveLength(ABSTENTION_CHOICE_RETURN_CODE_LENGTH);
			});
		});

		test("each ACC must end with the corresponding suffix", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions}
			);

			const abstainedPresentationGroups = context.presentationGroupsVector.values.filter(group => selectedAbstentions.get(group).value.intValue() === 1);
			abstainedPresentationGroups.forEach((group, index) => {
				expect(result.get(index).endsWith(integerToString(ImmutableBigInteger.fromNumber(group + 10)))).toBe(true);
			});
		});

		test("should produce deterministic output for same inputs", function (): void {
			const input: ProcessAbstentionChoiceReturnCodesInput = {shortChoiceReturnCodes, selectedAbstentions};
			const result1: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, input);
			const result2: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, input);
			expect(result1).toStrictEqual(result2);
		});

		test("should only include CRCs from abstaining groups — not from non-abstaining groups", function (): void {
			const resultGroup1: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, {
				shortChoiceReturnCodes,
				selectedAbstentions: GroupVector.of(zero, one, zero)
			});
			const resultGroup2: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, {
				shortChoiceReturnCodes,
				selectedAbstentions: GroupVector.of(zero, zero, one)
			});
			expect(resultGroup1.get(0)).not.toStrictEqual(resultGroup2.get(0));
		});

		test("should work with a single presentation group", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				{presentationGroupsVector: new PresentationGroupsVector(ImmutableArray.of(pg1)), abstentionGroupsVector: new AbstentionGroupsVector(GroupVector.of(one)), numberOfSelectionsVector: new NumberOfSelectionsVector(ImmutableArray.of(3))},
				{shortChoiceReturnCodes: ImmutableArray.of("1111", "2222", "3333"), selectedAbstentions: GroupVector.of(one)}
			);
			expect(result).toHaveLength(1);
			expect(result.get(0)).toHaveLength(ABSTENTION_CHOICE_RETURN_CODE_LENGTH);
			expect(result.get(0)).toBe("666610");
		});

		test("ACC must consist only of decimal digits", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(zero, one, one)}
			);
			result.forEach(acc => {
				expect(acc).toMatch(/^\d{6}$/);
			});
		});

	});

	describe("should fail with", function (): void {

		const defaultInput: ProcessAbstentionChoiceReturnCodesInput = {
			shortChoiceReturnCodes,
			selectedAbstentions: GroupVector.of(zero, one, zero)
		};

		test("null arguments throws NullPointerError", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(null, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, null)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes({...context, presentationGroupsVector: null}, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes({...context, abstentionGroupsVector: null}, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes({...context, numberOfSelectionsVector: null}, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, {...defaultInput, shortChoiceReturnCodes: null})).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, {...defaultInput, selectedAbstentions: null})).toThrow(NullPointerError);
		});

		test("abstention vector element not in Z_2", function (): void {
			const z5: ZqGroup = new ZqGroup(ImmutableBigInteger.fromNumber(5));
			const notZ2Element: ZqElement = ZqElement.create(1, z5);
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(zero, notZ2Element, zero)}
			)).toThrow();
		});

		test("abstentionGroups element not in Z_2", function (): void {
			const z5: ZqGroup = new ZqGroup(ImmutableBigInteger.fromNumber(5));
			const notZ2Element: ZqElement = ZqElement.create(1, z5);
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, abstentionGroupsVector: new AbstentionGroupsVector(GroupVector.of(zero, notZ2Element, one))},
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(zero, one, zero)}
			)).toThrow();
		});

		test("shortChoiceReturnCodes length not matching total selections", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes: ImmutableArray.of("1234", "5678"), selectedAbstentions: GroupVector.of(zero, one, zero)}  // too short — need 6
			)).toThrow();
		});

		test("selectedAbstentions length not matching number of presentation groups", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(zero, one)}  // only 2 entries, need 3
			)).toThrow();
		});

		test("abstaining from a group that does not allow abstention", function (): void {
			// group 0 has ag[0]=0 (no abstention), but selectedAbstentions has a[0]=1
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, selectedAbstentions: GroupVector.of(one, zero, zero)}
			)).toThrow();
		});

		test("presentationGroups skipping a group index", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroupsVector: new PresentationGroupsVector(ImmutableArray.of(pg1, pg3)), abstentionGroupsVector: new AbstentionGroupsVector(GroupVector.of(one, one)), numberOfSelectionsVector: new NumberOfSelectionsVector(ImmutableArray.of(1, 1))},  // skips group 1: 0 → 2
				{shortChoiceReturnCodes: ImmutableArray.of("1234", "5678"), selectedAbstentions: GroupVector.of(one, one)}
			)).toThrow();
		});

		test("empty presentationGroups throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, presentationGroupsVector: new PresentationGroupsVector(ImmutableArray.of())},
				defaultInput
			)).toThrow();
		});

		test("empty abstentionGroups throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, abstentionGroupsVector: new AbstentionGroupsVector(GroupVector.of())},
				defaultInput
			)).toThrow();
		});

		test("empty selectableVotingOptions throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, numberOfSelectionsVector: new NumberOfSelectionsVector(ImmutableArray.of())},
				defaultInput
			)).toThrow();
		});

		test("empty selectedAbstentions throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{...defaultInput, selectedAbstentions: GroupVector.of()}
			)).toThrow();
		});

		test("shortChoiceReturnCodes with non-digit characters throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroupsVector: new PresentationGroupsVector(ImmutableArray.of(pg1)), abstentionGroupsVector: new AbstentionGroupsVector(GroupVector.of(one)), numberOfSelectionsVector: new NumberOfSelectionsVector(ImmutableArray.of(1))},
				{shortChoiceReturnCodes: ImmutableArray.of("abcd"), selectedAbstentions: GroupVector.of(one)}
			)).toThrow();
		});

		test("shortChoiceReturnCodes with wrong length throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroupsVector: new PresentationGroupsVector(ImmutableArray.of(pg1)), abstentionGroupsVector: new AbstentionGroupsVector(GroupVector.of(one)), numberOfSelectionsVector: new NumberOfSelectionsVector(ImmutableArray.of(1))},
				{shortChoiceReturnCodes: ImmutableArray.of("12"), selectedAbstentions: GroupVector.of(one)}
			)).toThrow();
		});
	});
});

describe("calling indices with", function (): void {

	const g0: number = 0;
	const g1: number = 1;
	const g2: number = 2;

	test("specific values gives the expected output", function (): void {

		const pg: PresentationGroupsVector = new PresentationGroupsVector(ImmutableArray.of(g0, g0, g1, g2, g2));
		const psi: NumberOfSelectionsVector = new NumberOfSelectionsVector(ImmutableArray.of(2, 1, 4, 1, 1));

		expect(indices(0, pg, psi)).toStrictEqual(ImmutableArray.of(0, 3));
		expect(indices(1, pg, psi)).toStrictEqual(ImmutableArray.of(3, 7));
		expect(indices(2, pg, psi)).toStrictEqual(ImmutableArray.of(7, 9));

	});

	test("single election in single group returns [0, psi[0])", function (): void {
		expect(indices(0, new PresentationGroupsVector(ImmutableArray.of(g0)), new NumberOfSelectionsVector(ImmutableArray.of(5)))).toStrictEqual(ImmutableArray.of(0, 5));
	});

	test("all elections in the same group accumulates all psi values", function (): void {
		expect(indices(0, new PresentationGroupsVector(ImmutableArray.of(g0, g0, g0)), new NumberOfSelectionsVector(ImmutableArray.of(2, 3, 1)))).toStrictEqual(ImmutableArray.of(0, 6));
	});

	test("valid input produces non-overlapping, contiguous ranges", function (): void {
		const pg: PresentationGroupsVector = new PresentationGroupsVector(ImmutableArray.of(g0, g0, g1, g2, g2));
		const psi: NumberOfSelectionsVector = new NumberOfSelectionsVector(pg.values.map(() => randomService.nextInt(10) + 1));
		const [start0, end0] = indices(0, pg, psi).elements();
		const [start1, end1] = indices(1, pg, psi).elements();
		const [start2, end2] = indices(2, pg, psi).elements();
		expect(start0).toBe(0);
		expect(end0).toBe(start1);
		expect(end1).toBe(start2);
		expect(end2).toBe(psi.values.elements().reduce((a, b) => a + b, 0));
	});

});

