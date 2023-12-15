/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {PrimitivesParams} from "../../../../../src/domain/primitives-params.types";
import {parsePrimitivesParams} from "../../../../../src/domain/primitives-params-parser";
import {getDeltaHat} from "../../../../../src/protocol/preliminaries/voting-options/encoding/get-delta-hat.algorithm";

import authenticateVoterResponseJson from "../../../../tools/data/authenticate-voter-response.json";

describe("GetDeltaHat algorithm", (): void => {

	const primitivesParams: PrimitivesParams = parsePrimitivesParams(
		authenticateVoterResponseJson.votingClientPublicKeys,
		authenticateVoterResponseJson.primesMappingTable
	);

	describe("should return", (): void => {

		test("the correct number of write-in encoded voting options", (): void => {
			const numberOfWriteInOptions = 1;

			expect(getDeltaHat(primitivesParams.primesMappingTable)).toEqual(numberOfWriteInOptions + 1);
		});

	});

	describe("should throw", (): void => {

		test("when primesMappingTable is null", (): void => {
			expect(() => getDeltaHat(null)).toThrow(NullPointerError);
		});

	});

});
