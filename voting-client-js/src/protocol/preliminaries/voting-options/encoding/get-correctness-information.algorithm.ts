/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { PrimesMappingTable } from "../../../../model/primes-mapping-table";
import { PrimesMappingTableEntry } from "../../../../model/primes-mapping-table-entry";
import { validateActualVotingOption } from "../../../../services/format-validator";
import { checkArgument, checkNotNull } from "crypto-primitives-ts/lib/esm/validation/preconditions";

/**
 * Implements the GetCorrectnessInformation algorithm.
 *
 * @param {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table of size n. Must be non-null. {@link PrimesMappingTableEntry}
 * constructor validate the actual voting option.
 * @param {string[]} actualVotingOptions - the list of actual voting options. Must be non-null and a subset of the pTable's actual voting options.
 * All actual voting options must be distinct and valid xs:token.
 *
 * @returns {string[]} - the list of correctness information.
 */
export function getCorrectnessInformation(primesMappingTable: PrimesMappingTable, actualVotingOptions: string[]): string[] {
  checkNotNull(primesMappingTable);
  checkNotNull(actualVotingOptions);

  // Input
  const pTable: GroupVector<PrimesMappingTableEntry, GqGroup> = primesMappingTable.pTable;
  const v_prime_vector: string[] = [...actualVotingOptions];
  v_prime_vector.forEach(v => validateActualVotingOption(v));

  const m_prime: number = v_prime_vector.length;
  const n: number = pTable.size;

  // Require
  checkArgument(0 <= m_prime, `The size of the actual voting options must be greater than or equal to zero. [m_prime: ${m_prime}]`);
  checkArgument(1 <= n, `The size of the primes mapping table must be greater than or equal to one. [n: ${n}]`);
  const pTable_v_vector: string[] = pTable.elements.map(entry => entry.actualVotingOption);
  checkArgument(v_prime_vector.every(elem => pTable_v_vector.includes(elem)), "The primes mapping table's actual voting options must contain all the actual voting options.");
  checkArgument(new Set(v_prime_vector).size === m_prime, "All actual voting options must be distinct.");

  // Operation
  if (m_prime === 0) {
    // m <- n
    return pTable.elements.map(entry => entry.correctnessInformation);
  } else {
    // m <- m'
    return v_prime_vector
      .map(actualVotingOption => primesMappingTable.getPrimesMappingTableEntry(actualVotingOption))
      .map(pTableEntry => pTableEntry.correctnessInformation);
  }
}

