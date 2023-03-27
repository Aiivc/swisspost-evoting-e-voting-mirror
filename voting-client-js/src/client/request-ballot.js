/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global require */
/* global OV */

const XMLHttpRequest = XMLHttpRequest || require('xhr2');
const primitivesParamsParser = require("../parsers/primitives-params");
const getKeyAlgorithm = require("../algorithm/get-key");
const {validateUUID} = require("../validations/validations");
const deriveCredentialIdAlgorithm = require("../algorithm/derive-credential-id");
const config = require("./config");
const session = require("./session");
const Q = require("q");

module.exports = (function () {
	'use strict';

	const requestBallot = function (startVotingKey) {
		const deferred = Q.defer();

		session('startVotingKey', startVotingKey);

		deriveCredentialIdAlgorithm.deriveCredentialId(
			config('electionEventId'),
			startVotingKey
		).then(credentialId => {
			return fetchBallot(credentialId);
		}).then(response => {
			return response.json();
		}).then(authenticationResponseJson => {
			return processAuthenticationResponse(authenticationResponseJson);
		}).then(processedAuthenticationResponse => {
			deferred.resolve(processedAuthenticationResponse);
		});

		return deferred.promise;
	};

	function fetchBallot(credentialId) {
		const endpoint = config('host') + config('endpoints.authenticate')
			.replace('{electionEventId}', config('electionEventId'))
			.replace('{credentialId}', credentialId);

		return fetch(endpoint,
			{
				method: 'GET',
				headers: {
					'Accept': 'application/json',
					'Content-Type': 'application/json;charset=UTF-8'
				}
			}
		);
	}

	async function processAuthenticationResponse(authenticationResponseJson) {
		session('voterAuthenticationData', authenticationResponseJson.voterAuthenticationData);

		// Primitives params.
		const primitivesParams = primitivesParamsParser.parsePrimitivesParams(authenticationResponseJson);
		session('primitivesParams', primitivesParams);

		// Retrieve the verification card secret key.
		const verificationCardSecretKey = await getKeyAlgorithm.getKey(
			{
				encryptionGroup: primitivesParams.encryptionGroup,
				electionEventId: validateUUID(authenticationResponseJson.voterAuthenticationData.electionEventId),
				verificationCardSetId: authenticationResponseJson.voterAuthenticationData.verificationCardSetId,
				electionPublicKey: primitivesParams.electionPublicKey,
				choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey,
				encodedVotingOptions: primitivesParams.encodedVotingOptions,
				actualVotingOptions: primitivesParams.actualVotingOptions,
				ciSelections: primitivesParams.correctnessInformationSelections,
				ciVotingOptions: primitivesParams.correctnessInformationVotingOptions,
				characterLengthOfTheStartVotingKey: 24
			},
			session('startVotingKey'),
			authenticationResponseJson.verificationCard.verificationCardKeystore,
			authenticationResponseJson.verificationCard.id
		);
		session('verificationCardSecretKey', verificationCardSecretKey);

		return {
			ballot: authenticationResponseJson.ballot,
			ballotTexts: authenticationResponseJson.ballotTexts,
			status: authenticationResponseJson.votingCardState
		};
	}

	return {
		requestBallot: requestBallot,
	};
})();
