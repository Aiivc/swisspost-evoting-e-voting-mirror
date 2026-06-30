/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {Base16Service} from "crypto-primitives-ts/lib/esm/math/base16_service";
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";
import {PrimesMappingTable} from "../../../../src/domain/election/primes-mapping-table";
import {parsePrimitivesParams} from "../../../../src/domain/primitives-params-parser";
import {GqGroupGenerator} from "../../../tools/generators/gq-group-generator";
import {ZqGroupGenerator} from "../../../tools/generators/zq-group-generator";

import authenticateVoterResponseJson from "../../../tools/data/authenticate-voter-response.json";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";

export interface AbstentionContext {
	encryptionGroup: GqGroup;
	electionEventId: string;
	verificationCardSetId: string;
	verificationCardId: string;
	primesMappingTable: PrimesMappingTable;
	abstentionGroups: GroupVector<ZqElement, ZqGroup>
	electionPublicKey: ElGamalMultiRecipientPublicKey;
	choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey;
}

const random: RandomService = new RandomService();
const base16: Base16Service = new Base16Service();

export function genUUID(): string {
	return base16.base16Encode(random.randomBytes(16).value());
}

const primitivesParams = parsePrimitivesParams(
	authenticateVoterResponseJson.votingClientPublicKeys,
	authenticateVoterResponseJson.primesMappingTable
);

export const encryptionGroup: GqGroup = primitivesParams.encryptionGroup;
export const primesMappingTable: PrimesMappingTable = primitivesParams.primesMappingTable;
export const abstentionGroups: GroupVector<ZqElement, ZqGroup> = GroupVector.from([...authenticateVoterResponseJson.voterMaterial.presentationGroups]
	.sort((a, b) => Number(a.position) - Number(b.position))
	.map(presentationGroup => ZqElement.create(presentationGroup.abstentionAllowed ? 1 : 0, new ZqGroup(ImmutableBigInteger.TWO))));
export const electionPublicKey: ElGamalMultiRecipientPublicKey = primitivesParams.electionPublicKey;
export const choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey = primitivesParams.choiceReturnCodesEncryptionPublicKey;

export const zqGroup: ZqGroup = ZqGroup.sameOrderAs(encryptionGroup);
export const zqGroupGenerator: ZqGroupGenerator = new ZqGroupGenerator(zqGroup);

export const zq2: ZqGroup = new ZqGroup(ImmutableBigInteger.fromNumber(2));

export const electionEventId: string = genUUID();
export const verificationCardSetId: string = genUUID();
export const verificationCardId: string = genUUID();

export const differentGroup: GqGroup = new GqGroup(ImmutableBigInteger.fromNumber(59), ImmutableBigInteger.fromNumber(29), ImmutableBigInteger.fromNumber(3));
export const differentGroupGenerator: GqGroupGenerator = new GqGroupGenerator(differentGroup);

export function buildAbstentionContext(overrides: Partial<AbstentionContext> = {}): AbstentionContext {
	return {
		encryptionGroup,
		electionEventId,
		verificationCardSetId,
		verificationCardId,
		primesMappingTable,
		abstentionGroups,
		electionPublicKey,
		choiceReturnCodesEncryptionPublicKey,
		...overrides,
	};
}
