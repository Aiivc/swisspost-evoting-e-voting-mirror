/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {Argon2Service} from "crypto-primitives-ts/lib/esm/hashing/argon2_service";
import {FailedValidationError} from "../../../../src/domain/validations/failed-validation-error";
import {
	deriveBaseAuthenticationChallenge
} from "../../../../src/protocol/preliminaries/voter-authentication/derive-base-authentication-challenge.algorithm";
import {SVK_ALPHABET} from "../../../../src/domain/start-voting-key-alphabet";
import {ExtendedAuthenticationFactor} from "../../../../src/domain/extended-authentication-factor";
import {ExtendedAuthenticationFactorType} from "../../../../src/domain/extended-authentication-factor-type";
import {SessionService} from "../../../../src/session.service";

describe("Derive base authentication challenge", function (): void {

	const electionEventId: string = "34caee78ed3d4cf981ca06b659f558eb";
	const otherElectionEventId: string = "34caee78ed3d4cf981ca06b659f558ec";
	const startVotingKey: string = "4d65ej2adb4ia6ghhzb52kg6";
	const otherStartVotingKey: string = "4d65ej2adb4ia6ghhzb52kg7";
	const extendedAuthenticationFactor: ExtendedAuthenticationFactor = new ExtendedAuthenticationFactor("1944-06-01", ExtendedAuthenticationFactorType.BIRTH_DATE);
	const challenge: string = "qrOpXL5HhlZcORFE/HJGRP/OanYkstdQ/YNoM6LkGOM=";

	let getArgon2idSpy: jest.SpyInstance;

	beforeEach(() => {
		SessionService.getInstance().clean();
		getArgon2idSpy = jest.spyOn(Argon2Service.prototype, "getArgon2id");
	});

	afterEach(() => {
		getArgon2idSpy.mockRestore();
		SessionService.getInstance().clean();
	});

	test("should return expected challenge", async function (): Promise<void> {
		const baseAuthenticationChallenge: string = await deriveBaseAuthenticationChallenge(
			{
				electionEventId: electionEventId
			},
			startVotingKey,
			extendedAuthenticationFactor);
		expect(baseAuthenticationChallenge).toBe(challenge);
	});

	test("should derive only once for the same inputs", async function (): Promise<void> {
		const first: string = await deriveBaseAuthenticationChallenge({electionEventId: electionEventId}, startVotingKey,
			extendedAuthenticationFactor);
		expect(getArgon2idSpy).toHaveBeenCalledTimes(1);

		const equalExtendedAuthenticationFactor: ExtendedAuthenticationFactor = new ExtendedAuthenticationFactor("1944-06-01",
			ExtendedAuthenticationFactorType.BIRTH_DATE);
		const second: string = await deriveBaseAuthenticationChallenge({electionEventId: electionEventId}, startVotingKey,
			equalExtendedAuthenticationFactor);

		expect(second).toBe(first);
		expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
	});

	describe("should derive again when", function (): void {

		let first: string;

		beforeEach(async () => {
			first = await deriveBaseAuthenticationChallenge({electionEventId: electionEventId}, startVotingKey, extendedAuthenticationFactor);
			getArgon2idSpy.mockClear();
		});

		test("the election event id differs", async function (): Promise<void> {
			const derived: string = await deriveBaseAuthenticationChallenge({electionEventId: otherElectionEventId}, startVotingKey,
				extendedAuthenticationFactor);

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).not.toBe(first);
		});

		test("the start voting key differs", async function (): Promise<void> {
			const derived: string = await deriveBaseAuthenticationChallenge({electionEventId: electionEventId}, otherStartVotingKey,
				extendedAuthenticationFactor);

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).not.toBe(first);
		});

		test("the extended authentication factor value differs", async function (): Promise<void> {
			const derived: string = await deriveBaseAuthenticationChallenge({electionEventId: electionEventId}, startVotingKey,
				new ExtendedAuthenticationFactor("1944-06-02", ExtendedAuthenticationFactorType.BIRTH_DATE));

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).not.toBe(first);
		});

		test("the session was cleaned", async function (): Promise<void> {
			SessionService.getInstance().clean();

			const derived: string = await deriveBaseAuthenticationChallenge({electionEventId: electionEventId}, startVotingKey,
				extendedAuthenticationFactor);

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).toBe(first);
		});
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
