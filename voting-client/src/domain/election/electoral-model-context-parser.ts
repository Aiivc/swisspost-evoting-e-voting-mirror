/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {ElectoralModelContext} from "./electoral-model-context";
import {ElectoralModelContextRaw} from "../authenticate-voter.types";
import {
	deserializeAbstentionGroupsVector,
	deserializeNumberOfSelectionsVector,
	deserializePresentationGroupsVector
} from "../response-payload-deserializer";

/**
 * Computes and deserializes the electoral model context from an {@link AuthenticateVoterResponsePayload}.
 * @param {ElectoralModelContextRaw} electoralModelContext - the raw electoral model context.
 *
 * @returns {ElectoralModelContext}, the electoral model context object.
 */
export function parseElectoralModelContext(electoralModelContext: ElectoralModelContextRaw): ElectoralModelContext {
	const numberOfSelectionsVector = deserializeNumberOfSelectionsVector(electoralModelContext.numberOfSelectionsVector);
	const domainsOfInfluence = ImmutableArray.from(electoralModelContext.domainsOfInfluence);
	const presentationGroupsVector = deserializePresentationGroupsVector(electoralModelContext.presentationGroupsVector);
	const abstentionGroupsVector = deserializeAbstentionGroupsVector(electoralModelContext.abstentionGroupsVector);

	return new ElectoralModelContext(numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector);
}
