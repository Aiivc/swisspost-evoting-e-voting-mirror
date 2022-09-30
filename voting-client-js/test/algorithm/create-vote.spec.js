/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

const createVoteAlgorithm = require('../../src/algorithm/create-vote');
const {ElGamalMultiRecipientPublicKey} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_public_key");
const {ZqGroup} = require("crypto-primitives-ts/lib/cjs/math/zq_group");
const authResponse = require("../tools/data/authResponse.json");
const {getGqGroup, getLargeGqGroup} = require("../tools/data/group-test-data");
const GqGroupGenerator = require("../tools/generators/gq-group-generator");
const ZqGroupGenerator = require("../tools/generators/zq-group-generator");
const {ElGamalMultiRecipientCiphertext} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_ciphertext");
const {ExponentiationProof} = require("crypto-primitives-ts/lib/cjs/zeroknowledgeproofs/exponentiation_proof");
const {PlaintextEqualityProof} = require("crypto-primitives-ts/lib/cjs/zeroknowledgeproofs/plaintext_equality_proof");
const {GroupVector} = require("crypto-primitives-ts/lib/cjs/group_vector");
const {ImmutableBigInteger} = require("crypto-primitives-ts/lib/cjs/immutable_big_integer");
const {GqElement} = require("crypto-primitives-ts/lib/cjs/math/gq_element");
const {deserializeGqGroup} = require("../../src/model/primitives-deserializer");
const primitivesParamsParser = require("../../src/parsers/primitives-params");

describe('Create vote algorithm', function () {
	'use strict';

	const gqGroup = getLargeGqGroup();
	const gqGroupGenerator = new GqGroupGenerator(gqGroup);

	const gqElementsEl = gqGroupGenerator.genRandomGqElements(2);
	const elGamalMultiRecipientPublicKeyEl = new ElGamalMultiRecipientPublicKey(gqElementsEl);

	const gqElementsCcr = gqGroupGenerator.genRandomGqElements(6);
	const elGamalMultiRecipientPublicKeyCcr = new ElGamalMultiRecipientPublicKey(gqElementsCcr);

	const zqGroup = ZqGroup.sameOrderAs(gqGroup);
	const zqGroupGenerator = new ZqGroupGenerator(zqGroup);
	const zqElement = zqGroupGenerator.genRandomZqElementMember();

	const testDataGqGroup = deserializeGqGroup(authResponse.votingClientPublicKeys.encryptionParameters);
	const primitivesParams = primitivesParamsParser.parsePrimitivesParams(authResponse);

	function getCorrectSelection(length) {
		return gqGroupGenerator.genRandomMembers(length).map(member => member.intValue());
	}

	function getEncodedWriteIns(length) {
		return new GroupVector(gqGroupGenerator.genRandomGqElements(length));
	}

	function getSelectedEncodedVotingOptions(votersSelections) {
		return votersSelections.map(prime => {
			const immutablePrime = ImmutableBigInteger.fromNumber(prime);
			return GqElement.fromValue(immutablePrime, testDataGqGroup);
		});
	}

	function runCreateVote(testParameters = {}) {
		return createVoteAlgorithm.createVote(
			{
				electionEventId: testParameters.electionEventId || authResponse.authenticationToken.voterInformation.electionEventId,
				encodedVotingOptions: primitivesParams.encodedVotingOptions,
				actualVotingOptions: primitivesParams.actualVotingOptions,
			},
			testParameters.verificationCardId || authResponse.verificationCard.id,
			testParameters.selectedEncodedVotingOptions || getSelectedEncodedVotingOptions(getCorrectSelection(5)),
			testParameters.encodedWriteIns || getEncodedWriteIns(1),
			testParameters.electionPublicKey || elGamalMultiRecipientPublicKeyEl,
			testParameters.choiceReturnCodesEncryptionPublicKey || elGamalMultiRecipientPublicKeyCcr,
			testParameters.verificationCardSecretKey || zqElement
		);
	}

	it('must create a vote with correct information', function () {
		const createVoteResult = runCreateVote();
		const expectedResultInterface = {
			encryptedVote: ElGamalMultiRecipientCiphertext,
			encryptedPartialChoiceReturnCodes: ElGamalMultiRecipientCiphertext,
			exponentiatedEncryptedVote: ElGamalMultiRecipientCiphertext,
			exponentiationProof: ExponentiationProof,
			plaintextEqualityProof: PlaintextEqualityProof
		};

		Object.keys(expectedResultInterface).forEach(propertyName => {
			const expectedDataType = expectedResultInterface[propertyName];
			expect(createVoteResult[propertyName]).toEqual(jasmine.any(expectedDataType));
		});
	});

	describe('should fail with', function () {
		const otherGqGroup = getGqGroup();
		const otherGqGroupGenerator = new GqGroupGenerator(otherGqGroup);

		const EL_pk_k_id_group_error = "The election public key and the verification card secret key must have the same group order.";
		const EL_pk_p_hat_id_group_error = "The election public key and the selected encoded voting options must have the same group order.";
		const s_id_length_error = "The number of selectable voting options must be greater than zero and less than or" +
			" equal to the maximum value of voting options.";

		it('an election public key and encryption public keys of different groups', function () {
			const differentGroupGqElements = otherGqGroupGenerator.genRandomGqElements(2);
			const differentGroupKey = new ElGamalMultiRecipientPublicKey(differentGroupGqElements);

			expect(() => runCreateVote({electionPublicKey: differentGroupKey}))
				.toThrow(new Error(EL_pk_p_hat_id_group_error));
		});

		it('a verification card secret key from a different group', function () {
			const otherZqGroup = ZqGroup.sameOrderAs(otherGqGroup);
			const otherZqGroupGenerator = new ZqGroupGenerator(otherZqGroup);
			const differentGroupZqElement = otherZqGroupGenerator.genRandomZqElementMember();

			expect(() => runCreateVote({verificationCardSecretKey: differentGroupZqElement}))
				.toThrow(new Error(EL_pk_k_id_group_error));
		});

		it('no selections', function () {
			const emptySelection = getCorrectSelection(0);

			expect(() => runCreateVote({selectedEncodedVotingOptions: getSelectedEncodedVotingOptions(emptySelection)}))
				.toThrow(new Error(s_id_length_error));
		});

		it('more than phi selections', function () {
			const selectionWithMoreThanPhiElements = getCorrectSelection(121);

			expect(() => runCreateVote({selectedEncodedVotingOptions: getSelectedEncodedVotingOptions(selectionWithMoreThanPhiElements)}))
				.toThrow(new Error(s_id_length_error));
		});

		it('duplicate selections', function () {
			const correctSelection = getCorrectSelection(7);
			const selectedEncodedVotingOptions = getSelectedEncodedVotingOptions(correctSelection);
			const selectedEncodedVotingOptionsWithDuplicates = [selectedEncodedVotingOptions[0], ...selectedEncodedVotingOptions];

			expect(() => runCreateVote({selectedEncodedVotingOptions: selectedEncodedVotingOptionsWithDuplicates}))
				.toThrow(new Error("The voter cannot select the same option twice."));
		});

		it('negative selections', function () {
			const correctSelection = getCorrectSelection(6);
			const selectionWithNegativeElements = [-1 * correctSelection[0], correctSelection.slice(1)];

			expect(() => runCreateVote({selectedEncodedVotingOptions: getSelectedEncodedVotingOptions(selectionWithNegativeElements)})).toThrow();
		});

		it('a zero selected', function () {
			const correctSelection = getCorrectSelection(8);
			const selectionWithAZero = [0, ...correctSelection];

			expect(() => runCreateVote({selectedEncodedVotingOptions: getSelectedEncodedVotingOptions(selectionWithAZero)})).toThrow();
		});

		it('more write-ins than election public key elements', function () {
			const writeIns = getEncodedWriteIns(2);
			expect(() => runCreateVote({encodedWriteIns: writeIns})).toThrow();
		});

	});
});


