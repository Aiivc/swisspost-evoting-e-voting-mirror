/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {VotingOptionType} from "../../../../domain/election/voting-option.type";
import {PrimesMappingTable} from "../../../../domain/election/primes-mapping-table";
import {PrimesMappingTableEntry} from "../../../../domain/election/primes-mapping-table-entry";

/**
 * Implements the GetBlankCorrectnessInformation algorithm.
 *
 * @param {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table of size n. Must be non-null.
 *
 * @returns {string[]} -  the list of correctness information corresponding to the blank voting options.
 */
export function getBlankCorrectnessInformation(primesMappingTable: PrimesMappingTable): string[] {
	checkNotNull(primesMappingTable);

	// Input
	const pTable: GroupVector<PrimesMappingTableEntry, GqGroup> = primesMappingTable.pTable;

	// Operation
	return pTable.elements
		.filter(entry => entry.semanticInformation.startsWith(VotingOptionType.BLANK))
		.map(entry => entry.correctnessInformation);
}

