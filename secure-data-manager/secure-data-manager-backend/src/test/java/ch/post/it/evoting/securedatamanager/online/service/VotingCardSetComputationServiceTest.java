/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.service;

import static ch.post.it.evoting.domain.ElectionSetupUtils.genBallot;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.web.reactive.function.client.WebClient;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationData;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.repository.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.VotingCardSetServiceTestBase;
import ch.post.it.evoting.securedatamanager.shared.service.WebClientFactory;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class VotingCardSetComputationServiceTest extends VotingCardSetServiceTestBase {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final SecureRandom secureRandom = new SecureRandom();

	@InjectMocks
	private VotingCardSetComputationService votingCardSetComputationService;

	@Spy
	// Injected in the service.
	private ExecutorService executorService = Executors.newFixedThreadPool(10);

	@Mock
	private VotingCardSetRepository votingCardSetRepositoryMock;

	@Spy
	// Injected in the service.
	private IdleStatusService idleStatusServiceMock = new IdleStatusService();

	@Mock
	private ConfigurationEntityStatusService configurationEntityStatusServiceMock;

	@Mock
	private EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesServiceMock;

	@Mock
	private SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepositoryMock;

	@Mock
	private SignatureKeystore<Alias> signatureKeystoreService;

	@Mock
	private WebClientFactory webClientFactoryMock;

	private String electionEventId;
	private int numberOfVotingCardSets;
	private List<String> votingCardSetIds;

	@BeforeEach
	void beforeEach() {
		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);

		numberOfVotingCardSets = secureRandom.nextInt(1, 10);
		votingCardSetIds = IntStream.range(0, numberOfVotingCardSets)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();
	}

	@Test
	@DisplayName("compute voting card sets with invalid election event id throws FailedValidationException")
	void computeInvalidParamsThrows() {
		assertThrows(FailedValidationException.class, () -> votingCardSetComputationService.computeVotingCardSets(""));
	}

	@Test
	@DisplayName("compute voting card sets with invalid status transition throws")
	void computeVotingCardSetsInvalidTransitionThrows() throws ResourceNotFoundException {
		when(votingCardSetRepositoryMock.findAllVotingCardSetIdsByStatus(electionEventId, Status.PRECOMPUTED)).thenReturn(votingCardSetIds);

		final Answer<String> verificationCardSetIdSupplier = s -> random.genRandomString(ID_LENGTH, base16Alphabet);
		when(votingCardSetRepositoryMock.getVerificationCardSetId(anyString())).then(verificationCardSetIdSupplier);

		// Mock voting card set json with wrong fromStatus.
		setStatusForVotingCardSetFromRepository(Status.LOCKED.name(), votingCardSetRepositoryMock);

		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> votingCardSetComputationService.computeVotingCardSets(electionEventId));
		final Throwable rootCause = Throwables.getRootCause(exception);
		assertTrue(rootCause instanceof InvalidStatusTransitionException);
		assertEquals("Status LOCKED could not be transitioned to status COMPUTING", rootCause.getMessage());
	}

	@Test
	@DisplayName("compute voting card sets with no card found does nothing")
	void computeVotingCardSetsNoCard() {
		when(votingCardSetRepositoryMock.findAllVotingCardSetIdsByStatus(electionEventId, Status.PRECOMPUTED)).thenReturn(List.of());

		assertDoesNotThrow(() -> votingCardSetComputationService.computeVotingCardSets(electionEventId));
		verify(encryptedLongReturnCodeSharesServiceMock, times(0)).computeGenEncLongCodeShares(eq(electionEventId), anyString(),
				any());
	}

	@Test
	@DisplayName("compute voting card sets with valid input does not throw")
	void computeVotingCardSetsHappyPath() throws ResourceNotFoundException {
		when(votingCardSetRepositoryMock.findAllVotingCardSetIdsByStatus(electionEventId, Status.PRECOMPUTED)).thenReturn(votingCardSetIds);

		final Answer<String> verificationCardSetIdSupplier = s -> random.genRandomString(ID_LENGTH, base16Alphabet);
		when(votingCardSetRepositoryMock.getVerificationCardSetId(anyString())).then(verificationCardSetIdSupplier);

		// Mock voting card set json.
		setStatusForVotingCardSetFromRepository(Status.PRECOMPUTED.name(), votingCardSetRepositoryMock);

		when(setupComponentVerificationDataPayloadFileRepositoryMock.getCount(eq(electionEventId), anyString())).thenReturn(1);
		configureWebClientFactoryMock();

		when(setupComponentVerificationDataPayloadFileRepositoryMock.retrieve(eq(electionEventId), anyString(), anyInt()))
				.then(p -> getSetupComponentVerificationDataPayload(p.getArgument(1)));

		assertDoesNotThrow(() -> votingCardSetComputationService.computeVotingCardSets(electionEventId));
		verify(encryptedLongReturnCodeSharesServiceMock, times(numberOfVotingCardSets)).computeGenEncLongCodeShares(eq(electionEventId), anyString(),
				any());
		verify(configurationEntityStatusServiceMock, times(numberOfVotingCardSets)).update(eq(Status.COMPUTING.name()), anyString(), any());
	}

	private SetupComponentVerificationDataPayload getSetupComponentVerificationDataPayload(final String verificationCardSetId) {
		final String ballotId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final Ballot ballot = genBallot(electionEventId, ballotId);

		final GqGroup gqGroup = new GqGroup(BigInteger.valueOf(11), BigInteger.valueOf(5), BigInteger.valueOf(3));

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);

		final int numberOfVotingCards = 2;
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertextsConfirmationKey = elGamalGenerator.genRandomCiphertextVector(
				numberOfVotingCards, 1);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(
				numberOfVotingCards, combinedCorrectnessInformation.getTotalNumberOfVotingOptions());

		final ElGamalMultiRecipientPublicKey verificationCardPublicKey = new ElGamalMultiRecipientPublicKey(
				GroupVector.of(GqElement.GqElementFactory.fromValue(BigInteger.valueOf(4), gqGroup)));

		final List<SetupComponentVerificationData> setupComponentVerificationData = IntStream.range(0, numberOfVotingCards)
				.mapToObj(i -> {
					final String verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
					return new SetupComponentVerificationData(verificationCardId, verificationCardPublicKey, ciphertexts.get(i),
							ciphertextsConfirmationKey.get(i));
				})
				.toList();

		final List<String> partialChoiceReturnCodesAllowList = IntStream.range(0,
						combinedCorrectnessInformation.getTotalNumberOfVotingOptions() * setupComponentVerificationData.size())
				.mapToObj(Integer::toString)
				.map(value -> value.getBytes(StandardCharsets.UTF_8))
				.map(Base64.getEncoder()::encodeToString)
				.toList();

		final SetupComponentVerificationDataPayload payload = new SetupComponentVerificationDataPayload(electionEventId,
				verificationCardSetId, partialChoiceReturnCodesAllowList, 1, gqGroup, setupComponentVerificationData);
		payload.setSignature(new CryptoPrimitivesSignature(new byte[] {}));

		return payload;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private void configureWebClientFactoryMock() {
		final WebClient webClient = mock(WebClient.class);
		final WebClient.RequestHeadersUriSpec requestHeadersUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
		final WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
		final Flux<Integer> flux = mock(Flux.class);
		final Mono<List<Integer>> mono = mock(Mono.class);
		final List<Integer> broadcastChunkIds = List.of();

		when(webClientFactoryMock.getWebClient(anyString())).thenReturn(webClient);
		when(webClient.get()).thenReturn(requestHeadersUriSpec);
		when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersUriSpec);
		when(requestHeadersUriSpec.accept(any())).thenReturn(requestHeadersUriSpec);
		when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
		when(responseSpec.bodyToFlux(Integer.class)).thenReturn(flux);
		when(flux.collectList()).thenReturn(mono);
		when(mono.block()).thenReturn(broadcastChunkIds);
	}
}
