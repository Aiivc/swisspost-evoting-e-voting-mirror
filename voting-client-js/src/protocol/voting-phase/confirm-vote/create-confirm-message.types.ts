/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";

/**
 * @property {GqGroup} encryptionGroup - the encryption parameters p, q and g.
 * @property {string} electionEventId - ee, the election event id.
 * @property {number} characterLengthOfTheBallotCastingKey - l_BCK, the length of the Ballot Casting Key.
 */
export interface CreateConfirmMessageContext {
  encryptionGroup: GqGroup;
  electionEventId: string;
  characterLengthOfTheBallotCastingKey: number
}