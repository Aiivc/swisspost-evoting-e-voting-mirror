/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.returncodes.ShortChoiceReturnCodeAndComputeResults;
import ch.post.it.evoting.domain.returncodes.VoteAndComputeResults;
import ch.post.it.evoting.domain.voting.LongReturnCodesSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.verification.Verification;
import ch.post.it.evoting.votingserver.voteverification.domain.model.verification.VerificationRepository;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCOutput;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCService;

import retrofit2.Call;
import retrofit2.Response;

@DisplayName("ChoiceReturnCodesService")
@ExtendWith(MockitoExtension.class)
class ChoiceReturnCodesServiceTest {

	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private static ExtractCRCService mockExtractCRCService;
	private static ChoiceReturnCodesService choiceReturnCodesService;
	private static VerificationRepository mockVerificationRepository;
	private static SignatureKeystoreService<Alias> mockSignatureKeystoreService;
	private static ElectionEventService mockElectionEventService;
	private static MessageBrokerOrchestratorClient mockMessageBrokerOrchestratorClient;

	private static InputStream getResourceAsStream(final String name) {
		return ChoiceReturnCodesServiceTest.class.getResourceAsStream("/choiceReturnCodesServiceTest/" + name);
	}

	@BeforeAll
	static void setUpAll() {
		mockExtractCRCService = mock(ExtractCRCService.class);
		mockVerificationRepository = mock(VerificationRepository.class);
		mockSignatureKeystoreService = mock(SignatureKeystoreService.class);
		mockElectionEventService = mock(ElectionEventService.class);
		ReturnCodesMappingTableService mockReturnCodesMappingTableService = mock(ReturnCodesMappingTableService.class);
		mockMessageBrokerOrchestratorClient = mock(MessageBrokerOrchestratorClient.class);

		choiceReturnCodesService = new ChoiceReturnCodesService(
				objectMapper,
				mockExtractCRCService,
				mockVerificationRepository,
				mockSignatureKeystoreService,
				mockElectionEventService,
				mockReturnCodesMappingTableService,
				mockMessageBrokerOrchestratorClient
		);
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with valid parameters and happy path")
	void retrieveShortChoiceReturnCodesHappyPath() throws IOException, ResourceNotFoundException, SignatureException {

		final String tenantId = "100";
		final String electionEventId = "2ab0f89bb1b242f4be9857fbd1dd6c3d";
		final String verificationCardId = "de7af86472e409def5263e2fe2002c66";
		final String verificationCardSetId = "afafa2434e1c4fa691865dfc5ab3a4d4";

		final GqGroup gqGroup = new GqGroup(
				new BigInteger(
						"31606433237885519405383729441183080688662764289705190327342088008878711629676225896504335176088709755852679478237760780310318995343498527392328029091305807592186562337009817860340244504833437171641825592186637532503074379020223958447735082663088405625606638198012234536460618298299856200080238171627052497078082962922615280693346381234400767690102293456056255437320503926046841729971418378248657235778109186573840044896993126593320356073011449232963649968895224686784685233077385126624071321496383593673513176774820669067026308224989371149232063959512039643073837004175570933474171448822668392446251062829959510123843"),
				new BigInteger(
						"15803216618942759702691864720591540344331382144852595163671044004439355814838112948252167588044354877926339739118880390155159497671749263696164014545652903796093281168504908930170122252416718585820912796093318766251537189510111979223867541331544202812803319099006117268230309149149928100040119085813526248539041481461307640346673190617200383845051146728028127718660251963023420864985709189124328617889054593286920022448496563296660178036505724616481824984447612343392342616538692563312035660748191796836756588387410334533513154112494685574616031979756019821536918502087785466737085724411334196223125531414979755061921"),
				BigInteger.valueOf(3));

		final Verification verification = new Verification();
		final ElectionEventEntity electionEventEncryptionParametersEntity = new ElectionEventEntity();
		electionEventEncryptionParametersEntity.setElectionEventId(electionEventId);
		electionEventEncryptionParametersEntity.setEncryptionGroup(objectMapper.writeValueAsBytes(gqGroup));

		final String voteAndComputeResultsJson = "voteAndComputeResults.json";
		final String partiallyDecryptedEncryptedPCCPayloadsJson = "partiallyDecryptedEncryptedPCCPayloads.json";
		final String longReturnCodesSharePayloadsJson = "longReturnCodesSharePayloads.json";

		// Convert json to object.
		InputStream is = getResourceAsStream(voteAndComputeResultsJson);
		final VoteAndComputeResults voteAndComputeResults = objectMapper.readValue(is, VoteAndComputeResults.class);

		is = getResourceAsStream(partiallyDecryptedEncryptedPCCPayloadsJson);
		final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads = Arrays.asList(
				objectMapper.readValue(is, PartiallyDecryptedEncryptedPCCPayload[].class));

		is = getResourceAsStream(longReturnCodesSharePayloadsJson);
		final List<LongReturnCodesSharePayload> longReturnCodesSharePayload = Arrays.asList(
				objectMapper.readValue(is, LongReturnCodesSharePayload[].class));

		verification.setVerificationCardSetId(verificationCardSetId);

		/* Expectations */
		when(mockVerificationRepository.findByTenantIdElectionEventIdVerificationCardId(tenantId, electionEventId, verificationCardId))
				.thenReturn(verification);

		when(mockElectionEventService.retrieveElectionEventEncryptionParameters(electionEventId))
				.thenReturn(electionEventEncryptionParametersEntity);

		when(mockSignatureKeystoreService.generateSignature(any(), any())).thenReturn(electionEventId.getBytes(StandardCharsets.UTF_8));
		when(mockSignatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);

		final Call<List<PartiallyDecryptedEncryptedPCCPayload>> callMockPartiallyDecryptedEncryptedPCCPayload = (Call<List<PartiallyDecryptedEncryptedPCCPayload>>) mock(
				Call.class);
		final Response<List<PartiallyDecryptedEncryptedPCCPayload>> partiallyDecryptedSuccess = Response.success(
				partiallyDecryptedEncryptedPCCPayloads);
		when(callMockPartiallyDecryptedEncryptedPCCPayload.execute()).thenReturn(partiallyDecryptedSuccess);

		final Call<List<LongReturnCodesSharePayload>> callMockLongReturnCodesSharePayload = (Call<List<LongReturnCodesSharePayload>>) mock(
				Call.class);
		final Response<List<LongReturnCodesSharePayload>> longReturnCodesSuccess = Response.success(longReturnCodesSharePayload);
		when(callMockLongReturnCodesSharePayload.execute()).thenReturn(longReturnCodesSuccess);

		when(mockMessageBrokerOrchestratorClient.getChoiceReturnCodesPartialDecryptContributions(eq(electionEventId), eq(verificationCardSetId),
				eq(verificationCardId), any())).thenReturn(callMockPartiallyDecryptedEncryptedPCCPayload);

		when(mockMessageBrokerOrchestratorClient.getLongChoiceReturnCodesContributions(eq(electionEventId), eq(verificationCardSetId),
				eq(verificationCardId), any())).thenReturn(callMockLongReturnCodesSharePayload);

		final List<GroupVector<GqElement, GqGroup>> lccShares = choiceReturnCodesService.getLCCShares(longReturnCodesSharePayload);

		when(mockExtractCRCService.extractCRC(any(), any())).thenReturn(getExtractCRCOutput(lccShares.get(0).size()));


		/* Execution */
		final ShortChoiceReturnCodeAndComputeResults shortChoiceReturnCodeAndComputeResultsResponse = choiceReturnCodesService.retrieveShortChoiceReturnCodes(
				tenantId, electionEventId, verificationCardId, voteAndComputeResults);

		/* Verification */
		verify(mockVerificationRepository).findByTenantIdElectionEventIdVerificationCardId(tenantId, electionEventId, verificationCardId);
		verify(mockSignatureKeystoreService, atLeast(1)).verifySignature(any(), any(), any(), any());
		verify(mockSignatureKeystoreService).generateSignature(any(), any());

		assertNotNull(shortChoiceReturnCodeAndComputeResultsResponse);
		assertNotNull(shortChoiceReturnCodeAndComputeResultsResponse.getComputationResults());

	}

	private ExtractCRCOutput getExtractCRCOutput(int psi) {
		final List<String> shortChoiceReturnCodes = new ArrayList<>();
		for (int i = 0; i < psi; i++) {
			shortChoiceReturnCodes.add("1234");
		}
		return new ExtractCRCOutput(shortChoiceReturnCodes, psi);
	}
}
