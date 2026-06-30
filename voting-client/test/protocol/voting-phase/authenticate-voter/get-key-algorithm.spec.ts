/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {getKey} from "../../../../src/protocol/voting-phase/authenticate-voter/get-key.algorithm";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {PrimitivesParams} from "../../../../src/domain/primitives-params.types";
import {parsePrimitivesParams} from "../../../../src/domain/primitives-params-parser";

import authenticateVoterResponseJson from "../../../tools/data/authenticate-voter-response.json";

describe("Get key algorithm", function (): void {

	test("should return a private key", async function (): Promise<void> {
		const primitivesParams: PrimitivesParams = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		);

		const expectedValue: string = "702685025482077123928317819546135299551531909324621732779600918734911638744842147855931607755119208208952484809511944240297850765551093799978393308324896376997748423585840545732570071526856614704738180335133915157522921927176376552950820525636126363520643031835063234661550126556059478169876329113324407107676607207932534029802527062235169185679374658548123117141465115292379074216441127909574740778094820117259699936474719210436242288581964653685844998495538942294567294281422567289585964899395135289987883037395808251954043437525535036485241555451833142537217073214656394324087856572482258198412839536045668743036360994190942267983119535594428307751754512391609184441937504809378665810993765154616872067275616177613356765403329339755300105341619645629813982859951658201840326888383461067970127972880878795308447486738145839316692521896081490896876371196913650079157916424749584733799889352999022160912883467491480272639557"

		const key: ZqElement = await getKey(
			{
				encryptionGroup: primitivesParams.encryptionGroup,
				electionEventId: authenticateVoterResponseJson.voterAuthenticationData.electionEventId,
				verificationCardSetId: authenticateVoterResponseJson.voterAuthenticationData.verificationCardSetId,
				verificationCardId: authenticateVoterResponseJson.verificationCardKeystore.verificationCardId,
				primesMappingTable: primitivesParams.primesMappingTable,
				electionPublicKey: primitivesParams.electionPublicKey,
				choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey
			},
			"ax5tz9giht6dptu3hd4zgj6j",
			authenticateVoterResponseJson.verificationCardKeystore.verificationCardKeystore
		);

		expect(key.value.toString()).toBe(expectedValue);
	}, 30000);

});


