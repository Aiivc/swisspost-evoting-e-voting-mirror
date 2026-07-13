/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {PrimitivesParams} from "../../../../../src/domain/primitives-params.types";
import {parsePrimitivesParams} from "../../../../../src/domain/primitives-params-parser";
import {VotingOptionType} from "../../../../../src/domain/election/voting-option.type";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import {getPresentationGroup} from "../../../../../src/protocol/preliminaries/electoral-model/primes-mapping-table/get-presentation-group.algorithm";
import {PrimesMappingTableEntry} from "../../../../../src/domain/election/primes-mapping-table-entry";

import authenticateVoterResponseJson from "../../../../tools/data/authenticate-voter-response.json";

describe("GetPresentationGroup algorithm", (): void => {

	const primitivesParams: PrimitivesParams = parsePrimitivesParams(
		authenticateVoterResponseJson.votingClientPublicKeys,
		authenticateVoterResponseJson.primesMappingTable
	);

	describe("should return", (): void => {

		test("presentation group when the voting option is an abstention", (): void => {
			const abstentionOption: PrimesMappingTableEntry = primitivesParams.primesMappingTable.pTable.elements
				.find(entry => entry.semanticInformation.startsWith(VotingOptionType.ABSTENTION));
			const presentationGroup: number = getPresentationGroup(primitivesParams.primesMappingTable, abstentionOption.actualVotingOption);

			const expectedPresentationGroup: number = Number(new RegExp(/PRESENTATION_GROUP_POSITION-(\d+)/)
				.exec(abstentionOption.semanticInformation)[1]);
			expect(presentationGroup).toEqual(expectedPresentationGroup);
			expect(abstentionOption.semanticInformation
				.startsWith(`${VotingOptionType.ABSTENTION}|PRESENTATION_GROUP_POSITION-${presentationGroup}`)
			).toBeTruthy();
		});

		test("-1 when the voting option is not an abstention", (): void => {
			const blankOption: PrimesMappingTableEntry = primitivesParams.primesMappingTable.pTable.elements
				.find(entry => entry.semanticInformation.startsWith(VotingOptionType.BLANK));
			const presentationGroup: number = getPresentationGroup(primitivesParams.primesMappingTable, blankOption.actualVotingOption);

			expect(presentationGroup).toEqual(-1);
		});
	});

	describe("should throw", (): void => {

		test("when primesMappingTable is null", (): void => {
			expect(() => getPresentationGroup(null, "id1|id2")).toThrow(NullPointerError);
		});

		test("when actualVotingOption is invalid", (): void => {
			expect(() => getPresentationGroup(primitivesParams.primesMappingTable, "not VAal1d")).toThrow(IllegalArgumentError);
		});
	});
});