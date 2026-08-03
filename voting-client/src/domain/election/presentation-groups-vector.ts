/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */


import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";

/**
 * Represents the presentation groups vector pg = (pg_0, ..., pg_{t-1}) &in; [0, &eta;)^t.
 * This class is immutable.
 */
export class PresentationGroupsVector {

	private readonly valuesInternal: ImmutableArray<number>;

	/**
	 * @throws NullPointerError     if the presentation groups vector is {@code null}.
	 * @throws IllegalArgumentError if
	 *                                  <ul>
	 *                                      <li>the presentation groups vector is empty.</li>
	 *                                      <li>any presentation group is negative.</li>
	 *                                  </ul>
	 */
	constructor(values: ImmutableArray<number>) {
		checkNotNull(values);
		checkArgument(values.length > 0, "The presentation groups vector must not be empty.");

		const presentationGroups: ImmutableArray<number> = ImmutableArray.from(
			values.elements().sort((a, b) => a - b));

		checkArgument(presentationGroups.get(0) === 0, "The first presentation group must be equal to zero.");
		checkArgument(presentationGroups.elements()
				.slice(0, presentationGroups.length - 1)
				.every((value, i) => presentationGroups.get(i + 1) - value <= 1),
			"The difference between two consecutive presentation group values must not be greater than 1.");

		this.valuesInternal = presentationGroups;
	}

	get values(): ImmutableArray<number> {
		return ImmutableArray.from(this.valuesInternal.elements());
	}

	get size(): number {
		return this.valuesInternal.length;
	}
}
