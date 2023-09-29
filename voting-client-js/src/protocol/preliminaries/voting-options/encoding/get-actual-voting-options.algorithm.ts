/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { PrimeGqElement } from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import { PrimesMappingTable } from "../../../../model/primes-mapping-table";
import { PrimesMappingTableEntry } from "../../../../model/primes-mapping-table-entry";
import { checkArgument, checkNotNull } from "crypto-primitives-ts/lib/esm/validation/preconditions";

/**
 * Implements the GetActualVotingOptions algorithm.
 *
 * @param {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table of size n. Must be non-null. {@link PrimesMappingTableEntry}
 * constructor validate the actual voting option.
 * @param {string[]} encodedVotingOptions - the list of encoded voting options. Must be non-null and a subset of the pTable's actual voting options.
 * All encoded voting options must be distinct.
 *
 * @returns {string[]} - the list of actual voting options.
 */
export function getActualVotingOptions(primesMappingTable: PrimesMappingTable, encodedVotingOptions: GroupVector<PrimeGqElement, GqGroup>): string[] {
  checkNotNull(primesMappingTable);
  checkNotNull(encodedVotingOptions);

  // Input
  const pTable: GroupVector<PrimesMappingTableEntry, GqGroup> = primesMappingTable.pTable;
  const p_tilde_prime_vector: GroupVector<PrimeGqElement, GqGroup> = encodedVotingOptions;

  const m_prime: number = p_tilde_prime_vector.size;
  const n: number = pTable.size;

  // Require
  checkArgument(0 <= m_prime, `The size of the encoded voting options must be greater than or equal to zero. [m_prime: ${m_prime}]`);
  checkArgument(1 <= n, `The size of the primes mapping table must be greater than or equal to one. [n: ${n}]`);
  const pTable_p_tilde_vector: PrimeGqElement[] = pTable.elements.map(entry => entry.encodedVotingOption);
  checkArgument(p_tilde_prime_vector.elements.every(p_i_tilde_prime => pTable_p_tilde_vector.some(p_i_tilde => p_i_tilde.value.equals(p_i_tilde_prime.value))),
    "The primes mapping table's encoded voting options must contain all the encoded voting options.");
  checkArgument(new Set(p_tilde_prime_vector.elements).size === m_prime, "All encoded voting options must be distinct.");

  // Operation
  if (m_prime === 0) {
    // m <- n
    return pTable.elements.map(entry => entry.actualVotingOption);
  } else {
    // m <- m'
    return p_tilde_prime_vector.elements
      .map(encodedVotingOption => primesMappingTable.getPrimesMappingTableEntry(encodedVotingOption))
      .map(primesMappingTableEntry => primesMappingTableEntry.actualVotingOption);
  }
}

