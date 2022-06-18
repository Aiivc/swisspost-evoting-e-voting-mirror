/*
 * (c) Copyright 2022 Swiss Post Ltd
 */

/* global OV */
/* jshint maxlen: 6666 */

const primitivesParamsParser = require("../../src/parsers/primitives-params");
const getKeyAlgorithm = require("../../src/algorithm/get-key");
const authResponse = require("../tools/data/authResponse2.json");

describe('Get key algorithm', function () {

	it('should return a private key', async function () {
		const primitivesParams = primitivesParamsParser.parsePrimitivesParams(authResponse);

		const key = await getKeyAlgorithm.getKey(
			'6ah5rug2hvzuni5hxic7q4le',
			authResponse.verificationCard.verificationCardKeystore,
			authResponse.verificationCard.id,
			{
				electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
				verificationCardSetId: authResponse.authenticationToken.voterInformation.verificationCardSetId,
				electionPublicKey: primitivesParams.electionPublicKey,
				choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey,
				encodedVotingOptions: primitivesParams.encodedVotingOptions,
				actualVotingOptions: primitivesParams.actualVotingOptions
			}
		);

		expect(null).not.toBe(key);
	});

});


