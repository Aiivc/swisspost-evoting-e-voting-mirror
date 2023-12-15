/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.shared.domain.CCKeysAlreadyExistException;
import ch.post.it.evoting.securedatamanager.shared.repository.ElectionEventRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@DisplayName("An electionEventService")
@ExtendWith(MockitoExtension.class)
class ElectionEventServiceTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String ELECTION_EVENT_ID = random.genRandomString(ID_LENGTH, base16Alphabet);

	private static GqGroup gqGroup;
	@Mock
	private ElectionEventContextPayloadService electionEventContextPayloadService;
	@Mock
	private ControlComponentPublicKeysService controlComponentPublicKeysService;
	private ElectionEventService electionEventService;
	@Mock
	private WebClientFactory webClientFactory;

	@BeforeEach
	void setUp() {
		electionEventService = new ElectionEventService(mock(ElectionEventRepository.class), webClientFactory, controlComponentPublicKeysService,
				electionEventContextPayloadService, true);
	}

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationUtils.getGqGroup();
	}

	@DisplayName("executing requestCCKeys(), with an invalid number of keys retrieved, throws an IllegalStateException.")
	@Test
	@SuppressWarnings("unchecked")
	void requestCCKeysInvalidTotalExpectedKeys() {

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(false);
		when(electionEventContextPayloadService.load(anyString())).thenReturn(createElectionEventContextPayload(ELECTION_EVENT_ID, gqGroup));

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
		when(electionEventContextPayloadService.load(anyString())).thenReturn(createElectionEventContextPayload(ELECTION_EVENT_ID, gqGroup));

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
		when(electionEventContextPayloadService.load(anyString())).thenReturn(createElectionEventContextPayload(ELECTION_EVENT_ID, gqGroup));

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

	public static ElectionEventContextPayload createElectionEventContextPayload(final String electionEventId, final GqGroup gqGroup) {
		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, 2)
				.mapToObj(i -> {
					final String verificationCardSetId = random.genRandomString(Constants.ID_LENGTH, base16Alphabet);
					final String verificationCardSetAlias = verificationCardSetId + "_alias";
					final String verificationCardSetDescription = verificationCardSetId + "_description";
					final String ballotBoxId = random.genRandomString(Constants.ID_LENGTH, base16Alphabet);
					final LocalDateTime ballotBoxStartTime = LocalDateTime.now();
					final LocalDateTime ballotBoxFinishTime = ballotBoxStartTime.plusDays(1);

					final PrimesMappingTable primesMappingTable = genPrimesMappingTable(gqGroup, 1);

					final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions = new PrimesMappingTableAlgorithms().getWriteInEncodedVotingOptions(
							primesMappingTable);

					return new VerificationCardSetContext.Builder()
							.setVerificationCardSetId(verificationCardSetId)
							.setVerificationCardSetAlias(verificationCardSetAlias)
							.setVerificationCardSetDescription(verificationCardSetDescription)
							.setBallotBoxId(ballotBoxId)
							.setBallotBoxStartTime(ballotBoxStartTime)
							.setBallotBoxFinishTime(ballotBoxFinishTime)
							.setTestBallotBox(true)
							.setNumberOfVotingCards(10)
							.setGracePeriod(900)
							.setPrimesMappingTable(primesMappingTable)
							.setListOfWriteInOptions(listOfWriteInOptions).build();
				})
				.toList();

		final String electionEventAlias = electionEventId + "_alias";
		final String electionEventDescription = electionEventId + "_description";
		final LocalDateTime startTime = LocalDateTime.now().minusMinutes(15);
		final LocalDateTime finishTime = startTime.plusWeeks(1);

		final ElectionEventContext electionEventContext = new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription,
				verificationCardSetContexts, startTime, finishTime);

		return new ElectionEventContextPayload(gqGroup, electionEventContext);
	}
}
