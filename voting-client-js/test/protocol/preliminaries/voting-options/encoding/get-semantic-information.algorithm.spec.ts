/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { NullPointerError } from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import { PrimitivesParams } from "../../../../../src/services/primitives-params.types";
import { parsePrimitivesParams } from "../../../../../src/services/primitives-params-parser";
import { getSemanticInformation } from "../../../../../src/protocol/preliminaries/voting-options/encoding/get-semantic-information.algorithm";

import authenticateVoterResponseJson from "../../../../tools/data/authenticate-voter-response.json";

describe("GetSemanticInformation algorithm", (): void => {

  const primitivesParams: PrimitivesParams = parsePrimitivesParams(
    authenticateVoterResponseJson.votingClientPublicKeys,
    JSON.parse(authenticateVoterResponseJson.verificationCard),
    authenticateVoterResponseJson.primesMappingTable
  );

  describe("should return", (): void => {

    test("all semantic information", (): void => {
      const semanticInformationList: string[] = getSemanticInformation(primitivesParams.primesMappingTable);
      expect(primitivesParams.primesMappingTable.size()).toEqual(semanticInformationList.length);
    });

  });

  describe("should throw", (): void => {

    test("when primesMappingTable is null", (): void => {
      expect(() => getSemanticInformation(null)).toThrow(NullPointerError);
    });

  });

});