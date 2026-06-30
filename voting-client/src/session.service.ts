/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {PrimitivesParams} from "./domain/primitives-params.types";
import {VoterAuthenticationData} from "./domain/authenticate-voter.types";
import {ExtendedAuthenticationFactor} from "./domain/extended-authentication-factor";
import {ExtendedAuthenticationFactorType} from "./domain/extended-authentication-factor-type";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";

export class SessionService {
	private static instance: SessionService;
	private sessionState = {};

	private constructor() {
	}

	public static getInstance(): SessionService {
		if (!SessionService.instance) {
			SessionService.instance = new SessionService();
		}
		return SessionService.instance;
	}

	/**
	 * Get / Set the StartVotingKey
	 * @param {string} [value] - the start voting key.
	 *
	 * @returns {string} - the start voting key.
	 */
	public startVotingKey(value?: string): string {
		return this.session("startVotingKey", value);
	}

	/**
	 * Get / Set the extended authentication factor type.
	 * @param {ExtendedAuthenticationFactorType} [value] - the extended authentication factor type.
	 *
	 * @returns {ExtendedAuthenticationFactorType} - the extended authentication factor.
	 */
	public extendedAuthenticationFactorType(value?: ExtendedAuthenticationFactorType): ExtendedAuthenticationFactorType {
		return this.session("extendedAuthenticationFactorType", value);
	}

	/**
	 * Get / Set the extended authentication factor.
	 * @param {ExtendedAuthenticationFactor} [value] - the extended authentication factor.
	 *
	 * @returns {ExtendedAuthenticationFactor} - the extended authentication factor.
	 */
	public extendedAuthenticationFactor(value?: ExtendedAuthenticationFactor): ExtendedAuthenticationFactor {
		return this.session("extendedAuthenticationFactor", value);
	}

	/**
	 * Get / Set the primitives params.
	 * @param {PrimitivesParams} [value] - the primitives params object.
	 *
	 * @returns {PrimitivesParams} - the primitives params object.
	 */
	public primitivesParams(value?: PrimitivesParams): PrimitivesParams {
		return this.session("primitivesParams", value);
	}

	/**
	 * Get / Set the voter authentication data.
	 * @param {VoterAuthenticationData} [value] - the voter authentication data object.
	 * @returns {VoterAuthenticationData} the voter authentication data object.
	 */
	public voterAuthenticationData(value?: VoterAuthenticationData): VoterAuthenticationData {
		return this.session("voterAuthenticationData", value);
	}

	/**
	 * Get / Set the verification card secret key.
	 * @param {ZqElement} [value] - the verification card secret key.
	 *
	 * @returns {ZqElement} - the verification card secret key.
	 */
	public verificationCardSecretKey(value?: ZqElement): ZqElement {
		return this.session("verificationCardSecretKey", value);
	}

	/**
	 * Get / Set the presentation groups.
	 * @param {ImmutableArray<number>} [value] - the presentation groups.
	 *
	 * @returns {ImmutableArray<number>} - the presentation groups.
	 */
	public presentationGroups(value?: ImmutableArray<number>): ImmutableArray<number> {
		return this.session("presentationGroups", value);
	}

	/**
	 * Get / Set the abstention groups
	 * @param {GroupVector<ZqElement, ZqGroup>} [value] - the abstention groups.
	 *
	 * @returns {GroupVector<ZqElement, ZqGroup>} - the abstention groups.
	 */
	public abstentionGroups(value?: GroupVector<ZqElement, ZqGroup>): GroupVector<ZqElement, ZqGroup> {
		return this.session("abstentionGroups", value);
	}

	/**
	 * Clears all data from the session.
	 */
	public clean(): void {
		this.sessionState = {};
	}

	private session(name: string, value?: any) {
		if (value) {
			// @ts-ignore
			this.sessionState[name] = value;
		}
		// @ts-ignore
		return this.sessionState[name];
	}

}
