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
import {
	getWriteInEncodedVotingOptions
} from "../../../../../src/protocol/preliminaries/electoral-model/primes-mapping-table/get-write-in-encoded-voting-options.algorithm";

import authenticateVoterResponseJson from "../../../../tools/data/authenticate-voter-response.json";

describe("GetWriteInEncodedVotingOptions algorithm", (): void => {

	const primitivesParams: PrimitivesParams = parsePrimitivesParams(
		authenticateVoterResponseJson.votingClientPublicKeys,
		authenticateVoterResponseJson.primesMappingTable
	);

	describe("should return", (): void => {

		test("the correct number of write-in encoded voting options", (): void => {
			const writeInEncodedVotingOptions: GroupVector<PrimeGqElement, GqGroup> = getWriteInEncodedVotingOptions(primitivesParams.primesMappingTable);
			const numberOfWriteInOptions = 0;

			expect(writeInEncodedVotingOptions.size).toEqual(numberOfWriteInOptions);
		});

		test("only the encoded voting options of write-in entries, preserving their order, from a table also containing blank and abstention entries", (): void => {
			const gqGroup: GqGroup = new GqGroup(ImmutableBigInteger.fromNumber(59), ImmutableBigInteger.fromNumber(29), ImmutableBigInteger.fromNumber(3));

			const firstBlankEntry: PrimesMappingTableEntry = new PrimesMappingTableEntry("question-0|answer-0", PrimeGqElement.fromValue(5, gqGroup), "BLANK|EMPTY_CANDIDATE_POSITION-0", "correctness-0");
			const firstWriteInEntry: PrimesMappingTableEntry = new PrimesMappingTableEntry("question-1|answer-1", PrimeGqElement.fromValue(7, gqGroup), "WRITE_IN|WRITE_IN_POSITION-0", "correctness-1");
			const secondBlankEntry: PrimesMappingTableEntry = new PrimesMappingTableEntry("question-2|answer-2", PrimeGqElement.fromValue(17, gqGroup), "BLANK|EMPTY_CANDIDATE_POSITION-1", "correctness-2");
			const secondWriteInEntry: PrimesMappingTableEntry = new PrimesMappingTableEntry("question-3|answer-3", PrimeGqElement.fromValue(19, gqGroup), "WRITE_IN|WRITE_IN_POSITION-1", "correctness-3");
			const abstentionEntry: PrimesMappingTableEntry = new PrimesMappingTableEntry("question-4|answer-4", PrimeGqElement.fromValue(29, gqGroup), "ABSTENTION|PRESENTATION_GROUP_POSITION-1|ABSTENTION_POSITION-1", "correctness-4");

			const mixedPrimesMappingTable: PrimesMappingTable = new PrimesMappingTable(GroupVector.from([firstBlankEntry, firstWriteInEntry, secondBlankEntry, secondWriteInEntry, abstentionEntry]));

			const writeInEncodedVotingOptions: GroupVector<PrimeGqElement, GqGroup> = getWriteInEncodedVotingOptions(mixedPrimesMappingTable);

			expect(writeInEncodedVotingOptions.elements).toStrictEqual([firstWriteInEntry.encodedVotingOption, secondWriteInEntry.encodedVotingOption]);
		});

	});

	describe("should throw", (): void => {

		test("when primesMappingTable is null", (): void => {
			expect(() => getWriteInEncodedVotingOptions(null)).toThrow(NullPointerError);
		});

	});

});
