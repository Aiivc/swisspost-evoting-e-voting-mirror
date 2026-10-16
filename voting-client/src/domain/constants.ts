/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
'use strict';

// Lengths.
export const ID_LENGTH: number = 32;
export const BALLOT_CASTING_KEY_LENGTH: number = 9;
export const SHORT_CHOICE_RETURN_CODE_LENGTH: number = 4;
export const SHORT_VOTE_CAST_RETURN_CODE_LENGTH: number = 8;
export const START_VOTING_KEY_LENGTH: number = 24;
export const MAXIMUM_XS_TOKEN_LENGTH: number = 50;

// Voting Options.
export const MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS: number = 5000;
export const MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS: number = 150;
export const MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS: number = 100;
export const MAXIMUM_WRITE_IN_OPTION_LENGTH: number = 400;

// Abstention.
export const ABSTENTION_CHOICE_RETURN_CODE_LENGTH: number = 6;

// Primes Mapping Table.
export const ACTUAL_VOTING_OPTION_DELIMITER: string = '|';
export const SEMANTIC_INFORMATION_DELIMITER: string = '|';
export const EMPTY_CANDIDATE_POSITION: string = 'EMPTY_CANDIDATE_POSITION-';
export const WRITE_IN_POSITION: string = 'WRITE_IN_POSITION-';
export const EMPTY_CANDIDATE_POSITION_REGEX: string = String.raw`^${EMPTY_CANDIDATE_POSITION}\d+$`;
export const WRITE_IN_POSITION_REGEX: string = String.raw`^${WRITE_IN_POSITION}\d+$`;
export const CORRECTNESS_INFORMATION_DELIMITER: string = '|';
export const CORRECTNESS_INFORMATION_LIST_PREFIX: string = 'L';
export const CORRECTNESS_INFORMATION_CANDIDATE_PREFIX: string = 'C';
export const PRESENTATION_GROUP_POSITION: string = 'PRESENTATION_GROUP_POSITION-';
export const PRESENTATION_GROUP_POSITION_REGEX: string = String.raw`^${PRESENTATION_GROUP_POSITION}\d+$`;
export const ABSTENTION_POSITION: string = 'ABSTENTION_POSITION-';
export const ABSTENTION_POSITION_REGEX: string = String.raw`^${ABSTENTION_POSITION}\d+$`;
