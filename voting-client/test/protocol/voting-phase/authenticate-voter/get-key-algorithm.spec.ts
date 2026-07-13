/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {getKey} from "../../../../src/protocol/voting-phase/authenticate-voter/get-key.algorithm";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {PrimitivesParams} from "../../../../src/domain/primitives-params.types";
import {ElectoralModelContext} from "../../../../src/domain/election/electoral-model-context";
import {parsePrimitivesParams} from "../../../../src/domain/primitives-params-parser";
import {parseElectoralModelContext} from "../../../../src/domain/election/electoral-model-context-parser";

import authenticateVoterResponseJson from "../../../tools/data/authenticate-voter-response.json";

describe("Get key algorithm", function (): void {

	test("should return a private key", async function (): Promise<void> {
		const primitivesParams: PrimitivesParams = parsePrimitivesParams(
			authenticateVoterResponseJson.votingClientPublicKeys,
			authenticateVoterResponseJson.primesMappingTable
		);

		const electoralModelContext: ElectoralModelContext = parseElectoralModelContext(authenticateVoterResponseJson.electoralModelContext);

		const expectedValue: string = "50570170305724825039726454950711839704826819506886166102009684831810516624388409976648762486383986905800619912899735841018041476097224768290658832796200777717794880249418586238189205820306708161464368778917342965208671760167760747454220243155277741122342339521724860680118658180809396957615135541265485911839273631310126880559768326522465236321148179735171648980466151993783335650267966953164469141382284151506135737722148088224335566546129787476126827546495143787815396238697548569829305871713674528194737441265032474568238679829918026929393835734928026292460163396552760627631468508715863648428964169073901882992245789572230766295560213656054235093541156563081695230406503874755832020739676152390607718182458925045884467806635629096716087225368695357474045180665964479738283642474049049218575425936155402744484884912781880553214099826987493955264655327243721371487211677109357906649291310326095774057840128357495667660484";

		const key: ZqElement = await getKey(
			{
				encryptionGroup: primitivesParams.encryptionGroup,
				electionEventId: authenticateVoterResponseJson.voterAuthenticationData.electionEventId,
				verificationCardSetId: authenticateVoterResponseJson.voterAuthenticationData.verificationCardSetId,
				verificationCardId: authenticateVoterResponseJson.verificationCardKeystore.verificationCardId,
				primesMappingTable: primitivesParams.primesMappingTable,
				electoralModelContext: electoralModelContext,
				electionPublicKey: primitivesParams.electionPublicKey,
				choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey
			},
			"uk26mtnia7v693vneavrcy8s",
			authenticateVoterResponseJson.verificationCardKeystore.verificationCardKeystore
		);

		expect(key.value.toString()).toBe(expectedValue);
	}, 30000);

});


