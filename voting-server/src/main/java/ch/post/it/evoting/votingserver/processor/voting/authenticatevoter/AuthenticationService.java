/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

import java.io.IOException;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;
import ch.post.it.evoting.domain.configuration.VerificationCardKeystore;
import ch.post.it.evoting.votingserver.processor.BallotDataService;
import ch.post.it.evoting.votingserver.processor.SetupComponentPublicKeysService;
import ch.post.it.evoting.votingserver.processor.SetupComponentVerificationCardKeystoreService;
import ch.post.it.evoting.votingserver.processor.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.processor.configuration.setupvoting.VoterAuthenticationDataService;

@Service
public class AuthenticationService {

	private static final String BALLOT = "ballot";
	private static final String BALLOT_TEXTS = "ballotTexts";
	private static final String CI_SELECTIONS = "ciSelections";
	private static final String CI_VOTING_OPTIONS = "ciVotingOptions";
	private static final String VOTING_CARD_STATE = "votingCardState";
	private static final String VERIFICATION_CARD = "verificationCard";
	private static final String ACTUAL_VOTING_OPTIONS = "actualVotingOptions";
	private static final String ENCODED_VOTING_OPTIONS = "encodedVotingOptions";
	private static final String TOTAL_NUMBER_OF_WRITE_INS = "totalNumberOfWriteIns";
	private static final String VOTING_CLIENT_PUBLIC_KEYS = "votingClientPublicKeys";
	private static final String VOTER_AUTHENTICATION_DATA = "voterAuthenticationData";
	private static final String VERIFICATION_CARD_KEYSTORE = "verificationCardKeystore";

	private final ObjectMapper objectMapper;
	private final BallotDataService ballotDataService;
	private final VoterAuthenticationDataService voterAuthenticationDataService;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final SetupComponentVerificationCardKeystoreService setupComponentVerificationCardKeystoreService;

	public AuthenticationService(
			final ObjectMapper objectMapper,
			final BallotDataService ballotDataService,
			final VoterAuthenticationDataService voterAuthenticationDataService,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final SetupComponentVerificationCardKeystoreService setupComponentVerificationCardKeystoreService) {

		this.objectMapper = objectMapper;
		this.ballotDataService = ballotDataService;
		this.voterAuthenticationDataService = voterAuthenticationDataService;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.setupComponentVerificationCardKeystoreService = setupComponentVerificationCardKeystoreService;
	}

	public JsonNode authenticate(final String electionEventId, final String credentialId) throws IOException {
		validateUUID(electionEventId);
		validateUUID(credentialId);

		// Create object response.
		final ObjectNode responseObjectNode = objectMapper.createObjectNode();
		responseObjectNode.put(VOTING_CARD_STATE, "NOT_SENT");

		// Always add the ballot information to the result so that the FE can show the ballot info.
		addBallotAndVerificationData(electionEventId, credentialId, responseObjectNode);

		return responseObjectNode;
	}

	private void addBallotAndVerificationData(final String electionEventId, final String credentialId, final ObjectNode responseObjectNode)
			throws IOException {

		// Get voter authentication data.
		final SetupComponentVoterAuthenticationData voterAuthenticationData = voterAuthenticationDataService.getVoterAuthenticationData(
				electionEventId, credentialId);
		final JsonNode voterAuthenticationDataJson = objectMapper.readTree(objectMapper.writeValueAsString(voterAuthenticationData));

		// Get ballot representation extracting the info from the token.
		final String ballotId = voterAuthenticationData.ballotId();
		final Ballot ballot = ballotDataService.findBallotByElectionEventIdAndBallotId(electionEventId, ballotId);
		final JsonNode ballotJson = objectMapper.readTree(objectMapper.writeValueAsString(ballot));

		// Get ballot texts.
		final JsonNode ballotTextSignatureJson = getBallotTexts(electionEventId, ballotId);

		// Get the verification card keystore.
		final String verificationCardId = voterAuthenticationData.verificationCardId();
		final String verificationCardSetId = voterAuthenticationData.verificationCardSetId();
		final ObjectNode verificationCardJson = getVerificationCardJson(electionEventId, verificationCardSetId, verificationCardId, ballot);

		// Get voting client public keys.
		final JsonNode votingClientPublicKeys = getVotingClientPublicKeysJson(electionEventId);

		responseObjectNode.set(VOTER_AUTHENTICATION_DATA, voterAuthenticationDataJson);
		responseObjectNode.set(BALLOT, ballotJson);
		responseObjectNode.set(BALLOT_TEXTS, ballotTextSignatureJson);
		responseObjectNode.set(VERIFICATION_CARD, verificationCardJson);
		responseObjectNode.set(VOTING_CLIENT_PUBLIC_KEYS, votingClientPublicKeys);
	}

	private JsonNode getBallotTexts(final String electionEventId, final String ballotId) throws JsonProcessingException {
		final String ballotTextJson = ballotDataService.findBallotTextByElectionEventIdAndBallotId(electionEventId, ballotId);
		return objectMapper.readTree(ballotTextJson);
	}

	private ObjectNode getVerificationCardJson(final String electionEventId, final String verificationCardSetId, final String verificationCardId,
			final Ballot ballot) throws JsonProcessingException {

		final VerificationCardKeystore verificationCardKeystore = setupComponentVerificationCardKeystoreService.loadVerificationCardKeystore(
				electionEventId, verificationCardSetId, verificationCardId);
		final JsonNode encodedVotingOptionsJson = objectMapper.readTree(objectMapper.writeValueAsString(ballot.getEncodedVotingOptions()));
		final JsonNode actualVotingOptionsJson = objectMapper.readTree(objectMapper.writeValueAsString(ballot.getActualVotingOptions()));
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);

		final JsonNode ciSelectionsJson = objectMapper.readTree(
				objectMapper.writeValueAsString(combinedCorrectnessInformation.getCorrectnessInformationSelections()));
		final JsonNode ciVotingOptionsJson = objectMapper.readTree(
				objectMapper.writeValueAsString(combinedCorrectnessInformation.getCorrectnessInformationVotingOptions()));
		final ObjectNode verificationCardJson = objectMapper.createObjectNode();
		verificationCardJson.put("id", verificationCardId);
		verificationCardJson.put(VERIFICATION_CARD_KEYSTORE, verificationCardKeystore.verificationCardKeystore());
		verificationCardJson.set(ENCODED_VOTING_OPTIONS, encodedVotingOptionsJson);
		verificationCardJson.set(ACTUAL_VOTING_OPTIONS, actualVotingOptionsJson);
		verificationCardJson.set(CI_SELECTIONS, ciSelectionsJson);
		verificationCardJson.set(CI_VOTING_OPTIONS, ciVotingOptionsJson);
		verificationCardJson.put(TOTAL_NUMBER_OF_WRITE_INS, combinedCorrectnessInformation.getTotalNumberOfWriteInOptions());

		return verificationCardJson;
	}

	private JsonNode getVotingClientPublicKeysJson(final String electionEventId) throws IOException {
		final VotingClientPublicKeys votingClientPublicKeys = setupComponentPublicKeysService.getVotingClientPublicKeys(electionEventId);
		return objectMapper.readTree(objectMapper.writeValueAsString(votingClientPublicKeys));
	}

}
