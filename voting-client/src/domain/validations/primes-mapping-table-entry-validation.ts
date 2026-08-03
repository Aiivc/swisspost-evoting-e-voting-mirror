/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {VotingOptionType} from "../election/voting-option.type";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {
	ABSTENTION_POSITION,
	ABSTENTION_POSITION_REGEX,
	ACTUAL_VOTING_OPTION_DELIMITER,
	CORRECTNESS_INFORMATION_CANDIDATE_PREFIX,
	CORRECTNESS_INFORMATION_DELIMITER,
	CORRECTNESS_INFORMATION_LIST_PREFIX,
	EMPTY_CANDIDATE_POSITION,
	EMPTY_CANDIDATE_POSITION_REGEX,
	PRESENTATION_GROUP_POSITION,
	PRESENTATION_GROUP_POSITION_REGEX,
	SEMANTIC_INFORMATION_DELIMITER,
	WRITE_IN_POSITION,
	WRITE_IN_POSITION_REGEX
} from "../constants";
import {validateNonBlankUCS, validateXsToken} from "./validations";
import {PrimeGqElement} from "crypto-primitives-ts/lib/esm/math/prime_gq_element";

/**
 * Validates the given actual voting option, encoded voting option, semantic information and correctness information.
 *
 * @param {string} actualVotingOption - the actual voting option to validate. Must be non-null.
 * @param {PrimeGqElement} encodedVotingOption - the encoded voting option to validate. Must be non-null.
 * @param {string} semanticInformation - the semantic information to validate. Must be non-null.
 * @param {string} correctnessInformation - the correctness information to validate. Must be non-null.
 */
export function validate(actualVotingOption: string, encodedVotingOption: PrimeGqElement, semanticInformation: string,
                         correctnessInformation: string): void {
	validateActualVotingOption(actualVotingOption);
	checkNotNull(encodedVotingOption);
	validateSemanticInformation(semanticInformation);
	validateCorrectnessInformation(correctnessInformation);
}

/**
 * Validates that the given actual voting option is either:
 * <ul>
 *     <li>a combination of 2 valid xml xs:token strings using the delimiter {@link ACTUAL_VOTING_OPTION_DELIMITER}.</li>
 *     <li>a combination of 2 valid xml xs:token strings and one non-negative number converted to a string using the delimiter {@link ACTUAL_VOTING_OPTION_DELIMITER}.</li>
 * </ul>
 *
 * @param {string} actualVotingOption - the actual voting option to validate. Must be non-null.
 * @return {string} - the validated actual voting option.
 */
export function validateActualVotingOption(actualVotingOption: string): string {
	checkNotNull(actualVotingOption);

	const identifications: string[] = actualVotingOption.split(ACTUAL_VOTING_OPTION_DELIMITER, -1);
	checkArgument(identifications.length === 2 || identifications.length === 3,
        () => `The actual voting option should be either two or three identifications concatenated using ${ACTUAL_VOTING_OPTION_DELIMITER}.`);
	identifications.forEach(identification => validateXsToken(identification));
	if (identifications.length === 3) {
		const candidateAccumulation: number = Number(identifications[2]);
		checkArgument(candidateAccumulation >= 0, 'The candidate accumulation must be a non-negative number converted to a string');
	}

	return actualVotingOption;
}

/**
 * Validates that the given semantic information is either:
 * <ul>
 *     <li>a combination of 5 non-blank UTF8 strings using the delimiter {@link SEMANTIC_INFORMATION_DELIMITER}.
 *     The prefix must be either {@link VotingOptionType#NON_BLANK} or {@link VotingOptionType#BLANK}.</li>
 *     <li> a combination of 4 non-blank UTF8 strings using the delimiter {@link SEMANTIC_INFORMATION_DELIMITER}.
 *     The prefix must be {@link VotingOptionType#NON_BLANK}.</li>
 *     <li>a combination of the prefix {@link VotingOptionType#BLANK} and the string {@link EMPTY_CANDIDATE_POSITION}[position number] using the
 *     delimiter {@link SEMANTIC_INFORMATION_DELIMITER}. The position number must be a non-negative number.</li>
 *     <li>a combination of the prefix {@link VotingOptionType#WRITE_IN} and the string {@link WRITE_IN_POSITION}[position number] using the
 *     delimiter {@link SEMANTIC_INFORMATION_DELIMITER}. The position number must be a non-negative number.</li>
 *     <li>a combination of 9 non-blank UTF8 strings using the delimiter {@link SEMANTIC_INFORMATION_DELIMITER}.
 *     The prefix must be {@link VotingOptionType#NON_BLANK} or {@link VotingOptionType#BLANK}.</li>
 * </ul>
 * @param {string} semanticInformation - the semantic information to validate. Must be non-null.
 * @return {string} - the validated semantic information.
 */
export function validateSemanticInformation(semanticInformation: string): string {
	validateNonBlankUCS(semanticInformation);

	const information: string[] = semanticInformation.split(SEMANTIC_INFORMATION_DELIMITER, -1);
	checkArgument(information.length >= 2, () => `The semantic information should be at least 2 strings concatenated using ${SEMANTIC_INFORMATION_DELIMITER}.`);

	const isValidPrefix: boolean = Object.values(VotingOptionType)
		.filter(votingOptionType => information[0] === votingOptionType)
		.length === 1
	checkArgument(isValidPrefix, () => `The semantic information prefix is not valid. [semanticInformation: ${semanticInformation}]`)
	information.forEach(i => validateNonBlankUCS(i));

	validateSemanticInformationFormat(semanticInformation, information);

	return semanticInformation;
}

/**
 * Validates that the given correctness information is either:
 * <ul>
 *     <li>a valid xml xs:token string.</li>
 *     <li>a combination of the prefix {@link CORRECTNESS_INFORMATION_LIST_PREFIX} or {@link CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} and
 *     a valid xml xs:token string using the delimiter {@link CORRECTNESS_INFORMATION_DELIMITER}.</li>
 * </ul>
 *
 * @param {string} correctnessInformation - the correctness information to validate. Must be non-null.
 * @return {string} - the validated correctness information.
 */
export function validateCorrectnessInformation(correctnessInformation: string): string {
	checkNotNull(correctnessInformation);

	const identifications: string[] = correctnessInformation.split(CORRECTNESS_INFORMATION_DELIMITER, -1);
	checkArgument(identifications.length === 1 || identifications.length === 2,
        () => `The correctness information should be either one identification or one prefix and one identification concatenated using ${CORRECTNESS_INFORMATION_DELIMITER}.`);

	if (identifications.length === 2) {
		const prefix: string = identifications[0];
		checkArgument(prefix === CORRECTNESS_INFORMATION_LIST_PREFIX || prefix === CORRECTNESS_INFORMATION_CANDIDATE_PREFIX,
            () => `The correctness information must have either ${CORRECTNESS_INFORMATION_LIST_PREFIX} or ${CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} as prefix. [prefix: ${prefix}]`);
	}

	identifications.forEach(identification => validateXsToken(identification));

	return correctnessInformation;
}

function validateSemanticInformationFormat(semanticInformation: string, information: string[]) {
	const prefix: string = information[0];

	const listInformationLength: number = 5; // prefix + list description (de, fr, it, rm)
	const isNonBlankList: boolean = prefix == VotingOptionType.NON_BLANK && information.length == listInformationLength;
	const isBlankList: boolean = prefix == VotingOptionType.BLANK && information.length == listInformationLength;

	const candidateInformationLength: number = 4; // prefix + family name + call name + date of birth
	const isCandidate: boolean = prefix == VotingOptionType.NON_BLANK && information.length == candidateInformationLength;

	const positionInformationLength: number = 2; // prefix + position number
	const isBlankPosition: boolean = prefix == VotingOptionType.BLANK && information.length == positionInformationLength;
	const isWriteInPosition: boolean = prefix == VotingOptionType.WRITE_IN && information.length == positionInformationLength;

	const answerInformationLength: number = 9; // prefix + question (de, fr, it, rm) + answer (de, fr, it, rm)
	const isNonBlankAnswer: boolean = prefix == VotingOptionType.NON_BLANK && information.length == answerInformationLength;
	const isBlankAnswer: boolean = prefix == VotingOptionType.BLANK && information.length == answerInformationLength;

	const abstentionInformationLength: number = 3; // prefix + presentation group position + abstention position
	const isAbstention: boolean = prefix == VotingOptionType.ABSTENTION && information.length == abstentionInformationLength;

	checkArgument(isNonBlankList || isBlankList || isCandidate || isBlankPosition || isWriteInPosition || isNonBlankAnswer || isBlankAnswer || isAbstention,
        () => `The semantic information does not conform to any of the expected formats. [semanticInformation: ${semanticInformation}]`);

	if (isBlankPosition) {
		checkArgument(new RegExp(EMPTY_CANDIDATE_POSITION_REGEX).test(information[1]),
            () => `The semantic information of a blank candidate position should be in the format ${VotingOptionType.BLANK}${SEMANTIC_INFORMATION_DELIMITER}${EMPTY_CANDIDATE_POSITION}[position number].`);
	}
	if (isWriteInPosition) {
		checkArgument(new RegExp(WRITE_IN_POSITION_REGEX).test(information[1]),
            () => `The semantic information of a write-in position should be in the format ${VotingOptionType.WRITE_IN}${SEMANTIC_INFORMATION_DELIMITER}${WRITE_IN_POSITION}[position number].`);
	}
	if (isAbstention) {
		checkArgument(new RegExp(PRESENTATION_GROUP_POSITION_REGEX).test(information[1]) && new RegExp(ABSTENTION_POSITION_REGEX).test(information[2]),
            () => `The semantic information of an abstention position should be in the format ${VotingOptionType.ABSTENTION}${SEMANTIC_INFORMATION_DELIMITER}${PRESENTATION_GROUP_POSITION}[position number]${SEMANTIC_INFORMATION_DELIMITER}${ABSTENTION_POSITION}[position number].`);
	}
}
