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
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {BASE10_ALPHABET} from "crypto-primitives-ts/lib/esm/math/base10-alphabet";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";

const randomService = new RandomService();

describe("ProcessAbstentionChoiceReturnCodes algorithm", function (): void {

	// Z_2 group for abstention group and abstention vector elements.
	const z2: ZqGroup = new ZqGroup(ImmutableBigInteger.TWO);
	const zero: ZqElement = ZqElement.create(0, z2);
	const one: ZqElement = ZqElement.create(1, z2);

	const pg0: number = 0;
	const pg1: number = 1;
	const pg2: number = 2;

	// Three elections, one per group:
	//   election 0 → group 0  (abstention not allowed)
	//   election 1 → group 1  (abstention allowed)
	//   election 2 → group 2  (abstention allowed)
	const presentationGroups: ImmutableArray<number> = ImmutableArray.of(pg0, pg1, pg2);
	const abstentionGroups: ImmutableArray<ZqElement> = ImmutableArray.of(zero, one, one);
	const psiVector: ImmutableArray<number> = presentationGroups.map(() => randomService.nextInt(10) + 1);

	const totalCRCs: number = psiVector.elements().reduce((sum, psi_i) => sum + psi_i, 0);
	const shortChoiceReturnCodes: ImmutableArray<string> = ImmutableArray.from(Array.from({length: totalCRCs}, () => randomService.genRandomString(4, BASE10_ALPHABET)));

	const suffixSet: Set<string> = new Set<string>();
	while (suffixSet.size < abstentionGroups.length) {
		suffixSet.add(randomService.genRandomString(2, BASE10_ALPHABET));
	}
	const suffixes: ImmutableArray<string> = ImmutableArray.from([...suffixSet]);

	const context: ProcessAbstentionChoiceReturnCodesContext = {
		presentationGroups,
		abstentionGroups,
		selectableVotingOptions: psiVector
	};

	describe("happy path", function (): void {

		test("should return no codes when abstention vector is all zeros", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, zero, zero), suffixes}
			);
			expect(result).toHaveLength(0);
		});

		test("should return one ACC when exactly one group abstains", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, zero), suffixes}
			);
			expect(result).toHaveLength(1);
		});

		test("should return one ACC per abstaining group when multiple groups abstain", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, one), suffixes}
			);
			expect(result).toHaveLength(2);
		});

		test("each ACC must have length ABSTENTION_CHOICE_RETURN_CODE_LENGTH", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, one), suffixes}
			);
			result.forEach(acc => {
				expect(acc).toHaveLength(ABSTENTION_CHOICE_RETURN_CODE_LENGTH);
			});
		});

		test("each ACC must end with the corresponding suffix", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, one), suffixes}
			);
			expect(result.get(0).endsWith(suffixes.get(1))).toBe(true); // group 1 abstains
			expect(result.get(1).endsWith(suffixes.get(2))).toBe(true); // group 2 abstains
		});

		test("should produce deterministic output for same inputs", function (): void {
			const input: ProcessAbstentionChoiceReturnCodesInput = {shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, one), suffixes};
			const result1: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, input);
			const result2: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, input);
			expect(result1).toStrictEqual(result2);
		});

		test("should only include CRCs from abstaining groups — not from non-abstaining groups", function (): void {
			const resultGroup1: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, {
				shortChoiceReturnCodes,
				abstentionVector: ImmutableArray.of(zero, one, zero),
				suffixes
			});
			const resultGroup2: ImmutableArray<string> = processAbstentionChoiceReturnCodes(context, {
				shortChoiceReturnCodes,
				abstentionVector: ImmutableArray.of(zero, zero, one),
				suffixes
			});
			expect(resultGroup1.get(0)).not.toStrictEqual(resultGroup2.get(0));
		});

		test("should work with a single presentation group", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg0), abstentionGroups: ImmutableArray.of(one), selectableVotingOptions: ImmutableArray.of(3)},
				{shortChoiceReturnCodes: ImmutableArray.of("1111", "2222", "3333"), abstentionVector: ImmutableArray.of(one), suffixes: ImmutableArray.of("02")}
			);
			expect(result).toHaveLength(1);
			expect(result.get(0)).toHaveLength(ABSTENTION_CHOICE_RETURN_CODE_LENGTH);
			expect(result.get(0)).toBe("666602");
		});

		test("ACC must consist only of decimal digits", function (): void {
			const result: ImmutableArray<string> = processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, one), suffixes}
			);
			result.forEach(acc => {
				expect(acc).toMatch(/^\d{6}$/);
			});
		});

	});

	describe("should fail with", function (): void {

		const defaultInput: ProcessAbstentionChoiceReturnCodesInput = {
			shortChoiceReturnCodes,
			abstentionVector: ImmutableArray.of(zero, one, zero),
			suffixes
		};

		test("null arguments throws NullPointerError", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(null, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, null)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes({...context, presentationGroups: null}, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes({...context, abstentionGroups: null}, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes({...context, selectableVotingOptions: null}, defaultInput)).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, {...defaultInput, shortChoiceReturnCodes: null})).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, {...defaultInput, abstentionVector: null})).toThrow(NullPointerError);
			expect(() => processAbstentionChoiceReturnCodes(context, {...defaultInput, suffixes: null})).toThrow(NullPointerError);
		});

		test("abstention vector element not in Z_2", function (): void {
			const z5: ZqGroup = new ZqGroup(ImmutableBigInteger.fromNumber(5));
			const notZ2Element: ZqElement = ZqElement.create(1, z5);
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, notZ2Element, zero), suffixes}
			)).toThrow();
		});

		test("abstentionGroups element not in Z_2", function (): void {
			const z5: ZqGroup = new ZqGroup(ImmutableBigInteger.fromNumber(5));
			const notZ2Element: ZqElement = ZqElement.create(1, z5);
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, abstentionGroups: ImmutableArray.of(zero, notZ2Element, one)},
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, zero), suffixes}
			)).toThrow();
		});

		test("shortChoiceReturnCodes length not matching total selections", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes: ImmutableArray.of("1234", "5678"), abstentionVector: ImmutableArray.of(zero, one, zero), suffixes}  // too short — need 6
			)).toThrow();
		});

		test("abstentionVector length not matching number of presentation groups", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one), suffixes}  // only 2 entries, need 3
			)).toThrow();
		});

		test("suffixes length not matching number of presentation groups", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, zero), suffixes: ImmutableArray.of("00", "02")}  // only 2 suffixes, need 3
			)).toThrow();
		});

		test("abstaining from a group that does not allow abstention", function (): void {
			// group 0 has ag[0]=0 (no abstention), but abstentionVector has a[0]=1
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(one, zero, zero), suffixes}
			)).toThrow();
		});

		test("non-unique suffixes", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{shortChoiceReturnCodes, abstentionVector: ImmutableArray.of(zero, one, one), suffixes: ImmutableArray.of("00", "02", "02")}  // duplicate suffix "02"
			)).toThrow();
		});

		test("presentationGroups decreasing (violates non-decreasing order)", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg1, pg0), abstentionGroups: ImmutableArray.of(one, one), selectableVotingOptions: ImmutableArray.of(1, 1)},  // decreases: 1 → 0
				{shortChoiceReturnCodes: ImmutableArray.of("1234", "5678"), abstentionVector: ImmutableArray.of(one, one), suffixes: ImmutableArray.of("01", "02")}
			)).toThrow();
		});

		test("presentationGroups skipping a group index", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg0, pg2), abstentionGroups: ImmutableArray.of(one, one), selectableVotingOptions: ImmutableArray.of(1, 1)},  // skips group 1: 0 → 2
				{shortChoiceReturnCodes: ImmutableArray.of("1234", "5678"), abstentionVector: ImmutableArray.of(one, one), suffixes: ImmutableArray.of("01", "02")}
			)).toThrow();
		});

		test("empty presentationGroups throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, presentationGroups: ImmutableArray.of()},
				defaultInput
			)).toThrow();
		});

		test("empty abstentionGroups throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, abstentionGroups: ImmutableArray.of()},
				defaultInput
			)).toThrow();
		});

		test("empty selectableVotingOptions throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{...context, selectableVotingOptions: ImmutableArray.of()},
				defaultInput
			)).toThrow();
		});

		test("empty abstentionVector throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{...defaultInput, abstentionVector: ImmutableArray.of()}
			)).toThrow();
		});

		test("empty suffixes throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				context,
				{...defaultInput, suffixes: ImmutableArray.of()}
			)).toThrow();
		});

		test("shortChoiceReturnCodes with non-digit characters throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg0), abstentionGroups: ImmutableArray.of(one), selectableVotingOptions: ImmutableArray.of(1)},
				{shortChoiceReturnCodes: ImmutableArray.of("abcd"), abstentionVector: ImmutableArray.of(one), suffixes: ImmutableArray.of("02")}
			)).toThrow();
		});

		test("shortChoiceReturnCodes with wrong length throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg0), abstentionGroups: ImmutableArray.of(one), selectableVotingOptions: ImmutableArray.of(1)},
				{shortChoiceReturnCodes: ImmutableArray.of("12"), abstentionVector: ImmutableArray.of(one), suffixes: ImmutableArray.of("02")}
			)).toThrow();
		});

		test("suffixes with non-digit characters throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg0), abstentionGroups: ImmutableArray.of(one), selectableVotingOptions: ImmutableArray.of(1)},
				{shortChoiceReturnCodes: ImmutableArray.of("1234"), abstentionVector: ImmutableArray.of(one), suffixes: ImmutableArray.of("ab")}
			)).toThrow();
		});

		test("suffixes with wrong length throws", function (): void {
			expect(() => processAbstentionChoiceReturnCodes(
				{presentationGroups: ImmutableArray.of(pg0), abstentionGroups: ImmutableArray.of(one), selectableVotingOptions: ImmutableArray.of(1)},
				{shortChoiceReturnCodes: ImmutableArray.of("1234"), abstentionVector: ImmutableArray.of(one), suffixes: ImmutableArray.of("0")}
			)).toThrow();
		});

	});
});

describe("calling indices with", function (): void {

	// Use a Z_3 group for presentation group elements representing group indices 0, 1, 2.
	const g0: number = 0;
	const g1: number = 1;
	const g2: number = 2;

	test("specific values gives the expected output", function (): void {

		const pg: ImmutableArray<number> = ImmutableArray.of(g0, g0, g1, g2, g2);
		const psi: ImmutableArray<number> = ImmutableArray.of(2, 1, 4, 1, 1);

		expect(indices(0, pg, psi)).toStrictEqual(ImmutableArray.of(0, 3));
		expect(indices(1, pg, psi)).toStrictEqual(ImmutableArray.of(3, 7));
		expect(indices(2, pg, psi)).toStrictEqual(ImmutableArray.of(7, 9));

	});

	test("single election in single group returns [0, psi[0])", function (): void {
		expect(indices(0, ImmutableArray.of(g0), ImmutableArray.of(5))).toStrictEqual(ImmutableArray.of(0, 5));
	});

	test("all elections in the same group accumulates all psi values", function (): void {
		expect(indices(0, ImmutableArray.of(g0, g0, g0), ImmutableArray.of(2, 3, 1))).toStrictEqual(ImmutableArray.of(0, 6));
	});

	test("valid input produces non-overlapping, contiguous ranges", function (): void {
		const pg: ImmutableArray<number> = ImmutableArray.of(g0, g0, g1, g2, g2);
		const psi: ImmutableArray<number> = pg.map(() => randomService.nextInt(10) + 1);
		const [start0, end0] = indices(0, pg, psi).elements();
		const [start1, end1] = indices(1, pg, psi).elements();
		const [start2, end2] = indices(2, pg, psi).elements();
		expect(start0).toBe(0);
		expect(end0).toBe(start1);
		expect(end1).toBe(start2);
		expect(end2).toBe(psi.elements().reduce((a, b) => a + b, 0));
	});

});

