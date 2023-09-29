/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { parsePrimitivesParams } from "../../src/services/primitives-params-parser";

import authenticateVoterResponseJson from "../tools/data/authenticate-voter-response.json";

describe("Primitives params parser", function(): void {

  test("should parse all the primitives", function(): void {
    expect(() => parsePrimitivesParams(
      authenticateVoterResponseJson.votingClientPublicKeys,
      JSON.parse(authenticateVoterResponseJson.verificationCard),
      authenticateVoterResponseJson.primesMappingTable
    )).not.toThrow();
  });
});
