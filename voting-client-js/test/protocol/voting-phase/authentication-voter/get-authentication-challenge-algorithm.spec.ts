/*
 * (c) Copyright 2023 Swiss Post Ltd
 */


import { NullPointerError } from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import { IllegalArgumentError } from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import { FailedValidationError } from "../../../../src/services/failed-validation-error";
import { getAuthenticationChallenge } from "../../../../src/protocol/voting-phase/authenticate-voter/get-authentication-challenge.algorithm";

import getAuthenticationChallengeJson from "./get-authentication-challenge.json";

describe("Get authentication challenge", function(): void {

  const electionEventId: string = "34caee78ed3d4cf981ca06b659f558eb";
  const authenticationStep: string = "authenticateVoter";
  const startVotingKey: string = "4d65ej2adb4ia6ghhzb52kg6";
  const extendedAuthenticationFactor: string = "01061944";
  const credentialId: string = "9660D63A4AB22ECCEF143D213BAF3EF2";

  describe("should return expected credential id when given valid input", function(): void {

    test("long extended authentication factor", async function(): Promise<void> {
      getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: authenticationStep
        },
        startVotingKey,
        extendedAuthenticationFactor
      ).then(authenticationChallenge => expect(credentialId).toBe(authenticationChallenge.derivedVoterIdentifier)
      );
    }, 30000);

    test("short extended authentication factor", async function(): Promise<void> {
      getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: authenticationStep
        },
        startVotingKey,
        extendedAuthenticationFactor.substring(4)
      ).then(authenticationChallenge => expect(credentialId).toBe(authenticationChallenge.derivedVoterIdentifier)
      );
    }, 30000);

  });

  describe("should throw an Error when given null arguments", function(): void {

    test("election event id", async function(): Promise<void> {
      await expect(getAuthenticationChallenge(
        {
          electionEventId: null,
          authenticationStep: authenticationStep
        },
        startVotingKey,
        extendedAuthenticationFactor)).rejects.toThrow(new NullPointerError());
    }, 30000);

    test("authentication step", async function(): Promise<void> {
      await expect(getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: null
        },
        startVotingKey,
        extendedAuthenticationFactor)).rejects.toThrow(new NullPointerError());
    }, 30000);

    test("start voting key", async function(): Promise<void> {
      await expect(getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: authenticationStep
        },
        null,
        extendedAuthenticationFactor)).rejects.toThrow(new NullPointerError());
    }, 30000);

    test("extended authentication factor", async function(): Promise<void> {
      await expect(getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: authenticationStep
        },
        startVotingKey,
        null)).rejects.toThrow(new NullPointerError());
    }, 30000);

  });

  test("should throw an Error when given invalid authentication step ", async function(): Promise<void> {
    await expect(getAuthenticationChallenge(
      {
        electionEventId: electionEventId,
        authenticationStep: "invalidAuthStep"
      },
      startVotingKey,
      extendedAuthenticationFactor
    )).rejects.toThrow(new IllegalArgumentError("The authentication step must be one of the valid values."));
  }, 30000);

  test("should throw an Error when given non UUID election event id", async function(): Promise<void> {
    const nonUuidElectionEventId: string = "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!";
    const expectedErrorMessage: string = `The given string does not comply with the required format. [string: ${nonUuidElectionEventId}, format: ^[a-fA-F0-9]{32}$].`;

    await expect(getAuthenticationChallenge(
      {
        electionEventId: nonUuidElectionEventId,
        authenticationStep: authenticationStep
      },
      startVotingKey,
      extendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
  }, 30000);

  test("should throw an Error when given non Base32 start voting key", async function(): Promise<void> {
    const nonBase32StartVotingKey: string = "111111111111111111111111";
    const expectedErrorMessage: string = `The given string does not comply with the required format. [string: ${nonBase32StartVotingKey}, format: ^[a-z2-7]{24}$].`;

    await expect(getAuthenticationChallenge(
      {
        electionEventId: electionEventId,
        authenticationStep: authenticationStep
      },
      nonBase32StartVotingKey,
      extendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
  }, 30000);

  describe("should throw an Error when given non compliant extended authentication factor", function(): void {

    test("non digit", async function(): Promise<void> {
      const nonCompliantExtendedAuthenticationFactor: string = "a106";
      const expectedErrorMessage: string = "The given string does not comply with the required format. [string: a106, format: ^(\\d{4})(\\d{4})?$].";

      await expect(getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: authenticationStep
        },
        startVotingKey,
        nonCompliantExtendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
    }, 30000);

    test("incorrect size", async function(): Promise<void> {
      const nonCompliantExtendedAuthenticationFactor: string = "010644";
      const expectedErrorMessage: string = "The given string does not comply with the required format. [string: 010644, format: ^(\\d{4})(\\d{4})?$].";

      await expect(getAuthenticationChallenge(
        {
          electionEventId: electionEventId,
          authenticationStep: authenticationStep
        },
        startVotingKey,
        nonCompliantExtendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
    }, 30000);

  });

  describe("with specific values should give expected output", function(): void {

    const parameters = JSON.parse(JSON.stringify(getAuthenticationChallengeJson));

    parameters.forEach((x) => {
      const electionEventId = x.context.ee;
      const authenticationStep = x.context.authStep;
      const startVotingKey = x.input.SVK_id;
      const extendedAuthenticationFactor = x.input.EA_id;

      const derivedVoterIdentifier = x.output.credentialID_id;

      test(x.description, async function(): Promise<void> {
        getAuthenticationChallenge(
          {
            electionEventId: electionEventId,
            authenticationStep: authenticationStep
          },
          startVotingKey,
          extendedAuthenticationFactor).then(authenticationChallenge => {
          expect(derivedVoterIdentifier).toEqual(authenticationChallenge.derivedVoterIdentifier);
        });
      });
    });

  });
});
