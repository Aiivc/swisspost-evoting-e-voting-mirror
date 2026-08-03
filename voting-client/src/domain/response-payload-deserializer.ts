/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {GqElement} from "crypto-primitives-ts/lib/esm/math/gq_element";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {Base64Service} from "crypto-primitives-ts/lib/esm/math/base64_service";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {byteArrayToInteger} from "crypto-primitives-ts/lib/esm/conversions";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ImmutableUint8Array} from "crypto-primitives-ts/lib/esm/immutable_uint8Array";
import {EncryptionParameters} from "./authenticate-voter.types";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";
import {NumberOfSelectionsVector} from "./election/number-of-selections-vector";
import {PresentationGroupsVector} from "./election/presentation-groups-vector";
import {AbstentionGroupsVector} from "./election/abstention-groups-vector";

const base64Service: Base64Service = new Base64Service();

/**
 * Deserializes an {@link ImmutableBigInteger}.
 *
 * @param {string} element - the element to deserialize. Must be not null.
 *
 * @returns {ImmutableBigInteger} the deserialized {ImmutableBigInteger}.
 */
export function deserializeImmutableBigInteger(element: string): ImmutableBigInteger {
	checkNotNull(element);

	return byteArrayToInteger(ImmutableUint8Array.from(base64Service.base64Decode(element)));
}

/**
 * Deserializes a {@link GqGroup}.
 *
 * @param {EncryptionParameters} encryptionParameters - the encryption parameters to deserialize. Must be not null.
 *
 * @returns {GqGroup} the deserialized GqGroup.
 */
export function deserializeGqGroup(encryptionParameters: EncryptionParameters): GqGroup {
	checkNotNull(encryptionParameters);
	const p: ImmutableBigInteger = deserializeImmutableBigInteger(encryptionParameters.p);
	const q: ImmutableBigInteger = deserializeImmutableBigInteger(encryptionParameters.q);
	const g: ImmutableBigInteger = deserializeImmutableBigInteger(encryptionParameters.g);
	return new GqGroup(p, q, g);
}

/**
 * Deserializes a {@link GqElement}.
 *
 * @param {string} element - the element to deserialize. Must be not null.
 * @param {GqGroup} gqGroup - the GqGroup. Must be not null.
 *
 * @returns {GqElement} the deserialized {GqElement}.
 */
export function deserializeGqElement(element: string, gqGroup: GqGroup): GqElement {
	checkNotNull(element);
	checkNotNull(gqGroup);
	return GqElement.fromValue(deserializeImmutableBigInteger(element), gqGroup);
}

/**
 * Deserializes an {@link ElGamalMultiRecipientPublicKey}.
 *
 * @param {string[]} element - the element to deserialize. Must be not null.
 * @param {GqGroup} gqGroup - the GqGroup. Must be not null.
 *
 * @returns {ElGamalMultiRecipientPublicKey} the deserialized {ElGamalMultiRecipientPublicKey}.
 */
export function deserializeElGamalMultiRecipientPublicKey(element: string[], gqGroup: GqGroup): ElGamalMultiRecipientPublicKey {
	checkNotNull(element);
	checkNotNull(gqGroup);
	return new ElGamalMultiRecipientPublicKey(element.map(gqElement => deserializeGqElement(gqElement, gqGroup)));
}

/**
 * Deserializes a {@link NumberOfSelectionsVector}.
 * @param {number[]} vector - the vector to deserialize. Must be not null.
 *
 * @returns {NumberOfSelectionsVector} the deserialized {NumberOfSelectionsVector}.
 */
export function deserializeNumberOfSelectionsVector(vector: number[]): NumberOfSelectionsVector {
	checkNotNull(vector);
	return new NumberOfSelectionsVector(ImmutableArray.of(...vector));
}

/**
 * Deserializes a {@link PresentationGroupsVector}.
 * @param {number[]} vector - the vector to deserialize. Must be not null.
 *
 * @returns {PresentationGroupsVector} the deserialized {PresentationGroupsVector}.
 */
export function deserializePresentationGroupsVector(vector: number[]): PresentationGroupsVector {
	checkNotNull(vector);
	return new PresentationGroupsVector(ImmutableArray.of(...vector));
}

/**
 * Deserializes a {@link ZqElement}.
 *
 * @param {string} element - the element to deserialize. Must be not null.
 * @param {ZqGroup} zqGroup - the GqGroup. Must be not null.
 *
 * @returns {GqElement} the deserialized {GqElement}.
 */
export function deserializeZqElement(element: string, zqGroup: ZqGroup): ZqElement {
	checkNotNull(element);
	checkNotNull(zqGroup);
	return ZqElement.create(deserializeImmutableBigInteger(element), zqGroup);
}

/**
 * Deserializes an {@link AbstentionGroupsVector}.
 * @param {string[]} vector - the vector to deserialize. Must be not null.
 *
 * @returns {AbstentionGroupsVector} the deserialized {AbstentionGroupsVector}.
 */
export function deserializeAbstentionGroupsVector(vector: string[]): AbstentionGroupsVector {
	checkNotNull(vector);
	const Z_2: ZqGroup = new ZqGroup(ImmutableBigInteger.TWO)
	const zqElements = vector.map(zqElement => deserializeZqElement(zqElement, Z_2));
	return new AbstentionGroupsVector(GroupVector.from(zqElements));
}
