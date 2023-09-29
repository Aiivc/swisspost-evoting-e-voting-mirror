/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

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

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.Contest;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributes;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionOption;
import ch.post.it.evoting.evotinglibraries.domain.election.Identifier;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.Question;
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

		electionEventId = random.genRandomBase16String(32);
		credentialId = random.genRandomBase16String(32);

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
		doThrow(new VerifyAuthenticationChallengeException(VerifyAuthenticationChallengeStatus.EXTENDED_FACTOR_INVALID, attemptsLeft))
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
		final String derivedAuthenticationChallenge = random.genRandomBase64String(44);
		final BigInteger authenticationNonce = random.genRandomInteger(new BigInteger(TWO_POW_256));

		final AuthenticationChallenge authenticationChallenge = new AuthenticationChallenge(credentialId, derivedAuthenticationChallenge,
				authenticationNonce);

		return new AuthenticateVoterPayload(electionEventId, authenticationChallenge);
	}

	private AuthenticateVoterResponsePayload authenticateVoterResponsePayload() {
		final List<ElectionOption> options = List.of(
				new ElectionOption("B50AE2ACFA2573B9C0A24E7FB483A19C", "E6D91886D8F57596EE31D28949CE477C",
						"Beispielwahl mit Write-Ins-EMPTY_CANDIDATE_POSITION", "677"),
				new ElectionOption("063D85D1B62912592F75FEF637472DBD", "A08FFAFBC80EE0AABC3D0F12512B518D",
						"Beispielwahl mit Write-Ins-WRITE_IN_POSITION", "683"),
				new ElectionOption("E7F2F9C36F0A68B35FED994D9520B5A0", "363A386062069E54E97426C7E3D42935",
						"Rot-Doris-Doris-1961-11-29", "691"),
				new ElectionOption("37A26D34507470892FD0D87928FACD8C", "B4CE5EFC36556EC0AA98702760E493E1",
						"Gelb-Henry-Henry-1954-11-29", "709"));
		final List<ElectionAttributes> attributes = List.of(
				new ElectionAttributes("CF641EC39D9A1E36C0152831E339FF47", "candidates", List.of(), true),
				new ElectionAttributes("363A386062069E54E97426C7E3D42935",
						"b1d85030-9104-48e6-9108-94cf16b8aad8|9bfe1f69-6d35-4966-b281-a5dc39655e3a",
						List.of("CF641EC39D9A1E36C0152831E339FF47", "DCF1074F28742AC2D4100BB23C386C39"), false),
				new ElectionAttributes("B4CE5EFC36556EC0AA98702760E493E1",
						"b1d85030-9104-48e6-9108-94cf16b8aad8|b5c605ec-9398-41d9-b934-006c548381c3",
						List.of("CF641EC39D9A1E36C0152831E339FF47", "8596688335D97699895E93F72A233AC9"), false),
				new ElectionAttributes("E6D91886D8F57596EE31D28949CE477C", "7a31df2c-f3fe-3187-8e3f-a88e31582a64",
						List.of("CF641EC39D9A1E36C0152831E339FF47"), false),
				new ElectionAttributes("A08FFAFBC80EE0AABC3D0F12512B518D", "WRITE_IN_7a31df2c-f3fe-3187-8e3f-a88e31582a64",
						List.of("CF641EC39D9A1E36C0152831E339FF47"), false),
				new ElectionAttributes("DCF1074F28742AC2D4100BB23C386C39", "list_for_9bfe1f69-6d35-4966-b281-a5dc39655e3a", List.of(), false),
				new ElectionAttributes("8596688335D97699895E93F72A233AC9", "list_for_b5c605ec-9398-41d9-b934-006c548381c3", List.of(), false)
		);
		final Question question = new Question(random.genRandomBase16String(32), 1, 1, 1, true, List.of("E6D91886D8F57596EE31D28949CE477C"),
				List.of("A08FFAFBC80EE0AABC3D0F12512B518D"), "CF641EC39D9A1E36C0152831E339FF47", List.of(), "-", false, "-");
		final Contest contest = new Contest(random.genRandomBase16String(32), "Beispielwahl mit Write-Ins", "Beispielwahl mit Write-Ins",
				"b1d85030-9104-48e6-9108-94cf16b8aad8", "listsAndCandidates", true, options, attributes, List.of(question));
		final Ballot ballot = new Ballot(random.genRandomBase16String(32), "ballot_CH_Testurne", "ballot_7228df42-9812-3434-a123-7af149a88672",
				"ballot_1", "UPDATED", new Identifier(electionEventId), List.of(contest));
		final VoterMaterial voterMaterial = new VoterMaterial(ballot, "ballot tests", List.of("1111", "2222", "3333", "4444"), "55555555");

		final VoterAuthenticationData voterAuthenticationData = new VoterAuthenticationData(electionEventId, random.genRandomBase16String(32),
				random.genRandomBase16String(32), random.genRandomBase16String(32), ballot.id(), random.genRandomBase16String(32),
				random.genRandomBase16String(32), credentialId);

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final VotingClientPublicKeys votingClientPublicKeys = new VotingClientPublicKeys(gqGroup, elGamalGenerator.genRandomPublicKey(1),
				elGamalGenerator.genRandomPublicKey(1));

		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final PrimesMappingTableEntry primesMappingTableEntry = new PrimesMappingTableEntry("3",
				PrimeGqElement.PrimeGqElementFactory.fromValue(7, gqGroup), "semantic", "correctness");
		final PrimesMappingTable primesMappingTable = new PrimesMappingTable(gqGroup, GroupVector.of(primesMappingTableEntry));

		return new AuthenticateVoterResponsePayload(VerificationCardState.INITIAL, voterMaterial, voterAuthenticationData, "verification card",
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
