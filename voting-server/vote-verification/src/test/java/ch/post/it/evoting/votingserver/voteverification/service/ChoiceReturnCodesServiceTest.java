/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

import org.junit.jupiter.api.BeforeEach;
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
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.returncodes.ShortChoiceReturnCodeAndComputeResults;
import ch.post.it.evoting.domain.returncodes.VoteAndComputeResults;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentLCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoreEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCOutput;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCAlgorithm;

import retrofit2.Call;
import retrofit2.Response;

@DisplayName("ChoiceReturnCodesService")
@ExtendWith(MockitoExtension.class)
class ChoiceReturnCodesServiceTest {

	private final String tenantId = "100";
	private final String electionEventId = "2ab0f89bb1b242f4be9857fbd1dd6c3d";
	private final String verificationCardId = "de7af86472e409def5263e2fe2002c66";
	private final String verificationCardSetId = "afafa2434e1c4fa691865dfc5ab3a4d4";

	private final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private ExtractCRCAlgorithm mockExtractCRCAlgorithm;
	private ChoiceReturnCodesService choiceReturnCodesService;
	private SetupComponentVerificationCardKeystoreService mockSetupComponentVerificationCardKeystoreService;
	private SignatureKeystore<Alias> mockSignatureKeystoreService;
	private MessageBrokerOrchestratorClient mockMessageBrokerOrchestratorClient;
	private VoteAndComputeResults voteAndComputeResults;

	private static InputStream getResourceAsStream(final String name) {
		return ChoiceReturnCodesServiceTest.class.getResourceAsStream("/choiceReturnCodesServiceTest/" + name);
	}

	@BeforeEach
	void setUp() throws SignatureException, ResourceNotFoundException, IOException {
		mockExtractCRCAlgorithm = mock(ExtractCRCAlgorithm.class);
		mockSetupComponentVerificationCardKeystoreService = mock(SetupComponentVerificationCardKeystoreService.class);
		mockSignatureKeystoreService = mock(SignatureKeystore.class);
		final ElectionEventService mockElectionEventService = mock(ElectionEventService.class);
		final ReturnCodesMappingTableService mockReturnCodesMappingTableService = mock(ReturnCodesMappingTableService.class);
		mockMessageBrokerOrchestratorClient = mock(MessageBrokerOrchestratorClient.class);

		choiceReturnCodesService = new ChoiceReturnCodesService(
				RandomFactory.createRandom(),
				objectMapper,
				mockExtractCRCAlgorithm,
				mockSignatureKeystoreService,
				mockElectionEventService,
				mockReturnCodesMappingTableService,
				mockMessageBrokerOrchestratorClient,
				mockSetupComponentVerificationCardKeystoreService);

		final String dummySignature = "dummySignature";
		when(mockSignatureKeystoreService.generateSignature(any(), any())).thenReturn(dummySignature.getBytes(StandardCharsets.UTF_8));

		final GqGroup gqGroup = new GqGroup(
				new BigInteger(
						"31606433237885519405383729441183080688662764289705190327342088008878711629676225896504335176088709755852679478237760780310318995343498527392328029091305807592186562337009817860340244504833437171641825592186637532503074379020223958447735082663088405625606638198012234536460618298299856200080238171627052497078082962922615280693346381234400767690102293456056255437320503926046841729971418378248657235778109186573840044896993126593320356073011449232963649968895224686784685233077385126624071321496383593673513176774820669067026308224989371149232063959512039643073837004175570933474171448822668392446251062829959510123843"),
				new BigInteger(
						"15803216618942759702691864720591540344331382144852595163671044004439355814838112948252167588044354877926339739118880390155159497671749263696164014545652903796093281168504908930170122252416718585820912796093318766251537189510111979223867541331544202812803319099006117268230309149149928100040119085813526248539041481461307640346673190617200383845051146728028127718660251963023420864985709189124328617889054593286920022448496563296660178036505724616481824984447612343392342616538692563312035660748191796836756588387410334533513154112494685574616031979756019821536918502087785466737085724411334196223125531414979755061921"),
				BigInteger.valueOf(3));
		final ElectionEventEntity electionEventEncryptionParametersEntity = new ElectionEventEntity();
		electionEventEncryptionParametersEntity.setElectionEventId(electionEventId);
		electionEventEncryptionParametersEntity.setEncryptionGroup(objectMapper.writeValueAsBytes(gqGroup));
		when(mockElectionEventService.retrieveElectionEventEntity(electionEventId))
				.thenReturn(electionEventEncryptionParametersEntity);

		final SetupComponentVerificationCardKeystoreEntity setupComponentVerificationCardKeystoreEntity = new SetupComponentVerificationCardKeystoreEntity();
		setupComponentVerificationCardKeystoreEntity.setVerificationCardSetId(verificationCardSetId);
		when(mockSetupComponentVerificationCardKeystoreService.load(electionEventId, verificationCardId))
				.thenReturn(setupComponentVerificationCardKeystoreEntity);

		voteAndComputeResults = objectMapper.readValue(getResourceAsStream("voteAndComputeResults.json"), VoteAndComputeResults.class);
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with valid parameters and happy path")
	void retrieveShortChoiceReturnCodesHappyPath() throws IOException, ResourceNotFoundException, SignatureException {
		// given
		setupMockMessageBrokerOrchestratorClient("partiallyDecryptedEncryptedPCCPayloads/happyPath.json");

		final Call<List<ControlComponentLCCSharePayload>> callMockLongReturnCodesSharePayload = mock(Call.class);
		final List<ControlComponentLCCSharePayload> longReturnCodesSharePayload = Arrays.asList(
				objectMapper.readValue(getResourceAsStream("longReturnCodesSharePayloads.json"), ControlComponentLCCSharePayload[].class));
		final Response<List<ControlComponentLCCSharePayload>> longReturnCodesSuccess = Response.success(longReturnCodesSharePayload);
		when(callMockLongReturnCodesSharePayload.execute()).thenReturn(longReturnCodesSuccess);
		final List<GroupVector<GqElement, GqGroup>> lccShares = choiceReturnCodesService.getLCCShares(longReturnCodesSharePayload);
		when(mockExtractCRCAlgorithm.extractCRC(any(), any())).thenReturn(getExtractCRCOutput(lccShares.get(0).size()));
		when(mockMessageBrokerOrchestratorClient.getLongChoiceReturnCodesContributions(eq(electionEventId), eq(verificationCardSetId),
				eq(verificationCardId), any())).thenReturn(callMockLongReturnCodesSharePayload);

		when(mockSignatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);

		// when
		final ShortChoiceReturnCodeAndComputeResults shortChoiceReturnCodeAndComputeResultsResponse = choiceReturnCodesService.retrieveShortChoiceReturnCodes(
				tenantId, electionEventId, verificationCardId, voteAndComputeResults);

		// then
		verify(mockSetupComponentVerificationCardKeystoreService).load(electionEventId, verificationCardId);
		verify(mockSignatureKeystoreService, atLeast(1)).verifySignature(any(), any(), any(), any());
		verify(mockSignatureKeystoreService).generateSignature(any(), any());

		assertNotNull(shortChoiceReturnCodeAndComputeResultsResponse);
		assertNotNull(shortChoiceReturnCodeAndComputeResultsResponse.getComputationResults());
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with different gqGroups")
	void allGqGroupsAreNotTheSame() throws IOException {
		// given
		setupMockMessageBrokerOrchestratorClient("partiallyDecryptedEncryptedPCCPayloads/gqGroupDifferent.json");

		// when / then
		assertThrows(IllegalStateException.class, () -> choiceReturnCodesService.retrieveShortChoiceReturnCodes(
				tenantId, electionEventId, verificationCardId, voteAndComputeResults), "GqGroup is not identical for all the payloads.");
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with different gqGroups")
	void allContextIdsAreNotTheSame() throws IOException {
		// given
		setupMockMessageBrokerOrchestratorClient("partiallyDecryptedEncryptedPCCPayloads/contextIdsDifferent.json");

		// when / then
		assertThrows(IllegalStateException.class, () -> choiceReturnCodesService.retrieveShortChoiceReturnCodes(
				tenantId, electionEventId, verificationCardId, voteAndComputeResults), "ContextIds are not identical for all the payloads.");
	}

	private void setupMockMessageBrokerOrchestratorClient(final String path) throws IOException {

		final InputStream is = getResourceAsStream(path);
		final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads = Arrays.asList(
				objectMapper.readValue(is, ControlComponentPartialDecryptPayload[].class));
		final Response<List<ControlComponentPartialDecryptPayload>> partiallyDecryptedSuccess = Response.success(
				controlComponentPartialDecryptPayloads);

		final Call<List<ControlComponentPartialDecryptPayload>> callMockControlComponentPartialDecryptPayload = mock(Call.class);
		when(callMockControlComponentPartialDecryptPayload.execute()).thenReturn(partiallyDecryptedSuccess);
		when(mockMessageBrokerOrchestratorClient.getChoiceReturnCodesPartialDecryptContributions(eq(electionEventId), eq(verificationCardSetId),
				eq(verificationCardId), any())).thenReturn(callMockControlComponentPartialDecryptPayload);
	}

	private ExtractCRCOutput getExtractCRCOutput(final int psi) {
		final List<String> shortChoiceReturnCodes = new ArrayList<>();
		for (int i = 0; i < psi; i++) {
			shortChoiceReturnCodes.add("1234");
		}
		return new ExtractCRCOutput(shortChoiceReturnCodes, psi);
	}
}
