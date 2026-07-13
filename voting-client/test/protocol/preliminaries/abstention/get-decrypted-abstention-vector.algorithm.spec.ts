/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {PrimeGqElement} from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {ZqGroupGenerator} from "../../../tools/generators/zq-group-generator";
import {PrimesMappingTable} from "../../../../src/domain/election/primes-mapping-table";
import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import {FailedValidationError} from "../../../../src/domain/validations/failed-validation-error";
import {PrimesMappingTableEntry} from "../../../../src/domain/election/primes-mapping-table-entry";
import {getDecryptedAbstentionVector} from "../../../../src/protocol/preliminaries/abstention/get-decrypted-abstention-vector.algorithm";
import {genEncryptedAbstentionVector} from "../../../../src/protocol/preliminaries/abstention/gen-encrypted-abstention-vector.algorithm";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";
import {GetDecryptedAbstentionVectorContext} from "../../../../src/protocol/preliminaries/abstention/get-decrypted-abstention-vector.types";
import {
	AbstentionContext,
	buildAbstentionContext,
	buildElectoralModelContext,
	differentGroup,
	differentGroupGenerator,
	zq2,
	zqGroupGenerator
} from "./abstention-test-fixtures";

async function encryptAbstentionVector(abstentionContext: AbstentionContext, abstentionVector: GroupVector<ZqElement, ZqGroup>, verificationCardSecretKey: ZqElement): Promise<string> {
	return genEncryptedAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);
}

describe("getDecryptedAbstentionVector", () => {

	const abstentionContext: AbstentionContext = buildAbstentionContext();
	const verificationCardSecretKey: ZqElement = zqGroupGenerator.genRandomZqElementMember();
	// Use abstentionGroupsVector as abstentionVector for test purpose only. Abstention is selected everywhere it is allowed.
	const abstentionVector: GroupVector<ZqElement, ZqGroup> = abstentionContext.electoralModelContext.abstentionGroupsVector.values;

	describe("encrypt-then-decrypt roundtrip", () => {

		test.each([
			{description: "single-element [0]", vector: GroupVector.of(ZqElement.create(0, zq2))},
			{description: "single-element [1]", vector: GroupVector.of(ZqElement.create(1, zq2))},
			{
				description: "multi-element mixed",
				vector: GroupVector.of(ZqElement.create(1, zq2), ZqElement.create(0, zq2))
			},
			{
				description: "all-zeros",
				vector: GroupVector.of(ZqElement.create(0, zq2), ZqElement.create(0, zq2))
			},
			{
				description: "all-ones",
				vector: GroupVector.of(ZqElement.create(1, zq2), ZqElement.create(1, zq2))
			},
		])("should recover a $description abstention vector", async ({vector}: { description: string, vector: GroupVector<ZqElement, ZqGroup> }) => {


			const abstentionContext: AbstentionContext = buildAbstentionContext({electoralModelContext: buildElectoralModelContext(vector)});
			const encrypted: string = await encryptAbstentionVector(abstentionContext, vector, verificationCardSecretKey);
			const decrypted: GroupVector<ZqElement, ZqGroup> = await getDecryptedAbstentionVector(abstentionContext, encrypted, verificationCardSecretKey);

			expect(decrypted.equals(vector)).toBe(true);
		});
	});

	describe("with null arguments", () => {

		test("should throw NullPointerError when context is null", async () => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);

			await expect(getDecryptedAbstentionVector(null, encrypted, verificationCardSecretKey))
				.rejects.toThrow(NullPointerError);
		});

		test.each([
			{field: "encryptionGroup"},
			{field: "electionEventId"},
			{field: "verificationCardSetId"},
			{field: "verificationCardId"},
			{field: "primesMappingTable"},
			{field: "electionPublicKey"},
			{field: "choiceReturnCodesEncryptionPublicKey"},
		] as { field: keyof GetDecryptedAbstentionVectorContext }[])("should throw NullPointerError when $field is null", async ({field}) => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);

			await expect(getDecryptedAbstentionVector(buildAbstentionContext({[field]: null}), encrypted, verificationCardSecretKey))
				.rejects.toThrow(NullPointerError);
		});

		test("should throw NullPointerError when encryptedAbstentionVector is null", async () => {
			await expect(getDecryptedAbstentionVector(abstentionContext, null, verificationCardSecretKey))
				.rejects.toThrow(NullPointerError);
		});

		test("should throw NullPointerError when verificationCardSecretKey is null", async () => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);

			await expect(getDecryptedAbstentionVector(abstentionContext, encrypted, null))
				.rejects.toThrow(NullPointerError);
		});
	});

	describe("with invalid arguments", () => {

		test.each([
			{field: "electionEventId"},
			{field: "verificationCardSetId"},
			{field: "verificationCardId"},
		] as {
			field: keyof GetDecryptedAbstentionVectorContext
		}[])("should throw FailedValidationError when $field is not a valid UUID", async ({field}) => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);

			await expect(getDecryptedAbstentionVector(buildAbstentionContext({[field]: "nonUUID"}), encrypted, verificationCardSecretKey))
				.rejects.toThrow(FailedValidationError);
		});

		test("should throw when encryptedAbstentionVector is not a valid Base64 string", async () => {
			await expect(getDecryptedAbstentionVector(abstentionContext, "not-valid-base64!!!", verificationCardSecretKey))
				.rejects.toThrow();
		});
	});

	describe("with inconsistent groups", () => {

		test("should throw IllegalArgumentError when primesMappingTable group differs from encryptionGroup", async () => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);

			const actualVotingOption: string = "question-id|answer-id";
			const encodedVotingOption: PrimeGqElement = PrimeGqElement.fromValue(7, differentGroup);
			const entry: PrimesMappingTableEntry = new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, "BLANK|EMPTY_CANDIDATE_POSITION-0", "correctness-information");
			const differentPTable: PrimesMappingTable = new PrimesMappingTable(GroupVector.of(entry));

			await expect(getDecryptedAbstentionVector(buildAbstentionContext({primesMappingTable: differentPTable}), encrypted, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The primes mapping table group must equal the context encryption group."));
		});

		test("should throw IllegalArgumentError when electionPublicKey group differs from encryptionGroup", async () => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);
			const differentElectionPublicKey: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(differentGroupGenerator.genRandomGqElements(2));

			await expect(getDecryptedAbstentionVector(buildAbstentionContext({electionPublicKey: differentElectionPublicKey}), encrypted, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The election public key group must equal the context encryption group."));
		});

		test("should throw IllegalArgumentError when choiceReturnCodesEncryptionPublicKey group differs from encryptionGroup", async () => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);
			const differentPkCCR: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(differentGroupGenerator.genRandomGqElements(2));

			await expect(getDecryptedAbstentionVector(buildAbstentionContext({choiceReturnCodesEncryptionPublicKey: differentPkCCR}), encrypted, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The choice return codes encryption public key group must equal the context encryption group."));
		});

		test("should throw IllegalArgumentError when verificationCardSecretKey group order differs from encryptionGroup", async () => {
			const encrypted: string = await encryptAbstentionVector(abstentionContext, abstentionVector, verificationCardSecretKey);

			const differentZqGroup: ZqGroup = ZqGroup.sameOrderAs(differentGroup);
			const differentZqGroupGenerator: ZqGroupGenerator = new ZqGroupGenerator(differentZqGroup);
			const differentVerificationCardSecretKey: ZqElement = differentZqGroupGenerator.genRandomZqElementMember();

			await expect(getDecryptedAbstentionVector(abstentionContext, encrypted, differentVerificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The order of the verification card secret key must equal the context encryption group."));
		});
	});
});
