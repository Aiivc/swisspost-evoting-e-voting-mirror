/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SignatureException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

@DisplayName("EncryptedNodeLongCodeSharesService")
class EncryptedNodeLongReturnCodeSharesServiceTest {

	private static final String WRONG_ID = "0123456789abcdef0123456789abcdef";
	private static final String ELECTION_EVENT_ID = "be658216a38b421b943457846c6a68f9";
	private static final String VERIFICATION_CARD_SET_ID = "28b5c934a7be4ea9abf0171470f6844a";

	private EncryptedNodeLongReturnCodeSharesService encryptedNodeLongReturnCodeSharesService;

	private SignatureKeystore<Alias> sdmSignatureKeystoreServiceSdmConfig;
	private VotingCardSetRepository votingCardSetRepository;

	@BeforeEach
	void setup() throws URISyntaxException {
		prepare("valid");
	}

	private void prepare(final String dataset) throws URISyntaxException {
		final Path path = Paths.get(EncryptedNodeLongReturnCodeSharesService.class.getResource("/encryptedNodeLongCodeSharesServiceTest").toURI())
				.resolve(dataset);
		final PathResolver pathResolver = new PathResolver(path.toString());
		final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final NodeContributionsResponsesFileRepository nodeContributionsResponsesFileRepository = new NodeContributionsResponsesFileRepository(
				objectMapper, pathResolver);
		final NodeContributionsResponsesService nodeContributionsResponsesService = new NodeContributionsResponsesService(
				nodeContributionsResponsesFileRepository);

		sdmSignatureKeystoreServiceSdmConfig = mock(SignatureKeystore.class);
		votingCardSetRepository = mock(VotingCardSetRepository.class);

		encryptedNodeLongReturnCodeSharesService = new EncryptedNodeLongReturnCodeSharesService(nodeContributionsResponsesService,
				sdmSignatureKeystoreServiceSdmConfig, votingCardSetRepository);
	}

	@Test
	@DisplayName("Combine node contributions")
	void combine() throws SignatureException, ResourceNotFoundException {
		final int expectedNodeSize = 4;
		final int expectedListSize = 10;

		when(sdmSignatureKeystoreServiceSdmConfig.verifySignature(any(), any(), any(), any())).thenReturn(true);
		when(votingCardSetRepository.getNumberOfVotingCards(any(), any())).thenReturn(expectedListSize);

		final EncryptedNodeLongReturnCodeShares encryptedNodeLongReturnCodeShares = encryptedNodeLongReturnCodeSharesService.load(ELECTION_EVENT_ID,
				VERIFICATION_CARD_SET_ID);

		assertAll(
				() -> assertEquals(ELECTION_EVENT_ID, encryptedNodeLongReturnCodeShares.getElectionEventId()),
				() -> assertEquals(VERIFICATION_CARD_SET_ID, encryptedNodeLongReturnCodeShares.getVerificationCardSetId()),
				() -> assertEquals(expectedListSize, encryptedNodeLongReturnCodeShares.getVerificationCardIds().size(), "Verification card ids size"),
				() -> assertEquals(expectedNodeSize, encryptedNodeLongReturnCodeShares.getNodeReturnCodesValues().size(),
						"Node return codes values size"),
				() -> assertEquals(expectedListSize,
						encryptedNodeLongReturnCodeShares.getNodeReturnCodesValues().get(0).getExponentiatedEncryptedConfirmationKeys().size(),
						"Exponentiated confirmation key size"),
				() -> assertEquals(expectedListSize,
						encryptedNodeLongReturnCodeShares.getNodeReturnCodesValues().get(0).getExponentiatedEncryptedPartialChoiceReturnCodes()
								.size(),
						"Exponentiated partial choice return codes size")
		);
	}

	@Test
	@DisplayName("Combine node contributions with wrong ids throws")
	void combineWithWrongIds() {
		final String expectedMessage = "No node contributions responses.";

		final IllegalStateException ex1 = assertThrows(IllegalStateException.class,
				() -> encryptedNodeLongReturnCodeSharesService.load(WRONG_ID, VERIFICATION_CARD_SET_ID));
		assertTrue(ex1.getMessage().startsWith(expectedMessage));

		final IllegalStateException ex2 = assertThrows(IllegalStateException.class,
				() -> encryptedNodeLongReturnCodeSharesService.load(ELECTION_EVENT_ID, WRONG_ID));
		assertTrue(ex2.getMessage().startsWith(expectedMessage));
	}

	@Test
	@DisplayName("Combine node contributions with invalid signature checks")
	void combineWithInvalidSignature() throws SignatureException {
		when(sdmSignatureKeystoreServiceSdmConfig.verifySignature(any(), any(), any(), any())).thenReturn(false);

		final IllegalStateException ex1 = assertThrows(IllegalStateException.class,
				() -> encryptedNodeLongReturnCodeSharesService.load(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		assertTrue(ex1.getMessage().startsWith("All return code generation response payloads must have a valid signature."));
	}

	@Test
	@DisplayName("Combine node contributions with different length")
	void combineWithDifferentLengthFromNodes() throws SignatureException, URISyntaxException, ResourceNotFoundException {
		final int expectedListSize = 10;

		prepare("invalid-different-length");
		when(sdmSignatureKeystoreServiceSdmConfig.verifySignature(any(), any(), any(), any())).thenReturn(true);
		when(votingCardSetRepository.getNumberOfVotingCards(any(), any())).thenReturn(expectedListSize);

		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> encryptedNodeLongReturnCodeSharesService.load(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));

		final String errorMessage = String.format(
				"The number of verification card ids does not match the expected number of voting cards for this verification card set ID. [electionEventId: %s, verificationCardSetId: %s, actualVerificationCardSetIdsCount: %s, expectedVerificationCardSetIdsCount: %s]",
				ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, 9, expectedListSize);
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("Combine node contributions with interrupted chunks")
	void combineWithInterruptedChunks() throws SignatureException, URISyntaxException {
		prepare("invalid-interrupted-chunks");
		when(sdmSignatureKeystoreServiceSdmConfig.verifySignature(any(), any(), any(), any())).thenReturn(true);

		final IllegalStateException ex1 = assertThrows(IllegalStateException.class,
				() -> encryptedNodeLongReturnCodeSharesService.load(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		assertTrue(ex1.getMessage().startsWith("The chunk ID sequence is interrupted or incomplete."));
	}
}
