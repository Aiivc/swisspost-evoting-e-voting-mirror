/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS} from "../constants";

/**
 * Represents the number of selections vector &psi; = (&psi;_0, ..., &psi;_{t-1}) &in; (&Nopf;^+)^t.
 * This class is immutable.
 */
export class NumberOfSelectionsVector {

	private readonly valuesInternal: ImmutableArray<number>;

	/**
	 * @throws NullPointerError     if the number of selections vector is {@code null}.
	 * @throws IllegalArgumentError if
	 *                                  <ul>
	 *                                      <li>the number of selections vector is empty.</li>
	 *                                      <li>the number of selections are not all strictly positive.</li>
	 *                                      <li>the number of selections are not all smaller than or equal to the maximum supported number of selections.</li>
	 *                                  </ul>
	 */
	constructor(values: ImmutableArray<number>) {
		this.valuesInternal = checkNotNull(values);
		checkArgument(values.length > 0, "The number of selections vector must not be empty.");
		checkArgument(values.every(numberOfSelections =>
				numberOfSelections > 0 && numberOfSelections <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS),
			`The number of selections must be strictly greater than zero and smaller than or equal to the maximum supported number of selections. [psi_sup: ${MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS}]`);
	}

	get values(): ImmutableArray<number> {
		return ImmutableArray.from(this.valuesInternal.elements());
	}

	get size(): number {
		return this.valuesInternal.length;
	}
}
