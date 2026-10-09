/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AbstentionChoiceReturnCode, ShortChoiceReturnCode } from '@vp/voter-portal-util-types';

export interface SendVoteResponse {
    shortChoiceReturnCodes: ShortChoiceReturnCode[];
    abstentionChoiceReturnCodes: AbstentionChoiceReturnCode[];
    idempotentResponse: boolean;
}
