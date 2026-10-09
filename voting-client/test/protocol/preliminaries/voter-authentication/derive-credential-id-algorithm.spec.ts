/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {Argon2Service} from "crypto-primitives-ts/lib/esm/hashing/argon2_service";
import {deriveCredentialId} from "../../../../src/protocol/preliminaries/voter-authentication/derive-credential-id.algorithm";
import {SessionService} from "../../../../src/session.service";

describe("Derive credentialId algorithm", function (): void {

	const electionEventId: string = "34caee78ed3d4cf981ca06b659f558eb";
	const otherElectionEventId: string = "34caee78ed3d4cf981ca06b659f558ec";
	const startVotingKey: string = "4d65ej2adb4ia6ghhzb52kg6";
	const otherStartVotingKey: string = "4d65ej2adb4ia6ghhzb52kg7";
	const credentialId: string = "9660D63A4AB22ECCEF143D213BAF3EF2";

	let getArgon2idSpy: jest.SpyInstance;

	beforeEach(() => {
		SessionService.getInstance().clean();
		getArgon2idSpy = jest.spyOn(Argon2Service.prototype, "getArgon2id");
	});

	afterEach(() => {
		getArgon2idSpy.mockRestore();
		SessionService.getInstance().clean();
	});

	test("should return expected credentialId", async function (): Promise<void> {
		const derivedCredentialID: string = await deriveCredentialId(
			{
				electionEventId: electionEventId
			},
			startVotingKey
		);
		expect(derivedCredentialID).toBe(credentialId);
	});

	test("should derive only once for the same inputs", async function (): Promise<void> {
		const first: string = await deriveCredentialId({electionEventId: electionEventId}, startVotingKey);
		expect(getArgon2idSpy).toHaveBeenCalledTimes(1);

		const second: string = await deriveCredentialId({electionEventId: electionEventId}, startVotingKey);

		expect(second).toBe(first);
		expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
	});

	describe("should derive again when", function (): void {

		let first: string;

		beforeEach(async () => {
			first = await deriveCredentialId({electionEventId: electionEventId}, startVotingKey);
			getArgon2idSpy.mockClear();
		});

		test("the election event id differs", async function (): Promise<void> {
			const derived: string = await deriveCredentialId({electionEventId: otherElectionEventId}, startVotingKey);

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).not.toBe(first);
		});

		test("the start voting key differs", async function (): Promise<void> {
			const derived: string = await deriveCredentialId({electionEventId: electionEventId}, otherStartVotingKey);

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).not.toBe(first);
		});

		test("the session was cleaned", async function (): Promise<void> {
			SessionService.getInstance().clean();

			const derived: string = await deriveCredentialId({electionEventId: electionEventId}, startVotingKey);

			expect(getArgon2idSpy).toHaveBeenCalledTimes(1);
			expect(derived).toBe(first);
		});
	});

});


