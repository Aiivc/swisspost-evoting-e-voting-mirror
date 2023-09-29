/*
 * (c) Copyright 2023 Swiss Post Ltd
 */

import { HashService } from "crypto-primitives-ts/lib/esm/hashing/hash_service";
import { Argon2Profile } from "crypto-primitives-ts/lib/esm/hashing/argon2_profile";
import { Argon2Service } from "crypto-primitives-ts/lib/esm/hashing/argon2_service";
import { Base64Service } from "crypto-primitives-ts/lib/esm/math/base64_service";
import { RandomService } from "crypto-primitives-ts/lib/esm/math/random_service";
import { cutToBitLength } from "crypto-primitives-ts/lib/esm/arrays";
import { deriveCredentialId } from "../../voter-authentication/derive-credential-id.algorithm";
import { ImmutableBigInteger } from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import { ImmutableUint8Array } from "crypto-primitives-ts/lib/esm/immutable_uint8Array";
import { checkArgument, checkNotNull } from "crypto-primitives-ts/lib/esm/validation/preconditions";
import { deriveBaseAuthenticationChallenge } from "../../voter-authentication/derive-base-authentication-challenge.algorithm";
import { CHARACTER_LENGTH_OF_START_VOTING_KEY } from "../../voter-authentication/constants";
import { integerToByteArray, stringToByteArray } from "crypto-primitives-ts/lib/esm/conversions";
import { AuthenticationChallenge, AuthenticationChallengeContext } from "./get-authentication-challenge.types";
import { validateBase32StringWithoutPadding, validateExtendedAuthenticationFactor, validateUUID } from "../../../services/format-validator";

const AUTHENTICATION_STEPS: string[] = ["authenticateVoter", "sendVote", "confirmVote"];
const TWO_POW_256: ImmutableBigInteger = ImmutableBigInteger.fromString("115792089237316195423570985008687907853269984665640564039457584007913129639936");

/**
 * Implements the GetAuthenticationChallenge algorithm described in the cryptographic protocol.
 *
 * @param {AuthenticationChallengeContext} context - the AuthenticationChallenge context.
 * @param {string} startVotingKey - svk_id, the start voting key.
 * @param {string} extendedAuthenticationFactor - EA_id, the extended authentication factor.
 *
 * @returns {AuthenticationChallenge} - the vote object.
 */
export async function getAuthenticationChallenge(
  context: AuthenticationChallengeContext,
  startVotingKey: string,
  extendedAuthenticationFactor: string
): Promise<AuthenticationChallenge> {
  checkNotNull(context);
  const ee: string = validateUUID(context.electionEventId);
  const authStep: string = checkNotNull(context.authenticationStep);
  checkArgument(AUTHENTICATION_STEPS.includes(authStep), "The authentication step must be one of the valid values.");
  const l_SVK: number = CHARACTER_LENGTH_OF_START_VOTING_KEY;
  const SVK_id: string = validateBase32StringWithoutPadding(startVotingKey, l_SVK);
  const EA_id: string = validateExtendedAuthenticationFactor(extendedAuthenticationFactor);

  const hashService: HashService = new HashService();
  const argon2Service: Argon2Service = new Argon2Service(Argon2Profile.LESS_MEMORY);
  const base64Service: Base64Service = new Base64Service();

  const credentialID_id: string = await deriveCredentialId(ee, SVK_id);
  const hAuth_id: string = await deriveBaseAuthenticationChallenge(ee, SVK_id, EA_id);
  const nonce: ImmutableBigInteger = new RandomService().genRandomInteger(TWO_POW_256);
  const TS: number = getTimestamp();
  const T: number = Math.floor(TS / 30);
  const salt_id: ImmutableUint8Array = cutToBitLength(hashService.recursiveHash(ee, credentialID_id, "dAuth", authStep, nonce), 128);
  // @ts-ignore
  const bhhAuth_id: ImmutableUint8Array = await argon2Service.getArgon2id(ImmutableUint8Array.from([...stringToByteArray(hAuth_id).value(), ...integerToByteArray(ImmutableBigInteger.fromNumber(T)).value()]), salt_id);
  const hhAuth_id: string = base64Service.base64Encode(bhhAuth_id.value());

  return {
    derivedVoterIdentifier: credentialID_id,
    derivedAuthenticationChallenge: hhAuth_id,
    authenticationNonce: nonce.toString(10)
  };
}

/**
 * Gets a time stamp of the current UNIX time in seconds.
 *
 * @return {number} - the number of seconds passed since 1 January 1970
 */
function getTimestamp(): number {
  return Math.floor(Date.now() / 1000);
}
