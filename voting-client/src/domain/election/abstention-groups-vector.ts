/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";

/**
 * Represents the abstention groups vector ag = (ag_0, ..., ag_{&eta;-1}) &in; &Zopf;_2^&eta;.
 * This class is immutable.
 */
export class AbstentionGroupsVector {

	private readonly valuesInternal: GroupVector<ZqElement, ZqGroup>;
	private readonly Z_2: ZqGroup = new ZqGroup(ImmutableBigInteger.TWO);

	/**
	 * @throws NullPointerError     if the abstention groups vector is {@code null}.
	 * @throws IllegalArgumentError if
	 *                                  <ul>
	 *                                      <li>the abstention groups vector is empty.</li>
	 *                                      <li>the group of the abstention groups vector is not of order 2.</li>
	 *                                  </ul>
	 */
	constructor(values: GroupVector<ZqElement, ZqGroup>) {
		this.valuesInternal = checkNotNull(values);
		checkArgument(values.elements.length > 0, "The abstention groups vector must not be empty.");
		checkArgument(this.Z_2.equals(values.group), "The group of the abstention groups vector must be of order 2.");
	}

	get values(): GroupVector<ZqElement, ZqGroup> {
		return GroupVector.from(this.valuesInternal.elements);
	}

	get size(): number {
		return this.valuesInternal.elements.length;
	}
}
