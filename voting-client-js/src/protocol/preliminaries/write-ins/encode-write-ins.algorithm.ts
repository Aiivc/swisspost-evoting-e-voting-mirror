/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GqElement } from "crypto-primitives-ts/lib/esm/math/gq_element";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { ImmutableBigInteger } from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import { EncodeWriteInsContext } from "./write-ins.types";
import { writeInToQuadraticResidue } from "./write-in-to-quadratic-residue.algorithm";
import { checkArgument, checkNotNull } from "crypto-primitives-ts/lib/esm/validation/preconditions";

/**
 * Implements the EncodeWriteIns algorithm described in the cryptographic protocol.
 * Provides a vector of values ∈ Gq for all allowed write-ins positions.
 *
 * @param {EncodeWriteInsContext} context - the EncodeWriteIns context.
 * @param {string[]} selectedWriteIns - s_hat, the vector of selected write-ins.
 * @param {number} numberOfAllowedWriteInsPlusOne - delta_hat
 * @returns {GqElement} - y, the mapped value.
 */
export function EncodeWriteIns(
  context: EncodeWriteInsContext,
  selectedWriteIns: string[],
  numberOfAllowedWriteInsPlusOne: number
): GroupVector<GqElement, GqGroup> {
  const s_hat: string[] = checkNotNull(selectedWriteIns);
  const k = s_hat.length;
  const delta_hat: number = checkNotNull(numberOfAllowedWriteInsPlusOne);
  checkArgument(0 <= k && k <= delta_hat - 1);

  let w_i: GqElement[] = [];
  for (let i: number = 0; i < k; i++){
    w_i[i] = writeInToQuadraticResidue({ encryptionGroup: context.encryptionGroup }, s_hat[i]);
  }

  const writeInDummyValue: GqElement = GqElement.fromValue(ImmutableBigInteger.ONE, context.encryptionGroup);
  for (let i: number = k; i < delta_hat - 1; i++){
    w_i[i] = writeInDummyValue;
  }

  return GroupVector.of(...w_i);
}
