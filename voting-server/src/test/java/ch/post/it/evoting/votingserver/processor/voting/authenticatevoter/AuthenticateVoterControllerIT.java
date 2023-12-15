/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static ch.post.it.evoting.domain.ElectionSetupUtils.genBallot;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.domain.configuration.VerificationCardKeystore;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.votingserver.common.ConfirmationKeyInvalidException;
import ch.post.it.evoting.votingserver.processor.IdentifierValidationService;
import ch.post.it.evoting.votingserver.processor.VerificationCardState;
import ch.post.it.evoting.votingserver.processor.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.processor.voting.AuthenticationChallenge;
import ch.post.it.evoting.votingserver.processor.voting.AuthenticationStep;
import ch.post.it.evoting.votingserver.processor.voting.CredentialIdNotFoundException;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeException;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeOutput.VerifyAuthenticationChallengeStatus;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeService;
import ch.post.it.evoting.votingserver.processor.voting.VoterAuthenticationData;

@WebFluxTest(AuthenticateVoterController.class)
class AuthenticateVoterControllerIT extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final String TWO_POW_256 = "115792089237316195423570985008687907853269984665640564039457584007913129639936";
	private String electionEventId;
	private String credentialId;
	private AuthenticateVoterPayload authenticateVoterPayload;

	@Autowired
	private WebTestClient webTestClient;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private IdentifierValidationService identifierValidationService;

	@MockBean
	private VerifyAuthenticationChallengeService verifyAuthenticationChallengeService;

	@MockBean
	private AuthenticateVoterService authenticateVoterService;

	@BeforeEach
	void setup() {
		reset(identifierValidationService, verifyAuthenticationChallengeService, authenticateVoterService);

		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		credentialId = random.genRandomString(ID_LENGTH, base16Alphabet);

		authenticateVoterPayload = authenticateVoterPayload();
	}

	@Test
	@DisplayName("returns 200 with correct response body")
	void happyPath() throws Exception {
		doNothing().when(identifierValidationService).validateCredentialId(electionEventId, credentialId);

		doNothing()
				.when(verifyAuthenticationChallengeService)
				.verifyAuthenticationChallenge(electionEventId, AuthenticationStep.AUTHENTICATE_VOTER,
						authenticateVoterPayload.authenticationChallenge());

		final String targetUrl = String.format(
				"/api/v1/processor/voting/authenticatevoter/electionevent/%s/credentialId/%s/authenticate", electionEventId, credentialId);

		// Request payload.
		final byte[] authenticateVoterPayloadBytes = objectMapper.writeValueAsBytes(authenticateVoterPayload);

		// Expected response payload.
		final AuthenticateVoterResponsePayload authenticateVoterResponsePayload = authenticateVoterResponsePayload();
		when(authenticateVoterService.retrieveAuthenticateVoterPayload(electionEventId, credentialId))
				.thenReturn(authenticateVoterResponsePayload);

		webTestClient.post().uri(targetUrl)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(authenticateVoterPayloadBytes)
				.exchange()
				.expectStatus().isOk()
				.expectBody().json(objectMapper.writeValueAsString(authenticateVoterResponsePayload));
	}

	@Test
	@DisplayName("returns 401 when verification of authentication challenge fails")
	void verifyAuthenticationChallengeFails() throws Exception {
		doNothing().when(identifierValidationService).validateCredentialId(electionEventId, credentialId);

		final int attemptsLeft = 3;
		doThrow(new VerifyAuthenticationChallengeException(VerifyAuthenticationChallengeStatus.EXTENDED_FACTOR_INVALID, attemptsLeft, "errorMessage"))
				.when(verifyAuthenticationChallengeService)
				.verifyAuthenticationChallenge(electionEventId, AuthenticationStep.AUTHENTICATE_VOTER,
						authenticateVoterPayload.authenticationChallenge());

		final String targetUrl = String.format(
				"/api/v1/processor/voting/authenticatevoter/electionevent/%s/credentialId/%s/authenticate", electionEventId, credentialId);

		// Request payload.
		final byte[] authenticateVoterPayloadBytes = objectMapper.writeValueAsBytes(authenticateVoterPayload);

		// Expected response.
		final ObjectNode errorMessageNode = objectMapper.createObjectNode();
		errorMessageNode.put("errorStatus", VerifyAuthenticationChallengeStatus.EXTENDED_FACTOR_INVALID.name());
		errorMessageNode.put("numberOfRemainingAttempts", attemptsLeft);
		errorMessageNode.put("timestamp", Instant.now().getEpochSecond());

		webTestClient.post().uri(targetUrl)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(authenticateVoterPayloadBytes)
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody().json(errorMessageNode.toString());
	}

	@Test
	@DisplayName("returns 401 when verification corresponding to credential id is not found")
	void credentialIdNotFound() throws Exception {
		doNothing().when(identifierValidationService).validateCredentialId(electionEventId, credentialId);

		doThrow(new CredentialIdNotFoundException("Not found"))
				.when(verifyAuthenticationChallengeService)
				.verifyAuthenticationChallenge(electionEventId, AuthenticationStep.AUTHENTICATE_VOTER,
						authenticateVoterPayload.authenticationChallenge());

		final String targetUrl = String.format(
				"/api/v1/processor/voting/authenticatevoter/electionevent/%s/credentialId/%s/authenticate", electionEventId, credentialId);

		// Request payload.
		final byte[] authenticateVoterPayloadBytes = objectMapper.writeValueAsBytes(authenticateVoterPayload);

		// Expected response.
		final ObjectNode errorMessageNode = objectMapper.createObjectNode();
		errorMessageNode.put("errorStatus", "START_VOTING_KEY_INVALID");

		webTestClient.post().uri(targetUrl)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(authenticateVoterPayloadBytes)
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody().json(errorMessageNode.toString());
	}

	@Test
	@DisplayName("returns 401 when confirmation key is invalid")
	void invalidConfirmationKey() throws Exception {
		doNothing().when(identifierValidationService).validateCredentialId(electionEventId, credentialId);

		final int attemptsLeft = 4;
		doThrow(new ConfirmationKeyInvalidException("Invalid confirmation key.", attemptsLeft))
				.when(verifyAuthenticationChallengeService)
				.verifyAuthenticationChallenge(electionEventId, AuthenticationStep.AUTHENTICATE_VOTER,
						authenticateVoterPayload.authenticationChallenge());

		final String targetUrl = String.format(
				"/api/v1/processor/voting/authenticatevoter/electionevent/%s/credentialId/%s/authenticate", electionEventId, credentialId);

		// Request payload.
		final byte[] authenticateVoterPayloadBytes = objectMapper.writeValueAsBytes(authenticateVoterPayload);

		// Expected response payload.
		final ObjectNode errorMessageNode = objectMapper.createObjectNode();
		errorMessageNode.put("errorStatus", "CONFIRMATION_KEY_INVALID");
		errorMessageNode.put("numberOfRemainingAttempts", attemptsLeft);

		webTestClient.post().uri(targetUrl)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(authenticateVoterPayloadBytes)
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody().json(errorMessageNode.toString());
	}

	private AuthenticateVoterPayload authenticateVoterPayload() {
		final String derivedAuthenticationChallenge = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());
		final BigInteger authenticationNonce = random.genRandomInteger(new BigInteger(TWO_POW_256));

		final AuthenticationChallenge authenticationChallenge = new AuthenticationChallenge(credentialId, derivedAuthenticationChallenge,
				authenticationNonce);

		return new AuthenticateVoterPayload(electionEventId, authenticationChallenge);
	}

	private AuthenticateVoterResponsePayload authenticateVoterResponsePayload() {
		final Ballot ballot = genBallot(electionEventId, random.genRandomString(ID_LENGTH, base16Alphabet));
		final VoterMaterial voterMaterial = new VoterMaterial(ballot, "ballot tests", List.of("1111", "2222", "3333", "4444"), "55555555");

		final VoterAuthenticationData voterAuthenticationData = new VoterAuthenticationData(electionEventId, random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet), random.genRandomString(ID_LENGTH, base16Alphabet), ballot.id(),
				random.genRandomString(ID_LENGTH, base16Alphabet), random.genRandomString(ID_LENGTH, base16Alphabet), credentialId);

		final VerificationCardKeystore verificationCardKeystore = new VerificationCardKeystore(random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(4, base64Alphabet));

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final VotingClientPublicKeys votingClientPublicKeys = new VotingClientPublicKeys(gqGroup, elGamalGenerator.genRandomPublicKey(1),
				elGamalGenerator.genRandomPublicKey(1));

		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final int size = 7;
		final PrimesMappingTable primesMappingTable = genPrimesMappingTable(gqGroup, size);

		return new AuthenticateVoterResponsePayload(VerificationCardState.INITIAL, voterMaterial, voterAuthenticationData, verificationCardKeystore,
				votingClientPublicKeys, primesMappingTable);
	}

	@TestConfiguration
	static class Configuration {

		@Bean
		ObjectMapper authenticateVoterControllerITObjectMapper() {
			return DomainObjectMapper.getNewInstance();
		}
	}
}
