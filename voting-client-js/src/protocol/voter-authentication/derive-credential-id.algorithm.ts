/*
 * (c) Copyright 2023 Swiss Post Ltd
 */

import { HashService } from "crypto-primitives-ts/lib/esm/hashing/hash_service";
import { Base16Service } from "crypto-primitives-ts/lib/esm/math/base16_service";
import { Argon2Profile } from "crypto-primitives-ts/lib/esm/hashing/argon2_profile";
import { Argon2Service } from "crypto-primitives-ts/lib/esm/hashing/argon2_service";
import { cutToBitLength } from "crypto-primitives-ts/lib/esm/arrays";
import { stringToByteArray } from "crypto-primitives-ts/lib/esm/conversions";
import { ImmutableUint8Array } from "crypto-primitives-ts/lib/esm/immutable_uint8Array";
import { CHARACTER_LENGTH_OF_START_VOTING_KEY } from "./constants";
import { validateBase32StringWithoutPadding, validateUUID } from "../../services/format-validator";

/**
 * Derives a voter's identifier credentialId from the Start Voting Key SVK_id.
 *
 * @param {string} electionEventId - ee, the election event id.
 * @param {string} startVotingKey - SVK_id, the start voting key.
 *
 * @return {Promise<string>} - credentialID_id, the derived credentialID_id.
 */
export async function deriveCredentialId(
	electionEventId: string,
	startVotingKey: string
): Promise<string> {
	const l_SVK: number = CHARACTER_LENGTH_OF_START_VOTING_KEY;
	const SVK_id: string = validateBase32StringWithoutPadding(startVotingKey, l_SVK);
	const ee: string = validateUUID(electionEventId);

	const hashService: HashService = new HashService();
	const base16Service: Base16Service = new Base16Service();
	const argon2Service: Argon2Service = new Argon2Service(Argon2Profile.LESS_MEMORY);

	const securityLevel: number = 128;
	const salt: ImmutableUint8Array = cutToBitLength(hashService.recursiveHash(ee, "credentialId"), securityLevel);

	const bCredentialID_id: ImmutableUint8Array = await argon2Service.getArgon2id(stringToByteArray(SVK_id), salt);

	return base16Service.base16Encode(cutToBitLength(bCredentialID_id, securityLevel).value());
}
