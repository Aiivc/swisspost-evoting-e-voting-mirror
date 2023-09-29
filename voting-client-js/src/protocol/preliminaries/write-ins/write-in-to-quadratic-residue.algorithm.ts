/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GqElement } from "crypto-primitives-ts/lib/esm/math/gq_element";
import { ZqElement } from "crypto-primitives-ts/lib/esm/math/zq_element";
import { WRITE_IN_ALPHABET } from "./write-in-alphabet";
import { ImmutableBigInteger } from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import { checkArgument, checkNotNull } from "crypto-primitives-ts/lib/esm/validation/preconditions";
import { checkExpLength, writeInToInteger } from "./write-in-to-integer.algorithm";
import { WriteInToQuadraticResidueContext } from "./write-ins.types";

/**
 * Implements the WriteInToQuadraticResidue algorithm described in the cryptographic protocol.
 * Maps a character string to a value ∈ Gq.
 *
 * @param {WriteInToQuadraticResidueContext} context - the WriteInToQuadraticResidue context.
 * @param {string} characterString - s, the character string to map.
 * @returns {GqElement} - y, the mapped value.
 */
export function writeInToQuadraticResidue(
  context: WriteInToQuadraticResidueContext,
  characterString: string
): GqElement {
  checkNotNull(context);
  const encryptionGroup: GqGroup = checkNotNull(context.encryptionGroup);
  const s: string = checkNotNull(characterString);

  const a: ImmutableBigInteger = ImmutableBigInteger.fromNumber(WRITE_IN_ALPHABET.length);
  const s_length: ImmutableBigInteger = ImmutableBigInteger.fromNumber(s.length);

  // Require.
  checkArgument(checkExpLength(a, s_length, encryptionGroup),
    "The exponential form of a to s_length must be smaller than q.");
  checkArgument(s_length.intValue() > 0, "The character string length must be greater than 0.");
  checkArgument(s.charAt(0) !== WRITE_IN_ALPHABET[0], "The character string must not start with rank 0 character.");

  // Operation.
  const x: ZqElement = writeInToInteger({ encryptionGroup: encryptionGroup }, s);

  return GqElement.fromSquareRoot(x.value, encryptionGroup);
}
