/*
 * (c) Copyright 2022 Swiss Post Ltd
 */

/* global OV */
/* jshint maxlen: 6666 */

const primitivesParamsParser = require("../../src/parsers/primitives-params")
const createConfirmMessageAlgorithm = require("../../src/algorithm/create-confirm-message");
const authResponse = require('../tools/data/authResponse.json');
const verificationCardSecretKeyBytes = require("../tools/data/verificationCardSecretKeyBytes.json");
const {byteArrayToInteger} = require("crypto-primitives-ts/lib/cjs/conversions");
const {ZqElement} = require("crypto-primitives-ts/lib/cjs/math/zq_element");
const {ZqGroup} = require("crypto-primitives-ts/lib/cjs/math/zq_group");
const {ImmutableUint8Array} = require("crypto-primitives-ts/lib/cjs/immutable_uint8Array");

describe('Create confirm message algorithm', function () {

	const primitivesParams = primitivesParamsParser.parsePrimitivesParams(authResponse);
	const k_id = byteArrayToInteger(ImmutableUint8Array.from(verificationCardSecretKeyBytes));
	const verificationCardSecretKey = ZqElement.create(k_id, ZqGroup.sameOrderAs(primitivesParams.encryptionGroup));

	it('should generate a confirmation key', function () {

		const confirmationKey = createConfirmMessageAlgorithm.createConfirmMessage(
			'123456789',
			verificationCardSecretKey,
			primitivesParams.encryptionGroup
		);

		expect('30237084418607795550482948915455574524324769834759122449417102212937516477418792708418018156588219205751246529019571671217426745923' +
			'78051126083205488054592190381749588984636599639149384618283983925177245295753070304269883566140891342637367591715894046187266523800767' +
			'40702158682388154879087858985367126682180361590884042252325328874022824979185777726761994470786553391585955476294854621228605972848389' +
			'67888551052395294271990169498855482437174480586811553153512999168389726675501161758598750568265332414150322703508972498495118715617854' +
			'8516381523202356041602119393274161291037703559678021554780317421785605212539582308')
			.toBe(confirmationKey.value.toString());
	});

	describe('should fail with', function () {

		const bck_length_error = "The ballot casting key length must be 9";
		const bck_numeric_error = "The ballot casting key must be a numeric value";

		const parameters = [
			{
				description: "a shorter ballot casting key",
				bck: "12345678",
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error(bck_length_error)
			},
			{
				description: "a longer ballot casting key",
				bck: "1234567890",
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error(bck_length_error)
			},
			{
				description: "a zero ballot casting key",
				bck: "000000000",
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error("The ballot casting key must contain one non-zero element")
			},
			{
				description: "a non-numeric ballot casting key",
				bck: "1A3456789",
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error(bck_numeric_error)
			},
			{
				description: "a space starting ballot casting key",
				bck: " 23456789",
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error(bck_numeric_error)
			},
			{
				description: "a space ending ballot casting key",
				bck: "12345678 ",
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error(bck_numeric_error)
			},
			{
				description: "a null ballot casting key",
				bck: null,
				vcsk: verificationCardSecretKey,
				group: primitivesParams.encryptionGroup,
				error: new Error()
			},
			{
				description: "a null verification card secret key",
				bck: 123456789,
				vcsk: null,
				group: primitivesParams.encryptionGroup,
				error: new Error()
			},
			{
				description: "a null encryption params",
				bck: 123456789,
				vcsk: verificationCardSecretKey,
				group: null,
				error: new Error()
			}
		];

		parameters.forEach((parameter) => {
			it(parameter.description, function () {
				expect(function () {
					createConfirmMessageAlgorithm.createConfirmMessage(
						parameter.bck,
						parameter.vcsk,
						parameter.group
					)
				}).toThrow(parameter.error);
			});
		});
	});

});


