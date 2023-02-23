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
			{
				encryptionGroup: primitivesParams.encryptionGroup,
				electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
				characterLengthOfTheBallotCastingKey: 9
			},
			'712586677',
			verificationCardSecretKey
		);

		expect('25767044588002308322091813452183312975746858582158879678427740820287637331031864102588844278477758044102655844466817518655084271641' +
			'24703916387757567604574738068168902592963322658554757195061953402246637123784605825838576878151743198882934410680685678190886917682854' +
			'33074278271802224063984550886812514910691863757215897860188409999830582550616981593582914002586120658853869176847742485691270337157816' +
			'68780915233160117022771676415863846419754598041566853851944198590277557184432677643823019300174393767114421956720847568985775450161429' +
			'44068247407442867710334241343565015553613329543663026375869980510644208384118241646059257366224076592073206084343906055995331967589949' +
			'95406305986665472160638849493324743266011079287293597548886686729853736882643896126671435943522217232510519820050163779128398478169823' +
			'4976791118087632346428331584671953209725429368767448813862213981174036290928776980338732349033248958558906278514280374524034')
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
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error(bck_length_error)
			},
			{
				description: "a longer ballot casting key",
				bck: "1234567890",
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error(bck_length_error)
			},
			{
				description: "a zero ballot casting key",
				bck: "000000000",
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error("The ballot casting key must contain one non-zero element")
			},
			{
				description: "a non-numeric ballot casting key",
				bck: "1A3456789",
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error(bck_numeric_error)
			},
			{
				description: "a space starting ballot casting key",
				bck: " 23456789",
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error(bck_numeric_error)
			},
			{
				description: "a space ending ballot casting key",
				bck: "12345678 ",
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error(bck_numeric_error)
			},
			{
				description: "a null ballot casting key",
				bck: null,
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error()
			},
			{
				description: "a null verification card secret key",
				bck: '123456789',
				vcsk: null,
				context: {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error()
			},
			{
				description: "a null encryption params",
				bck: 123456789,
				vcsk: verificationCardSecretKey,
				context: {
					encryptionGroup: null,
					electionEventId: authResponse.authenticationToken.voterInformation.electionEventId,
					characterLengthOfTheBallotCastingKey: 9
				},
				error: new Error()
			}
		];

		parameters.forEach((parameter) => {
			it(parameter.description, function () {
				expect(function () {
					createConfirmMessageAlgorithm.createConfirmMessage(
						parameter.context,
						parameter.bck,
						parameter.vcsk
					)
				}).toThrow(parameter.error);
			});
		});
	});

});


