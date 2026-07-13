/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {Base64Service} from "crypto-primitives-ts/lib/esm/math/base64_service";
import {PrimeGqElement} from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {ZqGroupGenerator} from "../../../tools/generators/zq-group-generator";
import {PrimesMappingTable} from "../../../../src/domain/election/primes-mapping-table";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";
import {FailedValidationError} from "../../../../src/domain/validations/failed-validation-error";
import {PrimesMappingTableEntry} from "../../../../src/domain/election/primes-mapping-table-entry";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";
import {genEncryptedAbstentionVector} from "../../../../src/protocol/preliminaries/abstention/gen-encrypted-abstention-vector.algorithm";
import {GenEncryptedAbstentionVectorContext} from "../../../../src/protocol/preliminaries/abstention/gen-encrypted-abstention-vector.types";
import {
	AbstentionContext,
	buildAbstentionContext,
	buildElectoralModelContext,
	differentGroup,
	differentGroupGenerator,
	zq2,
	zqGroupGenerator
} from "./abstention-test-fixtures";

describe("genEncryptedAbstentionVector", () => {

	const base64: Base64Service = new Base64Service();
	const abstentionContext: AbstentionContext = buildAbstentionContext();
	const verificationCardSecretKey: ZqElement = zqGroupGenerator.genRandomZqElementMember();
	// Use abstentionGroupsVector as abstentionVector for test purpose only. Abstention is selected everywhere it is allowed.
	const abstentionVector: GroupVector<ZqElement, ZqGroup> = abstentionContext.electoralModelContext.abstentionGroupsVector.values;

	describe("with valid arguments", () => {

		test.each([
			{description: "single-element", vector: GroupVector.of(ZqElement.create(0, zq2))},
			{
				description: "multi-element mixed",
				vector: GroupVector.of(ZqElement.create(1, zq2), ZqElement.create(0, zq2))
			},
			{description: "all-zeros", vector: GroupVector.of(ZqElement.create(0, zq2), ZqElement.create(0, zq2))},
			{description: "all-ones", vector: GroupVector.of(ZqElement.create(1, zq2), ZqElement.create(1, zq2))},
		])("should return a Base64 encoded string for a $description abstention vector", async ({vector}: {
			description: string,
			vector: GroupVector<ZqElement, ZqGroup>
		}) => {
			const result: string = await genEncryptedAbstentionVector(buildAbstentionContext({electoralModelContext: buildElectoralModelContext(vector)}), vector, verificationCardSecretKey);

			expect(result).toBeDefined();
			expect(result.length).toBeGreaterThan(0);
			expect(() => base64.base64Decode(result)).not.toThrow();
		});

		test("should produce different ciphertexts for the same input due to random nonce and salt", async () => {
			const abstentionVector: GroupVector<ZqElement, ZqGroup> = GroupVector.of(ZqElement.create(1, zq2), ZqElement.create(0, zq2));

			const result1: string = await genEncryptedAbstentionVector(buildAbstentionContext(), abstentionVector, verificationCardSecretKey);
			const result2: string = await genEncryptedAbstentionVector(buildAbstentionContext(), abstentionVector, verificationCardSecretKey);

			expect(result1).not.toBe(result2);
		});
	});

	describe("with null arguments", () => {

		test("should throw NullPointerError when context is null", async () => {
			await expect(genEncryptedAbstentionVector(null, abstentionVector, verificationCardSecretKey))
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
		] as { field: keyof GenEncryptedAbstentionVectorContext }[])("should throw NullPointerError when $field is null", async ({field}) => {
			await expect(genEncryptedAbstentionVector(buildAbstentionContext({[field]: null}), abstentionVector, verificationCardSecretKey))
				.rejects.toThrow(NullPointerError);
		});

		test("should throw NullPointerError when abstentionVector is null", async () => {
			await expect(genEncryptedAbstentionVector(buildAbstentionContext(), null, verificationCardSecretKey))
				.rejects.toThrow(NullPointerError);
		});

		test("should throw NullPointerError when verificationCardSecretKey is null", async () => {
			await expect(genEncryptedAbstentionVector(buildAbstentionContext(), abstentionVector, null))
				.rejects.toThrow(NullPointerError);
		});
	});

	describe("with invalid arguments", () => {

		test.each([
			{field: "electionEventId"},
			{field: "verificationCardSetId"},
			{field: "verificationCardId"},
		] as {
			field: keyof GenEncryptedAbstentionVectorContext
		}[])("should throw FailedValidationError when $field is not a valid UUID", async ({field}) => {
			await expect(genEncryptedAbstentionVector(buildAbstentionContext({[field]: "nonUUID"}), abstentionVector, verificationCardSecretKey))
				.rejects.toThrow(FailedValidationError);
		});

		test("should throw IllegalArgumentError when abstention vector is empty", async () => {
			await expect(genEncryptedAbstentionVector(buildAbstentionContext(), GroupVector.of(), verificationCardSecretKey))
				.rejects.toThrow(IllegalArgumentError);
		});

		test("should throw IllegalArgumentError when abstention vector elements have wrong group order", async () => {
			const wrongGroup: ZqGroup = new ZqGroup(ImmutableBigInteger.fromNumber(3));
			const wrongVector: GroupVector<ZqElement, ZqGroup> = GroupVector.of(ZqElement.create(0, wrongGroup), ZqElement.create(1, wrongGroup));

			await expect(genEncryptedAbstentionVector(buildAbstentionContext(), wrongVector, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The abstention vector's elements must be in Z_2."));
		});
	});

	describe("with inconsistent groups", () => {

		test("should throw IllegalArgumentError when primesMappingTable group differs from encryptionGroup", async () => {
			const actualVotingOption: string = "question-id|answer-id";
			const encodedVotingOption: PrimeGqElement = PrimeGqElement.fromValue(7, differentGroup);
			const entry: PrimesMappingTableEntry = new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, "BLANK|EMPTY_CANDIDATE_POSITION-0", "correctness-information");
			const differentPTable: PrimesMappingTable = new PrimesMappingTable(GroupVector.of(entry));

			await expect(genEncryptedAbstentionVector(buildAbstentionContext({primesMappingTable: differentPTable}), abstentionVector, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The primes mapping table group must equal the context encryption group."));
		});

		test("should throw IllegalArgumentError when electionPublicKey group differs from encryptionGroup", async () => {
			const differentElectionPublicKey: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(differentGroupGenerator.genRandomGqElements(2));

			await expect(genEncryptedAbstentionVector(buildAbstentionContext({electionPublicKey: differentElectionPublicKey}), abstentionVector, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The election public key group must equal the context encryption group."));
		});

		test("should throw IllegalArgumentError when choiceReturnCodesEncryptionPublicKey group differs from encryptionGroup", async () => {
			const differentPkCCR: ElGamalMultiRecipientPublicKey = new ElGamalMultiRecipientPublicKey(differentGroupGenerator.genRandomGqElements(2));

			await expect(genEncryptedAbstentionVector(buildAbstentionContext({choiceReturnCodesEncryptionPublicKey: differentPkCCR}), abstentionVector, verificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The choice return codes encryption public key group must equal the context encryption group."));
		});

		test("should throw IllegalArgumentError when verificationCardSecretKey group order differs from encryptionGroup", async () => {
			const differentZqGroup: ZqGroup = ZqGroup.sameOrderAs(differentGroup);
			const differentZqGroupGenerator: ZqGroupGenerator = new ZqGroupGenerator(differentZqGroup);
			const differentVerificationCardSecretKey: ZqElement = differentZqGroupGenerator.genRandomZqElementMember();

			await expect(genEncryptedAbstentionVector(buildAbstentionContext(), abstentionVector, differentVerificationCardSecretKey))
				.rejects.toThrow(new IllegalArgumentError("The order of the verification card secret key must equal the context encryption group."));
		});
	});
});
