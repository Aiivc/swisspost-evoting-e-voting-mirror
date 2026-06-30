/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {VotingOptionType} from "../../../../domain/election/voting-option.type";
import {PrimesMappingTable} from "../../../../domain/election/primes-mapping-table";
import {validateActualVotingOption} from "../../../../domain/validations/primes-mapping-table-entry-validation";

/**
 * Implements the GetPresentationGroup algorithm.
 *
 * @param {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table of size n. Must be non-null.
 * @param {string} actualVotingOption - v_i_prime, the actual voting option. Must be non-null.
 *
 * @returns {number} -  presentation group pg if the voting option is an abstention, -1 otherwise.
 */
export function getPresentationGroup(primesMappingTable: PrimesMappingTable, actualVotingOption: string): number {
	checkNotNull(primesMappingTable);
	validateActualVotingOption(actualVotingOption);

	// Context.
	const pTable: PrimesMappingTable = primesMappingTable;

	// Input.
	const v_i_prime: string = actualVotingOption;

	// Operation.
	const sigma_i_prime: string = pTable.getPrimesMappingTableEntry(v_i_prime).semanticInformation;

	// @ts-ignore
	if (!sigma_i_prime.startsWith(VotingOptionType.ABSTENTION)) {
		return -1;
	} else {
		const pg: string = new RegExp(/PRESENTATION_GROUP_POSITION-(\d+)/).exec(sigma_i_prime)[1];
		return Number(pg);
	}
}