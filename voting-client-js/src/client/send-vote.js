/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* jshint ignore: start */
/* zglobal require */
/* zglobal OV */

const createVoteAlgorithm = require('../algorithm/create-vote');
const writeInToQuadraticResidueAlgorithm = require('../algorithm/write-in-to-quadratic-residue');
const {serializeElGamalCiphertext, serializeExponentiationProof, serializePlaintextEqualityProof} = require("../model/primitives-serializer");
const {GroupVector} = require("crypto-primitives-ts/lib/cjs/group_vector");
const {PrimeGqElement} = require("crypto-primitives-ts/lib/cjs/math/prime_gq_element");
const {validateUUID} = require("../validations/validations");
const {GqElement} = require("crypto-primitives-ts/lib/cjs/math/gq_element");
const {ImmutableBigInteger} = require("crypto-primitives-ts/lib/cjs/immutable_big_integer");
const session = require("./session");

module.exports = (function () {
	'use strict';

	const XMLHttpRequest = XMLHttpRequest || require('xhr2');
	const Q = require('q');
	const config = require('./config.js');
	const session = require('./session.js');

	// lenient json parse
	const jsonparse = function (x) {
		try {
			return JSON.parse(x);
		} catch (ignore) {
			return {};
		}
	};

	// create a vote request

	const createVoteRequest = function (
		selectedEncodedVotingOptionsInt,
		encodedWriteIns,
	) {

		const primitivesParams = session('primitivesParams');
		const encryptionGroup = primitivesParams.encryptionGroup;

		// Selected encoded voting options
		const selectedEncodedVotingOptionList = selectedEncodedVotingOptionsInt.map(function (o) {
			// Avoid type coercion in the voter's selections
			const votersSelection = parseInt(o, 10);
			return PrimeGqElement.fromValue(votersSelection, encryptionGroup);
		});
		const selectedEncodedVotingOptions = GroupVector.from(selectedEncodedVotingOptionList);

		// Write-ins
		const writeInsQuadraticResidues = encodedWriteIns.map(function (o) {
			return writeInToQuadraticResidueAlgorithm.writeInToQuadraticResidue({encryptionGroup: encryptionGroup}, o);
		});
		const writeInsDummies = [];
		const dummyValue = GqElement.fromValue(ImmutableBigInteger.ONE, encryptionGroup);
		for (let i = 0; i < primitivesParams.totalNumberOfWriteIns - writeInsQuadraticResidues.length; i++) {
			writeInsDummies[i] = dummyValue;
		}
		const writeIns = GroupVector.of(...writeInsQuadraticResidues, ...writeInsDummies);

		const createVoteOutput = createVoteAlgorithm.createVote(
			{
				encryptionGroup: encryptionGroup,
				electionEventId: validateUUID(config('electionEventId')),
				numberOfSelectableVotingOptions: primitivesParams.correctnessInformationSelections.length,
				encodedVotingOptions: primitivesParams.encodedVotingOptions,
				actualVotingOptions: primitivesParams.actualVotingOptions
			},
			validateUUID(session('voterAuthenticationData').verificationCardId),
			selectedEncodedVotingOptions,
			writeIns,
			primitivesParams.electionPublicKey,
			primitivesParams.choiceReturnCodesEncryptionPublicKey,
			session('verificationCardSecretKey'),
		);

		// serialize vote elements

		const serializedEncryptedVote = serializeElGamalCiphertext(createVoteOutput.encryptedVote);
		const serializedExponentiatedEncryptedVote = serializeElGamalCiphertext(createVoteOutput.exponentiatedEncryptedVote);
		const serializedEncryptedPartialChoiceReturnCodes = serializeElGamalCiphertext(createVoteOutput.encryptedPartialChoiceReturnCodes);
		const serializedExponentiationProof = serializeExponentiationProof(createVoteOutput.exponentiationProof);
		const serializedPlaintextEqualityProof = serializePlaintextEqualityProof(createVoteOutput.plaintextEqualityProof);

		return {
			ballotId: session('voterAuthenticationData').ballotId,
			encryptedVerifiableVote: {
				contextIds: {
					electionEventId: session('voterAuthenticationData').electionEventId,
					verificationCardSetId: session('voterAuthenticationData').verificationCardSetId,
					verificationCardId: session('voterAuthenticationData').verificationCardId
				},
				encryptedVote: JSON.parse(serializedEncryptedVote),
				exponentiatedEncryptedVote: JSON.parse(serializedExponentiatedEncryptedVote),
				encryptedPartialChoiceReturnCodes: JSON.parse(serializedEncryptedPartialChoiceReturnCodes),
				exponentiationProof: JSON.parse(serializedExponentiationProof),
				plaintextEqualityProof: JSON.parse(serializedPlaintextEqualityProof)
			}
		};
	};

	// process vote

	const processVote = function (deferred, response) {
		try {
			deferred.resolve(response.choiceReturnCodes);
		} catch (e) {
			deferred.reject(e.message);
		}
	};

	// encrypt and send the vote

	const sendVote = function (
		options,
		writeIns,
	) {
		const deferred = Q.defer();

		const voteRequestData = createVoteRequest(
			options,
			writeIns,
		);


		// send vote

		const endpoint = config('endpoints.votes')
			.replace('{electionEventId}', session('voterAuthenticationData').electionEventId)
			.replace('{verificationCardSetId}', session('voterAuthenticationData').verificationCardSetId)
			.replace('{credentialId}', session('voterAuthenticationData').credentialId)
			.replace('{verificationCardId}', session('voterAuthenticationData').verificationCardId);

		const xhr = new XMLHttpRequest();
		xhr.open('POST', config('host') + endpoint);
		xhr.onreadystatechange = function () {
			if (xhr.readyState === 4) {
				if (xhr.status === 200) {
					processVote(deferred, JSON.parse(this.responseText));
				} else {
					let response = jsonparse(this.responseText);
					if (!response || typeof response !== 'object') {
						response = {};
					}
					response.httpStatus = xhr.status;
					response.httpStatusText = xhr.statusText;
					deferred.reject(response);
				}
			}
		};
		xhr.onerror = function () {
			try {
				deferred.reject(xhr.status);
			} catch (e) {
				//This block is intentionally left blank
			}
		};
		xhr.setRequestHeader('Accept', 'application/json');
		xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
		xhr.send(JSON.stringify(voteRequestData));

		return deferred.promise;
	};

	return {
		sendVote: sendVote
	};
})();
