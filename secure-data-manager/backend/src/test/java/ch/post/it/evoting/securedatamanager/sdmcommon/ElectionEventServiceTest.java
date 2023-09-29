/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.securedatamanager.sdmcommon.infrastructure.WebClientFactory;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@DisplayName("An electionEventService")
@ExtendWith(MockitoExtension.class)
class ElectionEventServiceTest {

	private static final Random random = RandomFactory.createRandom();
	private static final String ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);

	private static GqGroup gqGroup;
	@Mock
	private EncryptionParametersPayloadService encryptionParametersPayloadServiceMock;
	@Mock
	private ControlComponentPublicKeysService controlComponentPublicKeysService;
	private ElectionEventService electionEventService;
	@Mock
	private WebClientFactory webClientFactory;

	@BeforeEach
	void setUp() {
		electionEventService = new ElectionEventService(mock(
				ElectionEventRepository.class), webClientFactory, controlComponentPublicKeysService,
				encryptionParametersPayloadServiceMock,
				true);
	}

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationUtils.getGqGroup();
	}

	@DisplayName("executing requestCCKeys(), with an invalid number of keys retrieved, throws an IllegalStateException.")
	@Test
	@SuppressWarnings("unchecked")
	void requestCCKeysInvalidTotalExpectedKeys() throws IOException {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(false);
		when(encryptionParametersPayloadServiceMock.loadEncryptionGroup(any())).thenReturn(gqGroup);

		final List<ControlComponentPublicKeysPayload> controlComponentPublicKeysPayloads = ControlComponentConstants.NODE_IDS.stream()
				.skip(1) // skips the first element to have an invalid number of returned payloads.
				.map(this::createControlComponentPayload)
				.toList();

		final WebClient webClient = mock(WebClient.class);
		final WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
		final WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
		final Flux<ControlComponentPublicKeysPayload> flux = mock(Flux.class);
		final Mono<List<ControlComponentPublicKeysPayload>> mono = mock(Mono.class);
		when(webClientFactory.getWebClient(anyString())).thenReturn(webClient);
		when(webClient.post()).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.accept(any())).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.retrieve()).thenReturn(responseSpec);
		when(requestBodyUriSpec.body(any(), any(Class.class))).thenReturn(requestBodyUriSpec);
		when(responseSpec.bodyToFlux(ControlComponentPublicKeysPayload.class)).thenReturn(flux);
		when(flux.collectList()).thenReturn(mono);
		when(mono.block()).thenReturn(controlComponentPublicKeysPayloads);

		final IllegalStateException illegalStateException =
				assertThrows(IllegalStateException.class, () -> electionEventService.requestCCKeys(ELECTION_EVENT_ID));

		final String expectedMessage = String.format(
				"There number of control component public keys payloads expected is incorrect. [received: %s, expected: %s, electionEventId: %s]",
				controlComponentPublicKeysPayloads.size(), ControlComponentConstants.NODE_IDS.size(), ELECTION_EVENT_ID);

		assertEquals(expectedMessage, Throwables.getRootCause(illegalStateException).getMessage());
	}

	@DisplayName("executing requestCCKeys(), with keys retrieved from invalid nodes, throws an IllegalStateException.")
	@Test
	@SuppressWarnings("unchecked")
	void requestCCKeysInvalidExpectedKeys() {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(false);
		when(encryptionParametersPayloadServiceMock.loadEncryptionGroup(any())).thenReturn(gqGroup);

		final List<ControlComponentPublicKeysPayload> controlComponentPublicKeysPayloads = ControlComponentConstants.NODE_IDS.stream()
				.skip(1)
				.map(this::createControlComponentPayload)
				.collect(Collectors.toList());
		controlComponentPublicKeysPayloads.add(createControlComponentPayload(ControlComponentConstants.NODE_IDS.last()));

		final WebClient webClient = mock(WebClient.class);
		final WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
		final WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
		final Flux<ControlComponentPublicKeysPayload> flux = mock(Flux.class);
		final Mono<List<ControlComponentPublicKeysPayload>> mono = mock(Mono.class);
		when(webClientFactory.getWebClient(anyString())).thenReturn(webClient);
		when(webClient.post()).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.accept(any())).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.retrieve()).thenReturn(responseSpec);
		when(requestBodyUriSpec.body(any(), any(Class.class))).thenReturn(requestBodyUriSpec);
		when(responseSpec.bodyToFlux(ControlComponentPublicKeysPayload.class)).thenReturn(flux);
		when(flux.collectList()).thenReturn(mono);
		when(mono.block()).thenReturn(controlComponentPublicKeysPayloads);

		final IllegalStateException illegalStateException =
				assertThrows(IllegalStateException.class, () -> electionEventService.requestCCKeys(ELECTION_EVENT_ID));

		final String expectedMessage = "The control component public keys payloads node ids do not match the expected node ids.";

		assertTrue(Throwables.getRootCause(illegalStateException).getMessage().startsWith(expectedMessage));
	}

	@DisplayName("executing requestCCKeys(), with already existing keys retrieved, throws an CCKeysAlreadyExistException.")
	@Test
	void requestCCKeysAlreadyExist() {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(true);

		final CCKeysAlreadyExistException ccKeysAlreadyExistException =
				assertThrows(CCKeysAlreadyExistException.class, () -> electionEventService.requestCCKeys(ELECTION_EVENT_ID));

		final String expectedMessage = String.format("The Control Components keys already exist for this election event. [electionEventId: %s]",
				ELECTION_EVENT_ID);

		assertEquals(expectedMessage, Throwables.getRootCause(ccKeysAlreadyExistException).getMessage());
	}

	@DisplayName("executing requestCCKeys(), with valid keys retrieved, does not throw and saves.")
	@Test
	@SuppressWarnings("unchecked")
	void requestCCKeysHappyPath() {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(false);
		when(encryptionParametersPayloadServiceMock.loadEncryptionGroup(any())).thenReturn(gqGroup);

		final List<ControlComponentPublicKeysPayload> controlComponentPublicKeysPayloads = ControlComponentConstants.NODE_IDS.stream()
				.map(this::createControlComponentPayload)
				.collect(Collectors.toList());

		final WebClient webClient = mock(WebClient.class);
		final WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
		final WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
		final Flux<ControlComponentPublicKeysPayload> flux = mock(Flux.class);
		final Mono<List<ControlComponentPublicKeysPayload>> mono = mock(Mono.class);
		when(webClientFactory.getWebClient(anyString())).thenReturn(webClient);
		when(webClient.post()).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.accept(any())).thenReturn(requestBodyUriSpec);
		when(requestBodyUriSpec.retrieve()).thenReturn(responseSpec);
		when(requestBodyUriSpec.body(any(), any(Class.class))).thenReturn(requestBodyUriSpec);
		when(responseSpec.bodyToFlux(ControlComponentPublicKeysPayload.class)).thenReturn(flux);
		when(flux.collectList()).thenReturn(mono);
		when(mono.block()).thenReturn(controlComponentPublicKeysPayloads);

		assertDoesNotThrow(() -> electionEventService.requestCCKeys(ELECTION_EVENT_ID));
		verify(controlComponentPublicKeysService, times(ControlComponentConstants.NODE_IDS.size())).save(any());
	}

	private ControlComponentPublicKeysPayload createControlComponentPayload(final int nodeId) {
		final ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey = SerializationUtils.getPublicKey();
		final ElGamalMultiRecipientPublicKey ccmElectionPublicKey = SerializationUtils.getPublicKey();
		final GroupVector<SchnorrProof, ZqGroup> schnorrProofs = SerializationUtils.getSchnorrProofs(2);
		final ControlComponentPublicKeys controlComponentPublicKeys = new ControlComponentPublicKeys(nodeId, ccrChoiceReturnCodesEncryptionPublicKey,
				schnorrProofs, ccmElectionPublicKey, schnorrProofs);

		return new ControlComponentPublicKeysPayload(gqGroup, ELECTION_EVENT_ID, controlComponentPublicKeys);
	}
}
