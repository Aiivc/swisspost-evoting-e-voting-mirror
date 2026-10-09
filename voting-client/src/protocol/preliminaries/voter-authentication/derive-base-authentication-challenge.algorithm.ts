/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { HashService } from 'crypto-primitives-ts/lib/esm/hashing/hash_service';
import { Argon2Profile } from 'crypto-primitives-ts/lib/esm/hashing/argon2_profile';
import { Argon2Service } from 'crypto-primitives-ts/lib/esm/hashing/argon2_service';
import { Base64Service } from 'crypto-primitives-ts/lib/esm/math/base64_service';
import { cutToBitLength } from 'crypto-primitives-ts/lib/esm/arrays';
import { stringToByteArray } from 'crypto-primitives-ts/lib/esm/conversions';
import { ImmutableUint8Array } from 'crypto-primitives-ts/lib/esm/immutable_uint8Array';
import { validateSVK } from '../../../domain/validations/start-voting-key-validation';
import { validateUUID } from '../../../domain/validations/validations';
import { DeriveBaseAuthenticationChallengeContext } from './derive-base-authentication-challenge.types';
import { checkNotNull } from 'crypto-primitives-ts/lib/esm/validation/preconditions';
import { ExtendedAuthenticationFactor } from '../../../domain/extended-authentication-factor';
import { RandomService } from 'crypto-primitives-ts/lib/esm/math/random_service';
import { SessionService } from '../../../session.service';

/**
 * Derives the base authentication challenge for the given election event from the given start voting key and extended authentication factor.
 *
 * The output depends only on the election event id, the start voting key and the extended authentication factor, and its computation costs one
 * Argon2id computation. It is therefore cached in the session and returned again when all three inputs match, so that the authentication steps of a
 * session derive it only once. The cache is dropped on {@link SessionService.clean}.
 *
 * @param {DeriveBaseAuthenticationChallengeContext} context - the DeriveBaseAuthenticationChallenge context.
 * @param {string} startVotingKey - SVK<sub>id</sub>, a start voting key. Must be a valid Base32 string without padding of length l<sub>SVK</sub>.
 * @param {ExtendedAuthenticationFactor} extendedAuthenticationFactor - EA<sub>id</sub>, an extended authentication factor. Must be non-null.
 *
 * @return {Promise<string>} hAuth<sub>id</sub> the base authentication challenge as a string.
 *
 * @throws NullPointerError if any of the inputs is null.
 * @throws FailedValidationError if
 * <ul>
 *     <li>the election event id is not a valid UUID</li>
 *     <li>the start voting key is not a valid Base32 string</li>
 * </ul>
 * @throws IllegalArgumentError if the start voting key is not of size l<sub>SVK</sub>.
 * </ul>
 */
export async function deriveBaseAuthenticationChallenge(
    context: DeriveBaseAuthenticationChallengeContext,
    startVotingKey: string,
    extendedAuthenticationFactor: ExtendedAuthenticationFactor,
): Promise<string> {
    // Context.
    checkNotNull(context);
    const ee: string = validateUUID(context.electionEventId);

    // Input.
    const SVK_id: string = validateSVK(startVotingKey);
    const EA_id: ExtendedAuthenticationFactor = checkNotNull(extendedAuthenticationFactor);

    const sessionService: SessionService = SessionService.getInstance();
    const cached = sessionService.cachedBaseAuthenticationChallenge();
    if (
        cached?.electionEventId === ee &&
        cached?.startVotingKey === SVK_id &&
        cached?.extendedAuthenticationFactor.value === EA_id.value &&
        cached?.extendedAuthenticationFactor.type.equals(EA_id.type)
    ) {
        return cached.baseAuthenticationChallenge;
    }

    const hashService: HashService = new HashService();
    const randomService: RandomService = new RandomService();
    const argon2Service: Argon2Service = new Argon2Service(
        randomService,
        Argon2Profile.LESS_MEMORY,
    );
    const base64Service: Base64Service = new Base64Service();

    // Operation.
    const salt_auth: ImmutableUint8Array = cutToBitLength(
        hashService.recursiveHash(ee, 'hAuth'),
        128,
    );

    const k: number[] = [
        ...stringToByteArray(EA_id.value).value(),
        ...stringToByteArray('Auth').value(),
        ...stringToByteArray(SVK_id).value(),
    ];
    const bhAuth_id: ImmutableUint8Array = await argon2Service.getArgon2id(
        ImmutableUint8Array.from(k),
        salt_auth,
    );

    // Output.
    const hAuth_id: string = base64Service.base64Encode(bhAuth_id.value());

    sessionService.cachedBaseAuthenticationChallenge({
        electionEventId: ee,
        startVotingKey: SVK_id,
        extendedAuthenticationFactor: EA_id,
        baseAuthenticationChallenge: hAuth_id,
    });

    return hAuth_id;
}
