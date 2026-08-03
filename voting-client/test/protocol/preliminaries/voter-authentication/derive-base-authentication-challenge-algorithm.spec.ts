/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {FailedValidationError} from "../../../../src/domain/validations/failed-validation-error";
import {
	deriveBaseAuthenticationChallenge
} from "../../../../src/protocol/preliminaries/voter-authentication/derive-base-authentication-challenge.algorithm";
import {SVK_ALPHABET} from "../../../../src/domain/start-voting-key-alphabet";
import {ExtendedAuthenticationFactor} from "../../../../src/domain/extended-authentication-factor";
import {ExtendedAuthenticationFactorType} from "../../../../src/domain/extended-authentication-factor-type";

describe("Derive base authentication challenge", function (): void {

	const electionEventId: string = "34caee78ed3d4cf981ca06b659f558eb";
	const startVotingKey: string = "4d65ej2adb4ia6ghhzb52kg6";
	const extendedAuthenticationFactor: ExtendedAuthenticationFactor = new ExtendedAuthenticationFactor("1944-06-01", ExtendedAuthenticationFactorType.BIRTH_DATE);
	const challenge: string = "qrOpXL5HhlZcORFE/HJGRP/OanYkstdQ/YNoM6LkGOM=";

	test("should return expected challenge", async function (): Promise<void> {
		const baseAuthenticationChallenge: string = await deriveBaseAuthenticationChallenge(
			{
				electionEventId: electionEventId
			},
			startVotingKey,
			extendedAuthenticationFactor);
		expect(baseAuthenticationChallenge).toBe(challenge);
	});

	describe("should throw an Error when given null arguments", function (): void {

		test("election event id", async function (): Promise<void> {
			await expect(
				deriveBaseAuthenticationChallenge(
					{
						electionEventId: null
					},
					startVotingKey,
					extendedAuthenticationFactor
				)
			).rejects.toThrow(NullPointerError);
		});

		test("start voting key", async function (): Promise<void> {
			await expect(
				deriveBaseAuthenticationChallenge(
					{
						electionEventId: electionEventId
					},
					null,
					extendedAuthenticationFactor
				)
			).rejects.toThrow(NullPointerError);
		});

		test("extended authentication factor", async function (): Promise<void> {
			await expect(
				deriveBaseAuthenticationChallenge(
					{
						electionEventId: electionEventId
					},
					startVotingKey,
					null
				)
			).rejects.toThrow(NullPointerError);
		});

	});

	test("should throw an Error when given non UUID election event id", async function (): Promise<void> {
		const nonUuidElectionEventId: string = "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!";
		const expectedErrorMessage: string = `The given string does not comply with the required format. [string: ${nonUuidElectionEventId}, format: ^[a-fA-F0-9]{32}$].`;

		await deriveBaseAuthenticationChallenge(
			{
				electionEventId: nonUuidElectionEventId
			},
			startVotingKey,
			extendedAuthenticationFactor
		).catch(error => {
			expect(error).toBeInstanceOf(FailedValidationError);
			expect(error.message).toEqual(expectedErrorMessage);
		});
	});

	test("should throw an Error when given non valid start voting key", async function (): Promise<void> {
		const nonValidStartVotingKey: string = "111111111111111111111111";
		const expectedErrorMessage: string = `The given string does not comply with the required format. [string: ${nonValidStartVotingKey}, format: ^[${SVK_ALPHABET.join('')}]{24}$].`;

		await deriveBaseAuthenticationChallenge(
			{
				electionEventId: electionEventId
			},
			nonValidStartVotingKey,
			extendedAuthenticationFactor
		).catch(error => {
			expect(error).toBeInstanceOf(FailedValidationError);
			expect(error.message).toEqual(expectedErrorMessage);
		});
	});

});
