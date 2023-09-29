/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { checkNotNull } from "crypto-primitives-ts/lib/esm/validation/preconditions";
import { PrimesMappingTable } from "../../../../model/primes-mapping-table";
import { PrimesMappingTableEntry } from "../../../../model/primes-mapping-table-entry";

/**
 * Implements the GetSemanticInformation algorithm.
 *
 * @param {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table of size n. Must be non-null. {@link PrimesMappingTableEntry}
 * constructor validate the actual voting option.
 *
 * @returns {string[]} - the list of semantic information.
 */
export function getSemanticInformation(primesMappingTable: PrimesMappingTable): string[] {
  checkNotNull(primesMappingTable);

  // Input
  const pTable: GroupVector<PrimesMappingTableEntry, GqGroup> = primesMappingTable.pTable;

  // Operation
  return pTable.elements.map(entry => entry.semanticInformation);
}

