/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { getKey } from "../../../../src/protocol/voting-phase/authenticate-voter/get-key.algorithm";
import { ZqElement } from "crypto-primitives-ts/lib/esm/math/zq_element";
import { PrimitivesParams } from "../../../../src/services/primitives-params.types";
import { parsePrimitivesParams } from "../../../../src/services/primitives-params-parser";
import { ParsedVerificationCard } from "../../../../src/protocol/voting-phase/authenticate-voter/authenticate-voter.types";

import authenticateVoterResponseJson from "../../../tools/data/authenticate-voter-response.json";

describe("Get key algorithm", function() {

  it("should return a private key", async function() {
    const parsedVerificationCard: ParsedVerificationCard = JSON.parse(authenticateVoterResponseJson.verificationCard);
    const primitivesParams: PrimitivesParams = parsePrimitivesParams(
      authenticateVoterResponseJson.votingClientPublicKeys,
      parsedVerificationCard,
      authenticateVoterResponseJson.primesMappingTable
    );

    const key: ZqElement = await getKey(
      {
        encryptionGroup: primitivesParams.encryptionGroup,
        electionEventId: authenticateVoterResponseJson.voterAuthenticationData.electionEventId,
        verificationCardSetId: authenticateVoterResponseJson.voterAuthenticationData.verificationCardSetId,
        electionPublicKey: primitivesParams.electionPublicKey,
        choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey,
        encodedVotingOptions: primitivesParams.encodedVotingOptions,
        actualVotingOptions: primitivesParams.actualVotingOptions,
        semanticInformation: primitivesParams.semanticInformation,
        ciSelections: primitivesParams.correctnessInformationSelections,
        ciVotingOptions: primitivesParams.correctnessInformationVotingOptions,
        characterLengthOfTheStartVotingKey: 24
      },
      "blzgkoo2vdlyyhk6qw4zfkkc",
      parsedVerificationCard.verificationCardKeystore,
      parsedVerificationCard.id
    );

    expect(null).not.toBe(key);
  }, 30000);

});


