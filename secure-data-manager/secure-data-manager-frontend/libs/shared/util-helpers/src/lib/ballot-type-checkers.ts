/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {StandardBallot, VariantBallot} from "@sdm/shared-util-types";

export function isStandardBallot(ballot: StandardBallot | VariantBallot): ballot is StandardBallot {
	return 'ballotQuestion' in ballot;
}

export function isVariantBallot(ballot: StandardBallot | VariantBallot): ballot is VariantBallot {
	return 'standardQuestions' in ballot;
}