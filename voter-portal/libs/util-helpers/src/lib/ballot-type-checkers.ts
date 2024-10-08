/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {StandardBallot, VariantBallot} from "@vp/util-types";

export function isStandardBallot(ballot: StandardBallot | VariantBallot): ballot is StandardBallot {
	return 'ballotQuestion' in ballot;
}

export function isVariantBallot(ballot: StandardBallot | VariantBallot): ballot is VariantBallot {
	return 'standardQuestions' in ballot;
}