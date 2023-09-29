/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { Vote } from "../../../../src/protocol/voting-phase/send-vote/send-vote.types";
import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { ZqGroup } from "crypto-primitives-ts/lib/esm/math/zq_group";
import { GqElement } from "crypto-primitives-ts/lib/esm/math/gq_element";
import { ZqElement } from "crypto-primitives-ts/lib/esm/math/zq_element";
import { createVote } from "../../../../src/protocol/voting-phase/send-vote/create-vote.algorithm";
import { getGqGroup } from "../../../tools/data/group-test-data";
import { GqGroupGenerator } from "../../../tools/generators/gq-group-generator";
import { PrimitivesParams } from "../../../../src/services/primitives-params.types";
import { ZqGroupGenerator } from "../../../tools/generators/zq-group-generator";
import { parsePrimitivesParams } from "../../../../src/services/primitives-params-parser";
import { ParsedVerificationCard } from "../../../../src/protocol/voting-phase/authenticate-voter/authenticate-voter.types";
import { ElGamalMultiRecipientPublicKey } from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";

import authenticateVoterResponseJson from "../../../tools/data/authenticate-voter-response.json";

describe("Create vote algorithm", function(): void {
  "use strict";

  const primitivesParams: PrimitivesParams = parsePrimitivesParams(
    authenticateVoterResponseJson.votingClientPublicKeys,
    JSON.parse(authenticateVoterResponseJson.verificationCard),
    authenticateVoterResponseJson.primesMappingTable
  );

  const gqGroupGenerator: GqGroupGenerator = new GqGroupGenerator(primitivesParams.encryptionGroup);

  const gqElementsEl: GqElement[] = gqGroupGenerator.genRandomGqElements(2);
  const electionPublicKey: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(gqElementsEl);

  const gqElementsCcr: GqElement[] = gqGroupGenerator.genRandomGqElements(6);
  const choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(gqElementsCcr);

  const zqGroup: ZqGroup = ZqGroup.sameOrderAs(primitivesParams.encryptionGroup);
  const zqGroupGenerator: ZqGroupGenerator = new ZqGroupGenerator(zqGroup);
  const verificationCardSecretKey: ZqElement = zqGroupGenerator.genRandomZqElementMember();

  const parsedVerificationCard: ParsedVerificationCard = JSON.parse(authenticateVoterResponseJson.verificationCard);

  const actualVotingOptions: string [] = [
    "ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572", // 7
    "ch_test|e9da718b-469e-35d4-8d7d-d6329621e755", // 37
    "ch_test|d0f886b7-03a8-3d8a-9e7d-4c9bfa02ddc6" // 59
  ];

  function getSelectedVotingOptions(actualVotingOptions: string[], length: number): string[] {

    return actualVotingOptions.slice(0, length);

  }

  function runCreateVote(testParameters: TestParameters = {}): Vote {
    return createVote(
      {
        encryptionGroup: primitivesParams.encryptionGroup,
        electionEventId: testParameters.electionEventId || authenticateVoterResponseJson.voterAuthenticationData.electionEventId,
        numberOfSelectableVotingOptions: 2,
        numberOfAllowedWriteInsPlusOne: primitivesParams.totalNumberOfWriteIns + 1,
        primesMappingTable: primitivesParams.primesMappingTable
      },
      testParameters.verificationCardId || parsedVerificationCard.id,
      testParameters.selectedVotingOptions || getSelectedVotingOptions(actualVotingOptions, 2),
      testParameters.selectedWriteIns || ["Eins Hans"],
      testParameters.electionPublicKey || electionPublicKey,
      testParameters.choiceReturnCodesEncryptionPublicKey || choiceReturnCodesEncryptionPublicKey,
      testParameters.verificationCardSecretKey || verificationCardSecretKey
    );
  }

  test("must create a vote with correct information", function(): void {
    expect(() => runCreateVote()).not.toThrow();
  });


  describe("should fail with", function(): void {
    const otherGqGroup: GqGroup = getGqGroup();
    const otherGqGroupGenerator: GqGroupGenerator = new GqGroupGenerator(otherGqGroup);

    const context_group_EL_pk_group_error: string = "The encryption group of the context must equal the encryption group of the election public key.";
    const context_group_pk_CCR_group_error: string =
      "The encryption group of the context must equal the encryption group of the choice return codes encryption public key.";
    const EL_pk_k_id_group_error: string = "The encryption group of the context must equal the order of the verification card secret key.";
    const s_id_length_error: string = "The size of the vector of selected actual voting options must be equal to the number of selectable voting options";

    test("a different group between context and election public key", function() {
      const differentGroupGqElements: GqElement[] = otherGqGroupGenerator.genRandomGqElements(2);
      const differentGroupKey: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(differentGroupGqElements);

      expect(() => runCreateVote({ electionPublicKey: differentGroupKey }))
        .toThrow(new Error(context_group_EL_pk_group_error));
    });

    test("a different group between context and choice return codes encryption public key", function() {
      const differentGroupGqElements: GqElement[] = otherGqGroupGenerator.genRandomGqElements(2);
      const differentGroupKey: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(differentGroupGqElements);

      expect(() => runCreateVote({ choiceReturnCodesEncryptionPublicKey: differentGroupKey }))
        .toThrow(new Error(context_group_pk_CCR_group_error));
    });

    test("a verification card secret key from a different group", function() {
      const otherZqGroup: ZqGroup = ZqGroup.sameOrderAs(otherGqGroup);
      const otherZqGroupGenerator: ZqGroupGenerator = new ZqGroupGenerator(otherZqGroup);
      const differentGroupZqElement: ZqElement = otherZqGroupGenerator.genRandomZqElementMember();

      expect(() => runCreateVote({ verificationCardSecretKey: differentGroupZqElement }))
        .toThrow(new Error(EL_pk_k_id_group_error));
    });

    test("no selections", function() {
      expect(() => runCreateVote({ selectedVotingOptions: getSelectedVotingOptions(actualVotingOptions, 0) }))
        .toThrow(new Error(s_id_length_error));
    });

    test("more than phi selections", function() {
      expect(() => runCreateVote({ selectedVotingOptions: getSelectedVotingOptions(actualVotingOptions, 3) }))
        .toThrow(new Error(s_id_length_error));
    });

    test("duplicate selections", function() {
      const selectionWithDuplicates: string[] = [actualVotingOptions[0], ...actualVotingOptions];

      expect(() => runCreateVote({ selectedVotingOptions: getSelectedVotingOptions(selectionWithDuplicates, 2) }))
        .toThrow(new Error("The voter cannot select the same option twice."));
    });

    test("more write-ins than election public key elements", function() {
      expect(() => runCreateVote({ selectedWriteIns: ["Eins Hans", "Zwei Jörg"] })).toThrow();
    });

  });
});

interface TestParameters {
  electionEventId?: string;
  verificationCardSetId?: string;
  verificationCardId?: string;
  selectedVotingOptions?: string[];
  selectedWriteIns?: string[];
  electionPublicKey?: ElGamalMultiRecipientPublicKey;
  choiceReturnCodesEncryptionPublicKey?: ElGamalMultiRecipientPublicKey;
  verificationCardSecretKey?: ZqElement;
}


