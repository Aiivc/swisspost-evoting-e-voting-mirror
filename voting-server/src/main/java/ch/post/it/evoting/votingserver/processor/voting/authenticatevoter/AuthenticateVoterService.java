/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;
import ch.post.it.evoting.domain.configuration.VerificationCardKeystore;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.processor.BallotData;
import ch.post.it.evoting.votingserver.processor.BallotDataService;
import ch.post.it.evoting.votingserver.processor.SetupComponentPublicKeysService;
import ch.post.it.evoting.votingserver.processor.SetupComponentVerificationCardKeystoreService;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetService;
import ch.post.it.evoting.votingserver.processor.VerificationCardState;
import ch.post.it.evoting.votingserver.processor.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.processor.configuration.setupvoting.VoterAuthenticationDataService;
import ch.post.it.evoting.votingserver.processor.voting.VoterAuthenticationData;

@Service
public class AuthenticateVoterService {

	private static final String CI_SELECTIONS = "ciSelections";
	private static final String CI_VOTING_OPTIONS = "ciVotingOptions";
	private static final String ACTUAL_VOTING_OPTIONS = "actualVotingOptions";
	private static final String SEMANTIC_INFORMATION = "semanticInformation";
	private static final String ENCODED_VOTING_OPTIONS = "encodedVotingOptions";
	private static final String TOTAL_NUMBER_OF_WRITE_INS = "totalNumberOfWriteIns";
	private static final String VERIFICATION_CARD_KEYSTORE = "verificationCardKeystore";

	private final ObjectMapper objectMapper;
	private final BallotDataService ballotDataService;
	private final VerificationCardService verificationCardService;

	private final VerificationCardSetService verificationCardSetService;
	private final VoterAuthenticationDataService voterAuthenticationDataService;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final SetupComponentVerificationCardKeystoreService setupComponentVerificationCardKeystoreService;

	public AuthenticateVoterService(
			final ObjectMapper objectMapper,
			final BallotDataService ballotDataService,
			final VerificationCardService verificationCardService,
			final VoterAuthenticationDataService voterAuthenticationDataService,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final SetupComponentVerificationCardKeystoreService setupComponentVerificationCardKeystoreService,
			final VerificationCardSetService verificationCardSetService) {
		this.objectMapper = objectMapper;
		this.ballotDataService = ballotDataService;
		this.verificationCardService = verificationCardService;
		this.verificationCardSetService = verificationCardSetService;
		this.voterAuthenticationDataService = voterAuthenticationDataService;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.setupComponentVerificationCardKeystoreService = setupComponentVerificationCardKeystoreService;
	}

	/**
	 * Returns the {@code AuthenticateVoterResponsePayload} containing the necessary data.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param credentialId    the credential id.    Must be non-null and a valid UUID.
	 * @return the payload containing the necessary data. It's content varies depending on if a re-login is performed or not.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws FailedValidationException if the {@code electionEventId} is invalid.
	 */
	public AuthenticateVoterResponsePayload retrieveAuthenticateVoterPayload(final String electionEventId, final String credentialId) {
		validateUUID(credentialId);
		validateUUID(electionEventId);

		// Construct response VoterAuthenticationData, which does not contain the baseAuthenticationChallenge.
		final SetupComponentVoterAuthenticationData setupComponentVoterAuthenticationData = voterAuthenticationDataService.getVoterAuthenticationData(
				electionEventId, credentialId);

		final String verificationCardSetId = setupComponentVoterAuthenticationData.verificationCardSetId();
		final String verificationCardId = setupComponentVoterAuthenticationData.verificationCardId();
		final String ballotId = setupComponentVoterAuthenticationData.ballotId();
		final String votingCardSetId = setupComponentVoterAuthenticationData.votingCardSetId();
		final String ballotBoxId = setupComponentVoterAuthenticationData.ballotBoxId();
		final String votingCardId = setupComponentVoterAuthenticationData.votingCardId();
		final VoterAuthenticationData voterAuthenticationData = new VoterAuthenticationData(electionEventId, verificationCardSetId, votingCardSetId,
				ballotBoxId, ballotId, verificationCardId, votingCardId, credentialId);

		// Construct authenticate voter response payload depending on the verification card state (re-login).
		final VerificationCardState verificationCardState = verificationCardService.getVerificationCardState(credentialId);

		return switch (verificationCardState) {
			case INITIAL -> {
				final BallotData ballotData = ballotDataService.getBallotData(electionEventId, ballotId);
				final String verificationCardJson = getVerificationCardJson(electionEventId, verificationCardSetId, verificationCardId,
						ballotData.ballot());
				final VotingClientPublicKeys votingClientPublicKeys = setupComponentPublicKeysService.getVotingClientPublicKeys(electionEventId);
				final VoterMaterial voterMaterial = new VoterMaterial(ballotData.ballot(), ballotData.ballotTextsJson());

				final PrimesMappingTable primesMappingTable = getPrimesMappingTable(verificationCardSetId);

				yield new AuthenticateVoterResponsePayload(verificationCardState, voterMaterial, voterAuthenticationData, verificationCardJson,
						votingClientPublicKeys, primesMappingTable);
			}
			case SENT -> {
				final BallotData ballotData = ballotDataService.getBallotData(electionEventId, ballotId);
				final String verificationCardJson = getVerificationCardJson(electionEventId, verificationCardSetId, verificationCardId,
						ballotData.ballot());
				final VotingClientPublicKeys votingClientPublicKeys = setupComponentPublicKeysService.getVotingClientPublicKeys(electionEventId);

				final List<String> shortChoiceReturnCodes = verificationCardService.getShortChoiceReturnCodes(credentialId);
				final VoterMaterial voterMaterial = new VoterMaterial(ballotData.ballot(), ballotData.ballotTextsJson(), shortChoiceReturnCodes);

				final PrimesMappingTable primesMappingTable = getPrimesMappingTable(verificationCardSetId);

				yield new AuthenticateVoterResponsePayload(verificationCardState, voterMaterial, voterAuthenticationData, verificationCardJson,
						votingClientPublicKeys, primesMappingTable);
			}
			case CONFIRMED -> {
				final VoterMaterial voterMaterial = new VoterMaterial(verificationCardService.getShortVoteCastReturnCode(credentialId));

				yield new AuthenticateVoterResponsePayload(verificationCardState, voterMaterial);
			}
			default -> throw new IllegalStateException(
					String.format("Invalid verification card state. [verificationCardId: %s, verificationCardState: %s]", verificationCardId,
							verificationCardState));
		};
	}

	private String getVerificationCardJson(final String electionEventId, final String verificationCardSetId, final String verificationCardId,
			final Ballot ballot) {

		final VerificationCardKeystore verificationCardKeystore = setupComponentVerificationCardKeystoreService.loadVerificationCardKeystore(
				electionEventId, verificationCardSetId, verificationCardId);

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId);

		final JsonNode encodedVotingOptionsJson;
		final JsonNode actualVotingOptionsJson;
		final JsonNode semanticInformationJson;
		final JsonNode ciSelectionsJson;
		final JsonNode ciVotingOptionsJson;
		try {
			encodedVotingOptionsJson = objectMapper.readTree(objectMapper.writeValueAsString(ballot.getEncodedVotingOptions()));
			actualVotingOptionsJson = objectMapper.readTree(objectMapper.writeValueAsString(ballot.getActualVotingOptions()));
			semanticInformationJson = objectMapper.readTree(objectMapper.writeValueAsString(ballot.getSemanticInformation()));

			ciSelectionsJson = objectMapper.readTree(
					objectMapper.writeValueAsString(verificationCardSetEntity.getCiSelections()));
			ciVotingOptionsJson = objectMapper.readTree(
					objectMapper.writeValueAsString(verificationCardSetEntity.getPrimesMappingTable().getCiVotingOptions()));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to create verification card data nodes.", e);
		}

		final ObjectNode verificationCardNode = objectMapper.createObjectNode();
		verificationCardNode.put("id", verificationCardId);
		verificationCardNode.put(VERIFICATION_CARD_KEYSTORE, verificationCardKeystore.verificationCardKeystore());
		verificationCardNode.set(ENCODED_VOTING_OPTIONS, encodedVotingOptionsJson);
		verificationCardNode.set(ACTUAL_VOTING_OPTIONS, actualVotingOptionsJson);
		verificationCardNode.set(SEMANTIC_INFORMATION, semanticInformationJson);
		verificationCardNode.set(CI_SELECTIONS, ciSelectionsJson);
		verificationCardNode.set(CI_VOTING_OPTIONS, ciVotingOptionsJson);
		verificationCardNode.put(TOTAL_NUMBER_OF_WRITE_INS, String.valueOf(getTotalNumberOfWriteIns(verificationCardSetEntity)));

		return verificationCardNode.toString();
	}

	private PrimesMappingTable getPrimesMappingTable(final String verificationCardSetId) {
		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId);
		return verificationCardSetEntity.getPrimesMappingTable();
	}

	private int getTotalNumberOfWriteIns(final VerificationCardSetEntity verificationCardSetEntity) {
		final GqGroup encryptionGroup = verificationCardSetEntity.getElectionEventEntity().getEncryptionGroup();
		final byte[] listOfWriteInOptionsBytes = verificationCardSetEntity.getListOfWriteInOptions();
		try {
			return objectMapper.reader().withAttribute("group", encryptionGroup).readValue(listOfWriteInOptionsBytes, List.class).size();
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize list of write in options. [verificationCardSetId: %s]",
					verificationCardSetEntity.getVerificationCardSetId()), e);
		}
	}

}
