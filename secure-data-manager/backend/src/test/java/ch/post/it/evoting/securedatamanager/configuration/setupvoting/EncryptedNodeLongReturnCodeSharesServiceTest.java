/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.NodeContributionsResponsesService.NodeContributionsChunk;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.PayloadStorageException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.SetupComponentVerificationDataPayloadFileRepository;

@DisplayName("EncryptedNodeLongCodeSharesService")
class EncryptedNodeLongReturnCodeSharesServiceTest {

	private static final String INVALID_UUID = "0123456789abcdef0123456789abcdef";
	private static final String ELECTION_EVENT_ID = "7E6225DF3A10F4A5D63D76EA7E0E7916";
	private static final String VERIFICATION_CARD_SET_ID = "5B78F34995FAE5EA69DBD3A7608F5397";

	private Path testPath;
	private ObjectMapper objectMapper;
	private NodeContributionsChunk nodeContributionsChunk;
	private List<ControlComponentCodeSharesPayload> controlComponentCodeSharesPayloadList;
	private EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService;

	private SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;

	@BeforeEach
	void setup() throws URISyntaxException, IOException, PayloadStorageException {
		prepare("valid");
	}

	private void prepare(final String dataset) throws URISyntaxException, IOException, PayloadStorageException {
		testPath = Paths.get(EncryptedNodeLongReturnCodeSharesService.class.getResource("/encryptedNodeLongCodeSharesServiceTest").toURI());
		objectMapper = DomainObjectMapper.getNewInstance();

		controlComponentCodeSharesPayloadList = objectMapper.readValue(
				testPath.resolve(dataset).resolve("controlComponentCodeSharesPayload.0.json").toFile(), new TypeReference<>() {
				});

		nodeContributionsChunk = new NodeContributionsChunk(controlComponentCodeSharesPayloadList, 0);

		setupComponentVerificationDataPayloadFileRepository = mock(SetupComponentVerificationDataPayloadFileRepository.class);
		final SetupComponentVerificationDataPayload setupComponentVerificationDataPayload = objectMapper.readValue(
				testPath.resolve("setupComponentVerificationDataPayload.0.json").toFile(), SetupComponentVerificationDataPayload.class);
		when(setupComponentVerificationDataPayloadFileRepository.retrieve(anyString(), anyString(), anyInt()))
				.thenReturn(setupComponentVerificationDataPayload);

		encryptedNodeLongReturnCodeSharesService = new EncryptedNodeLongReturnCodeSharesService(setupComponentVerificationDataPayloadFileRepository);
	}

	@Nested
	class ConvertNodeContributionsChunkCall {
		@Test
		@DisplayName("Convert NodeContributionsChunk")
		void convertNodeContributionsChunk() {
			final int expectedNodeSize = 4;
			final int expectedListSize = 3;

			final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk = encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(
					ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, nodeContributionsChunk);

			assertAll(
					() -> assertEquals(ELECTION_EVENT_ID, encryptedNodeLongReturnCodeSharesChunk.getElectionEventId()),
					() -> assertEquals(VERIFICATION_CARD_SET_ID, encryptedNodeLongReturnCodeSharesChunk.getVerificationCardSetId()),
					() -> assertEquals(expectedListSize, encryptedNodeLongReturnCodeSharesChunk.getVerificationCardIds().size(),
							"Verification card ids size"),
					() -> assertEquals(expectedNodeSize, encryptedNodeLongReturnCodeSharesChunk.getNodeReturnCodesValues().size(),
							"Node return codes values size"),
					() -> assertEquals(expectedListSize,
							encryptedNodeLongReturnCodeSharesChunk.getNodeReturnCodesValues().get(0).getExponentiatedEncryptedConfirmationKeys()
									.size(),
							"Exponentiated confirmation key size"),
					() -> assertEquals(expectedListSize,
							encryptedNodeLongReturnCodeSharesChunk.getNodeReturnCodesValues().get(0)
									.getExponentiatedEncryptedPartialChoiceReturnCodes()
									.size(),
							"Exponentiated partial choice return codes size")
			);
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with null inputs throws")
		void convertNodeContributionsChunkWithNullInputs() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(null, VERIFICATION_CARD_SET_ID,
									nodeContributionsChunk)),
					() -> assertThrows(NullPointerException.class,
							() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, null,
									nodeContributionsChunk)),
					() -> assertThrows(NullPointerException.class,
							() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
									null))
			);
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with invalid UUID inputs throws")
		void convertNodeContributionsChunkWithInvalidIds() {
			assertAll(
					() -> assertThrows(IllegalStateException.class,
							() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(INVALID_UUID, VERIFICATION_CARD_SET_ID,
									nodeContributionsChunk)),
					() -> assertThrows(IllegalStateException.class,
							() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, INVALID_UUID,
									nodeContributionsChunk))
			);
		}
	}

	@Nested
	class NodeContributionsChunkConsistencyCheck {

		@Test
		@DisplayName("Convert a NodeContributionsChunk with empty nodeContributions throws")
		void convertNodeContributionsChunkWithEmptyNodeContributions() {
			final NodeContributionsChunk nodeContributionsChunkWithEmptyNodeContributions = new NodeContributionsChunk(List.of(), 0);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunkWithEmptyNodeContributions));

			assertTrue(exception.getMessage().startsWith("No node contributions responses."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with missing node throws")
		void convertNodeContributionsChunkWithMissingNode() {
			final NodeContributionsChunk nodeContributionsChunkWithEmptyNodeContributions = new NodeContributionsChunk(
					List.of(controlComponentCodeSharesPayloadList.get(0),
							controlComponentCodeSharesPayloadList.get(1),
							controlComponentCodeSharesPayloadList.get(3)), 0);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunkWithEmptyNodeContributions));

			assertTrue(exception.getMessage().startsWith("The node ID sequence is incomplete."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with node in wrong order throws")
		void convertNodeContributionsChunkWithWrongNodeOrder() {
			final NodeContributionsChunk nodeContributionsChunkWithWrongNodeOrder = new NodeContributionsChunk(
					List.of(controlComponentCodeSharesPayloadList.get(0),
							controlComponentCodeSharesPayloadList.get(1),
							controlComponentCodeSharesPayloadList.get(3),
							controlComponentCodeSharesPayloadList.get(2)), 0);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunkWithWrongNodeOrder));

			assertTrue(exception.getMessage().startsWith("The node ID sequence is not in the correct order."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with duplicated node throws")
		void convertNodeContributionsChunkWithDuplicateNode() {
			final NodeContributionsChunk nodeContributionsChunkWithDuplicateNode = new NodeContributionsChunk(
					List.of(controlComponentCodeSharesPayloadList.get(0),
							controlComponentCodeSharesPayloadList.get(1),
							controlComponentCodeSharesPayloadList.get(3),
							controlComponentCodeSharesPayloadList.get(3)), 0);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunkWithDuplicateNode));

			assertTrue(exception.getMessage().startsWith("The node ID sequence is not in the correct order."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with incorrect election event id throws")
		void convertNodeContributionsChunkWithInconsistentEeId() throws URISyntaxException, IOException, PayloadStorageException {
			prepare("inconsistent-eeid");
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunk));

			assertTrue(exception.getMessage().startsWith("All return code generation response payloads must be related to the correct "
					+ "election event id, verification card set id and chunkId."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with incorrect verification card set id throws")
		void convertNodeContributionsChunkWithInconsistentVcsId() throws URISyntaxException, IOException, PayloadStorageException {
			prepare("inconsistent-vcsid");
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunk));

			assertTrue(exception.getMessage().startsWith("All return code generation response payloads must be related to the correct "
					+ "election event id, verification card set id and chunkId."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with incorrect chunk id throws")
		void convertNodeContributionsChunkWithInconsistentChunkId() throws URISyntaxException, IOException, PayloadStorageException {
			prepare("inconsistent-chunkid");
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunk));

			assertTrue(exception.getMessage().startsWith("All return code generation response payloads must be related to the correct "
					+ "election event id, verification card set id and chunkId."));
		}

		@Test
		@DisplayName("Convert a NodeContributionsChunk with different verification card list length between ControlComponentCodeShares and SetupComponentVerificationData payloads throws")
		void convertNodeContributionsChunkWithDifferentVcListLength() {

			final GqGroup encryptionGroup = controlComponentCodeSharesPayloadList.get(0).getEncryptionGroup();
			final List<ControlComponentCodeShare> differentChunkCountControlComponentCodeShareList = List.of(
					controlComponentCodeSharesPayloadList.get(0).getControlComponentCodeShares().get(0),
					controlComponentCodeSharesPayloadList.get(0).getControlComponentCodeShares().get(1)
			);

			final List<ControlComponentCodeSharesPayload> differentVcListLengthPayloads = NODE_IDS.stream()
					.map(nodeId -> new ControlComponentCodeSharesPayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, 0, encryptionGroup,
							differentChunkCountControlComponentCodeShareList, nodeId))
					.toList();

			final NodeContributionsChunk nodeContributionsChunkWithDifferentChunkCount = new NodeContributionsChunk(differentVcListLengthPayloads, 0);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunkWithDifferentChunkCount));
			assertTrue(illegalStateException.getMessage().startsWith(
					"The ControlComponentCodeSharesPayload does not have the same verification card ids as the SetupComponentVerificationDataPayload."));
		}

	}

	@Nested
	class SetupComponentVerificationDataPayloadContentConsistencyCheck {
		@Test
		@DisplayName("get a SetupComponentVerificationDataPayloadContent with inconsistent chunk id throws")
		void getSetupComponentWithDifferentChunkId() throws IOException, PayloadStorageException {

			final SetupComponentVerificationDataPayload setupComponentVerificationDataPayloadWrongChunk = objectMapper.readValue(
					testPath.resolve("setupComponentVerificationDataPayload.wrong-chunk.0.json").toFile(),
					SetupComponentVerificationDataPayload.class);
			when(setupComponentVerificationDataPayloadFileRepository.retrieve(anyString(), anyString(), anyInt()))
					.thenReturn(setupComponentVerificationDataPayloadWrongChunk);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunk));
			assertTrue(illegalStateException.getMessage().startsWith("The chunkId in SetupComponentVerificationDataPayload is not correct."));
		}

		@Test
		@DisplayName("get a SetupComponentVerificationDataPayloadContent with inconsistent election event id throws")
		void getSetupComponentWithDifferentElectionEventId() throws IOException, PayloadStorageException {

			final SetupComponentVerificationDataPayload setupComponentVerificationDataPayloadWrongChunk = objectMapper.readValue(
					testPath.resolve("setupComponentVerificationDataPayload.wrong-eeid.0.json").toFile(),
					SetupComponentVerificationDataPayload.class);
			when(setupComponentVerificationDataPayloadFileRepository.retrieve(anyString(), anyString(), anyInt()))
					.thenReturn(setupComponentVerificationDataPayloadWrongChunk);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunk));
			assertTrue(illegalStateException.getMessage().startsWith("The electionEventId in SetupComponentVerificationDataPayload is not correct."));
		}

		@Test
		@DisplayName("get a SetupComponentVerificationDataPayloadContent with inconsistent verification card set id throws")
		void getSetupComponentWithDifferentVerificationCardSetId() throws IOException, PayloadStorageException {

			final SetupComponentVerificationDataPayload setupComponentVerificationDataPayloadWrongChunk = objectMapper.readValue(
					testPath.resolve("setupComponentVerificationDataPayload.wrong-vcsid.0.json").toFile(),
					SetupComponentVerificationDataPayload.class);
			when(setupComponentVerificationDataPayloadFileRepository.retrieve(anyString(), anyString(), anyInt()))
					.thenReturn(setupComponentVerificationDataPayloadWrongChunk);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> encryptedNodeLongReturnCodeSharesService.convertNodeContributionsChunk(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							nodeContributionsChunk));
			assertTrue(illegalStateException.getMessage()
					.startsWith("The verificationCardSetId in SetupComponentVerificationDataPayload is not correct."));
		}
	}
}
