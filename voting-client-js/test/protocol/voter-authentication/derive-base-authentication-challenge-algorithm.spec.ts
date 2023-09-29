/*
 * (c) Copyright 2023 Swiss Post Ltd
 */

import { NullPointerError } from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import { FailedValidationError } from "../../../src/services/failed-validation-error";
import { deriveBaseAuthenticationChallenge } from "../../../src/protocol/voter-authentication/derive-base-authentication-challenge.algorithm";

describe("Derive base authentication challenge", function(): void {

  const electionEventId: string = "34caee78ed3d4cf981ca06b659f558eb";
  const startVotingKey: string = "4d65ej2adb4ia6ghhzb52kg6";
  const extendedAuthenticationFactor: string = "01061944";
  const challenge: string = "dSkssGP8FYAhcBsPwGTgQ6y4AIiJwI8mvZ5yAqS8lW0=";

  test("should return expected challenge", async function(): Promise<void> {
    deriveBaseAuthenticationChallenge(
      electionEventId,
      startVotingKey,
      extendedAuthenticationFactor).then(actualChallenge => expect(challenge).toBe(actualChallenge));
  }, 30000);

  describe("should throw an Error when given null arguments", function(): void {

    test("election event id", async function(): Promise<void> {
      await expect(deriveBaseAuthenticationChallenge(
        null,
        startVotingKey,
        extendedAuthenticationFactor)).rejects.toEqual(new NullPointerError());
    }, 30000);

    test("start voting key", async function(): Promise<void> {
      await expect(deriveBaseAuthenticationChallenge(
        electionEventId,
        null,
        extendedAuthenticationFactor)).rejects.toThrow(new NullPointerError());
    }, 30000);

    test("extended authentication factor", async function(): Promise<void> {
      await expect(deriveBaseAuthenticationChallenge(
        electionEventId,
        startVotingKey,
        null)).rejects.toThrow(new NullPointerError());
    }, 30000);

  });

  test("should throw an Error when given non UUID election event id", async function(): Promise<void> {
    const nonUuidElectionEventId: string = "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!";
    const expectedErrorMessage: string = `The given string does not comply with the required format. [string: ${nonUuidElectionEventId}, format: ^[a-fA-F0-9]{32}$].`;

    await expect(deriveBaseAuthenticationChallenge(
      nonUuidElectionEventId,
      startVotingKey,
      extendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
  }, 30000);

  test("should throw an Error when given non Base32 start voting key", async function(): Promise<void> {
    const nonBase32StartVotingKey: string = "111111111111111111111111";
    const expectedErrorMessage: string = `The given string does not comply with the required format. [string: ${nonBase32StartVotingKey}, format: ^[a-z2-7]{24}$].`;

    await expect(deriveBaseAuthenticationChallenge(
      electionEventId,
      nonBase32StartVotingKey,
      extendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
  }, 30000);

  describe("should throw an Error when given non compliant extended authentication factor", function(): void {

    test("non digit", async function(): Promise<void> {
      const nonCompliantExtendedAuthenticationFactor: string = "a106";
      const expectedErrorMessage: string = "The given string does not comply with the required format. [string: a106, format: ^(\\d{4})(\\d{4})?$].";

      await expect(deriveBaseAuthenticationChallenge(
        electionEventId,
        startVotingKey,
        nonCompliantExtendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
    }, 30000);

    test("incorrect size", async function(): Promise<void> {
      const nonCompliantExtendedAuthenticationFactor: string = "010644";
      const expectedErrorMessage: string = "The given string does not comply with the required format. [string: 010644, format: ^(\\d{4})(\\d{4})?$].";

      await expect(deriveBaseAuthenticationChallenge(
        electionEventId,
        startVotingKey,
        nonCompliantExtendedAuthenticationFactor)).rejects.toThrow(new FailedValidationError(expectedErrorMessage));
    }, 30000);
  });

});
