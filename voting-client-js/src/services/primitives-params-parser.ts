/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { PrimeGqElement } from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import { PrimitivesParams } from "./primitives-params.types";
import { PrimesMappingTableEntry } from "../model/primes-mapping-table-entry";
import { validateActualVotingOptions } from "./format-validator";
import { deserializeElGamalMultiRecipientPublicKey, deserializeGqGroup } from "./primitives-deserializer";
import { ParsedVerificationCard, PrimesMappingTableRaw, VotingClientPublicKeys } from "../protocol/voting-phase/authenticate-voter/authenticate-voter.types";
import { PrimesMappingTable } from "../model/primes-mapping-table";

/**
 * Computes and deserializes the primitives parameters from an {@link AuthenticateVoterResponsePayload}.
 *
 * @param {VotingClientPublicKeys} votingClientPublicKeys - the voting client public keys.
 * @param {ParsedVerificationCard} parsedVerificationCard - the verification card values.
 * @param {PrimesMappingTableRaw} primesMappingTableRaw - the raw primes mapping table.
 *
 * @returns {PrimitivesParams}, the primitives params object.
 */
export function parsePrimitivesParams(votingClientPublicKeys: VotingClientPublicKeys, parsedVerificationCard: ParsedVerificationCard, primesMappingTableRaw: PrimesMappingTableRaw): PrimitivesParams {

  // Encryption group, we assume the signature has been checked and verified
  const encryptionParameters = deserializeGqGroup(votingClientPublicKeys.encryptionParameters);

  // Election public key
  const electionPublicKey = deserializeElGamalMultiRecipientPublicKey(
    votingClientPublicKeys.electionPublicKey,
    encryptionParameters
  );

  // Choice return codes encryption public key
  const choiceReturnCodesEncryptionPublicKey = deserializeElGamalMultiRecipientPublicKey(
    votingClientPublicKeys.choiceReturnCodesEncryptionPublicKey,
    encryptionParameters
  );

  // Primes Mapping Table
  const primesMappingTableEntries = primesMappingTableRaw.pTable.map(entry => new PrimesMappingTableEntry(
    entry.actualVotingOption,
    PrimeGqElement.fromValue(entry.encodedVotingOption, encryptionParameters),
    entry.semanticInformation,
    entry.correctnessInformation
  ));
  const primesMappingTable: PrimesMappingTable = new PrimesMappingTable(GroupVector.from(primesMappingTableEntries));

  // Encoded voting options
  const encodedVotingOptionsList = parsedVerificationCard.encodedVotingOptions
    .map(encodedVotingOptionString => {
      const encodedVotingOption = parseInt(encodedVotingOptionString, 10);
      return PrimeGqElement.fromValue(encodedVotingOption, encryptionParameters);
    });
  const encodedVotingOptions: GroupVector<PrimeGqElement, GqGroup> = GroupVector.from(encodedVotingOptionsList);

  // Actual voting options
  validateActualVotingOptions(parsedVerificationCard.actualVotingOptions);

  return {
    electionPublicKey: electionPublicKey,
    choiceReturnCodesEncryptionPublicKey: choiceReturnCodesEncryptionPublicKey,
    encryptionGroup: encryptionParameters,
    encodedVotingOptions: encodedVotingOptions,
    actualVotingOptions: parsedVerificationCard.actualVotingOptions,
    semanticInformation: parsedVerificationCard.semanticInformation,
    correctnessInformationSelections: parsedVerificationCard.ciSelections,
    correctnessInformationVotingOptions: parsedVerificationCard.ciVotingOptions,
    totalNumberOfWriteIns: parsedVerificationCard.totalNumberOfWriteIns,
    primesMappingTable: primesMappingTable
  };
}