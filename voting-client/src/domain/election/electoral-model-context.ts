/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {NumberOfSelectionsVector} from "./number-of-selections-vector";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {PresentationGroupsVector} from "./presentation-groups-vector";
import {AbstentionGroupsVector} from "./abstention-groups-vector";
import {validateXsToken} from "../validations/validations";

/**
 * Represents the electoral model context &Lambda; = (&psi;, DoI, pg, ag).
 *
 * @param numberOfSelectionsVector &psi; = (&psi;_0, ..., &psi;_{t-1}), the number of selections vector. Must be non-null.
 * @param domainsOfInfluence       DoI = (DoI_0, ..., DoI_{k-1}), the domains of influence. Must be non-null and contain valid
 *                                 xs:tokens.
 * @param presentationGroupsVector pg = (pg_0, ..., pg_{t-1}), the presentation groups vector. Must be non-null.
 * @param abstentionGroupsVector   ag = (ag_0, ..., ag_{&eta;-1}), the abstention groups vector. Must be non-null.
 * This class is immutable.
 */
export class ElectoralModelContext {

	private readonly numberOfSelectionsVectorInternal: NumberOfSelectionsVector;
	private readonly domainsOfInfluenceInternal: ImmutableArray<string>;
	private readonly presentationGroupsVectorInternal: PresentationGroupsVector;
	private readonly abstentionGroupsVectorInternal: AbstentionGroupsVector;

	/**
	 * @throws NullPointerError      if any parameter is {@code null}.
	 * @throws FailedValidationError if any domain of influence is not a valid xs:token.
	 * @throws IllegalArgumentError  if
	 *                                   <ul>
	 *                                       <li>the size of the number of selections vector and the size of the presentation groups vector are not equal.</li>
	 *                                       <li>the size of the domains of influence vector is greater than the size of the number of selections vector.</li>
	 *                                       <li>the last element of the presentation groups vector is not equal to the size of the abstention groups vector - 1.</li>
	 *                                   </ul>
	 */
	constructor(numberOfSelectionsVector: NumberOfSelectionsVector,
	            domainsOfInfluence: ImmutableArray<string>,
				presentationGroupsVector: PresentationGroupsVector,
	            abstentionGroupsVector: AbstentionGroupsVector) {
		this.numberOfSelectionsVectorInternal = checkNotNull(numberOfSelectionsVector);
		this.domainsOfInfluenceInternal = checkNotNull(domainsOfInfluence);
		this.presentationGroupsVectorInternal = checkNotNull(presentationGroupsVector);
		this.abstentionGroupsVectorInternal = checkNotNull(abstentionGroupsVector);

		this.domainsOfInfluenceInternal.forEach(doi => validateXsToken(doi));

		const t: number = numberOfSelectionsVector.size;
		checkArgument(t == presentationGroupsVector.size,
			() => `The size of the number of selections vector and the size of the presentation groups vector must be equal. [numberOfSelectionsVectorSize: ${t}, presentationGroupsVectorSize: ${presentationGroupsVector.size}]`,);
		checkArgument(domainsOfInfluence.length <= t,
			() => `The size of the domains of influence must be smaller or equal to t. [domainsOfInfluenceSize: ${domainsOfInfluence.length}, t: ${t}].`);
		checkArgument(domainsOfInfluence.length > 0, "The domains of influence must not be empty.");

		const eta: number = abstentionGroupsVector.size;
		const lastElement = presentationGroupsVector.values.get(presentationGroupsVector.size -1);
		checkArgument(eta - 1 == lastElement,
			() => `The last element of the presentation groups vector must be equal to the size of the abstention groups vector - 1. [presentationGroupsLastElement: ${lastElement}, abstentionGroupsVectorSize - 1: ${eta - 1}]`);
	}

	get numberOfSelectionsVector(): NumberOfSelectionsVector {
		return this.numberOfSelectionsVectorInternal;
	}

	get domainsOfInfluence(): ImmutableArray<string> {
		return this.domainsOfInfluenceInternal;
	}

	get presentationGroupsVector(): PresentationGroupsVector {
		return this.presentationGroupsVectorInternal;
	}

	get abstentionGroupsVector(): AbstentionGroupsVector {
		return this.abstentionGroupsVectorInternal;
	}

}
