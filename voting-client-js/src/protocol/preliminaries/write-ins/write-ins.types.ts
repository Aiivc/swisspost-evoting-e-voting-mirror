/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";

/**
 * @property {GqGroup} encryptionGroup - the encryption parameters p, q and g.
 */
export interface EncodeWriteInsContext {
  encryptionGroup: GqGroup;
}

/**
 * @property {GqGroup} encryptionGroup - the encryption parameters context.
 */
export interface WriteInToQuadraticResidueContext {
  encryptionGroup: GqGroup;
}

/**
 * @property {GqGroup} encryptionGroup - the encryption parameters p, q and g.
 */
export interface WriteInToIntegerContext {
  encryptionGroup: GqGroup;
}
