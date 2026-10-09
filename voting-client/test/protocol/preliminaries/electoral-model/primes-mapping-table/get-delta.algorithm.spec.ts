/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {PrimeGqElement} from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {PrimitivesParams} from "../../../../../src/domain/primitives-params.types";
import {parsePrimitivesParams} from "../../../../../src/domain/primitives-params-parser";
import {PrimesMappingTable} from "../../../../../src/domain/election/primes-mapping-table";
import {PrimesMappingTableEntry} from "../../../../../src/domain/election/primes-mapping-table-entry";
import {getDelta} from "../../../../../src/protocol/preliminaries/electoral-model/primes-mapping-table/get-delta.algorithm";

import authenticateVoterResponseJson from "../../../../tools/data/authenticate-voter-response.json";

describe("GetDelta algorithm", (): void => {

	const primitivesParams: PrimitivesParams = parsePrimitivesParams(
		authenticateVoterResponseJson.votingClientPublicKeys,
		authenticateVoterResponseJson.primesMappingTable
	);

	describe("should return", (): void => {

		test("the correct number of write-in encoded voting options", (): void => {
			const numberOfWriteInOptions = 0;

			expect(getDelta(primitivesParams.primesMappingTable)).toEqual(numberOfWriteInOptions + 1);
		});

		test("the number of write-in entries plus one, for a table containing several write-in entries among other voting option types", (): void => {
			const gqGroup: GqGroup = new GqGroup(ImmutableBigInteger.fromNumber(59), ImmutableBigInteger.fromNumber(29), ImmutableBigInteger.fromNumber(3));
			const numberOfWriteInEntries = 3;

			const nonWriteInEntry: PrimesMappingTableEntry = new PrimesMappingTableEntry("question-0|answer-0", PrimeGqElement.fromValue(5, gqGroup), "BLANK|EMPTY_CANDIDATE_POSITION-0", "correctness-0");
			const writeInEntries: PrimesMappingTableEntry[] = [7, 17, 19].map((value, index) =>
				new PrimesMappingTableEntry(`question-${index + 1}|answer-${index + 1}`, PrimeGqElement.fromValue(value, gqGroup), `WRITE_IN|WRITE_IN_POSITION-${index}`, `correctness-${index + 1}`));

			const mixedPrimesMappingTable: PrimesMappingTable = new PrimesMappingTable(GroupVector.from([nonWriteInEntry, ...writeInEntries]));

			expect(getDelta(mixedPrimesMappingTable)).toEqual(numberOfWriteInEntries + 1);
		});

	});

	describe("should throw", (): void => {

		test("when primesMappingTable is null", (): void => {
			expect(() => getDelta(null)).toThrow(NullPointerError);
		});

	});

});
