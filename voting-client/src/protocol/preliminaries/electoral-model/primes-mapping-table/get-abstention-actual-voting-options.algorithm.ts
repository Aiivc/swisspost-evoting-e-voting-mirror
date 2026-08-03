/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {PrimesMappingTable} from "../../../../domain/election/primes-mapping-table";
import {PrimesMappingTableEntry} from "../../../../domain/election/primes-mapping-table-entry";
import {getPresentationGroup} from "./get-presentation-group.algorithm";

/**
 * Implements the GetAbstentionActualVotingOptions algorithm.
 *
 * @param {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table of size n. Must be non-null.
 * @param {number} presentationGroup - pg, the presentation group. Must be positive.
 *
 * @returns {ImmutableArray<string>} -  the list of abstention voting options for the given presentation group.
 */
export function getAbstentionActualVotingOptions(primesMappingTable: PrimesMappingTable, presentationGroup: number): ImmutableArray<string> {
	checkNotNull(primesMappingTable);
	checkArgument(presentationGroup >= 0, "The presentation group must be positive.");

	// Context.
	const pTable: GroupVector<PrimesMappingTableEntry, GqGroup> = primesMappingTable.pTable;

	// Input.
	const pg: number = presentationGroup;

	// Operation.
	return ImmutableArray.from(pTable.elements
		.filter(entry => getPresentationGroup(primesMappingTable, entry.actualVotingOption) - 1 === pg)) // Due to zero-indexing.
		.map(entry => entry.actualVotingOption);
}