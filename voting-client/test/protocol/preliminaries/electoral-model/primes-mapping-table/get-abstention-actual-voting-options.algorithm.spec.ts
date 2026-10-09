/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {PrimitivesParams} from "../../../../../src/domain/primitives-params.types";
import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import {parsePrimitivesParams} from "../../../../../src/domain/primitives-params-parser";

import authenticateVoterResponseJson from "../../../../tools/data/authenticate-voter-response.json";
import {
	getAbstentionActualVotingOptions
} from "../../../../../src/protocol/preliminaries/electoral-model/primes-mapping-table/get-abstention-actual-voting-options.algorithm";
import {VotingOptionType} from "../../../../../src/domain/election/voting-option.type";

describe("GetAbstentionActualVotingOptions algorithm", (): void => {

	const primitivesParams: PrimitivesParams = parsePrimitivesParams(
		authenticateVoterResponseJson.votingClientPublicKeys,
		authenticateVoterResponseJson.primesMappingTable
	);

	describe("should return", (): void => {

		test("abstention actual voting options for the given presentation group", (): void => {
			const presentationGroup: number = authenticateVoterResponseJson.voterMaterial.presentationGroups
				.find(presentationGroup => presentationGroup.abstentionAllowed).position;
			const abstentionActualVotingOptions: ImmutableArray<string> = getAbstentionActualVotingOptions(primitivesParams.primesMappingTable, presentationGroup - 1);

			expect(abstentionActualVotingOptions.elements().every(abstentionActualVotingOption => {
				const semanticInformation: string = primitivesParams.primesMappingTable.getPrimesMappingTableEntry(abstentionActualVotingOption).semanticInformation;
				return semanticInformation.startsWith(`${VotingOptionType.ABSTENTION}|PRESENTATION_GROUP_POSITION-${presentationGroup}`)
			})).toBeTruthy();
		});
	});

	describe("should throw", (): void => {

		test("when primesMappingTable is null", (): void => {
			expect(() => getAbstentionActualVotingOptions(null, 1)).toThrow(NullPointerError);
		});

		test("when presentationGroup is negative", (): void => {
			expect(() => getAbstentionActualVotingOptions(primitivesParams.primesMappingTable, -1)).toThrow(IllegalArgumentError);
		});
	});
});
