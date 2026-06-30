/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ExtendedAuthenticationFactorType} from "./extended-authentication-factor-type";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";

export class ExtendedAuthenticationFactor {

	private readonly valueInternal: string;
	private readonly typeInternal: ExtendedAuthenticationFactorType;

	constructor(value: string, type: ExtendedAuthenticationFactorType) {
		this.valueInternal = checkNotNull(value);
		checkArgument(type.matches(value));
		this.typeInternal = checkNotNull(type);
	}

	get value() {
		return this.valueInternal;
	}

	get type() {
		return this.typeInternal;
	}

}
