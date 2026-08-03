/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {Base16Service} from "crypto-primitives-ts/lib/esm/math/base16_service";
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {GqGroupGenerator} from "../../../tools/generators/gq-group-generator";
import {ZqGroupGenerator} from "../../../tools/generators/zq-group-generator";
import {PrimesMappingTable} from "../../../../src/domain/election/primes-mapping-table";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {ElectoralModelContext} from "../../../../src/domain/election/electoral-model-context";
import {parsePrimitivesParams} from "../../../../src/domain/primitives-params-parser";
import {AbstentionGroupsVector} from "../../../../src/domain/election/abstention-groups-vector";
import {NumberOfSelectionsVector} from "../../../../src/domain/election/number-of-selections-vector";
import {PresentationGroupsVector} from "../../../../src/domain/election/presentation-groups-vector";
import {parseElectoralModelContext} from "../../../../src/domain/election/electoral-model-context-parser";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";

import authenticateVoterResponseJson from "../../../tools/data/authenticate-voter-response.json";

export interface AbstentionContext {
	encryptionGroup: GqGroup;
	electionEventId: string;
	verificationCardSetId: string;
	verificationCardId: string;
	primesMappingTable: PrimesMappingTable;
	electoralModelContext: ElectoralModelContext;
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
export const electoralModelContext: ElectoralModelContext = parseElectoralModelContext(authenticateVoterResponseJson.electoralModelContext);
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
		electoralModelContext,
		electionPublicKey,
		choiceReturnCodesEncryptionPublicKey,
		...overrides,
	};
}

export function buildElectoralModelContext(vector: GroupVector<ZqElement, ZqGroup>): ElectoralModelContext {
	const numberOfSelections = electoralModelContext.numberOfSelectionsVector.values.elements();
	const presentationGroups = electoralModelContext.presentationGroupsVector.values.elements();

	let presentationGroupsArray = presentationGroups.slice(0, vector.size - 1);
	presentationGroupsArray.push(vector.size - 1);

	return new ElectoralModelContext(
		new NumberOfSelectionsVector(ImmutableArray.from(numberOfSelections.slice(0, vector.size))),
		electoralModelContext.domainsOfInfluence.length <= vector.size ? electoralModelContext.domainsOfInfluence : ImmutableArray.from(electoralModelContext.domainsOfInfluence.elements().slice(0, vector.size)),
		new PresentationGroupsVector(ImmutableArray.from(presentationGroupsArray)),
		vector ? new AbstentionGroupsVector(vector) : electoralModelContext.abstentionGroupsVector
	);
}