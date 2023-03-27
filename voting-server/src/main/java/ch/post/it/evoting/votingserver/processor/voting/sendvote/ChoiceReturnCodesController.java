/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.EncryptedVerifiableVote;
import ch.post.it.evoting.votingserver.common.Constants;
import ch.post.it.evoting.votingserver.processor.ElectionEventEntity;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;

/**
 * Web service for retrieving the short Choice Return Codes (in collaboration with the control components).
 */
@RestController
@RequestMapping("api/v1/processor/voting/sendvote")
public class ChoiceReturnCodesController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ChoiceReturnCodesController.class);

	private final ObjectMapper objectMapper;
	private final ElectionEventService electionEventService;
	private final ChoiceReturnCodesService choiceReturnCodesService;

	public ChoiceReturnCodesController(
			final ObjectMapper objectMapper,
			final ElectionEventService electionEventService,
			final ChoiceReturnCodesService choiceReturnCodesService) {
		this.objectMapper = objectMapper;
		this.electionEventService = electionEventService;
		this.choiceReturnCodesService = choiceReturnCodesService;
	}

	/**
	 * Retrieves the short Choice Return Codes for a given election event id and voting card id using a vote.
	 *
	 * @param electionEventId       the election event identifier.
	 * @param verificationCardSetId the verification card set identifier.
	 * @param credentialId          the credential id
	 * @param verificationCardId    the verification card identifier
	 * @param voteWithBallotIdJson  the vote json containing the ballot id.
	 * @return the short Vote Cast Return Code.
	 */
	@PostMapping("electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/credentialId/{credentialId}/verificationcard/{verificationCardId}")
	public ChoiceReturnCodesResponsePayload retrieveShortChoiceReturnCodes(
			@PathVariable(Constants.PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@PathVariable(Constants.PARAMETER_VALUE_VERIFICATION_CARD_SET_ID)
			final String verificationCardSetId,
			@PathVariable(Constants.PARAMETER_VALUE_CREDENTIAL_ID)
			final String credentialId,
			@PathVariable(Constants.PARAMETER_VALUE_VERIFICATION_CARD_ID)
			final String verificationCardId,
			@RequestBody
			final String voteWithBallotIdJson) throws IOException {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(credentialId);
		validateUUID(verificationCardId);
		checkNotNull(voteWithBallotIdJson);

		// For now the ballot id comes aside the vote.
		final JsonNode voteWithBallotIdNode = objectMapper.readTree(voteWithBallotIdJson);
		final String ballotId = voteWithBallotIdNode.get("ballotId").asText();
		final String encryptedVerifiableVoteJson = voteWithBallotIdNode.get("encryptedVerifiableVote").toString();

		final EncryptedVerifiableVote encryptedVerifiableVote = deserializeEncryptedVerifiableVote(electionEventId, encryptedVerifiableVoteJson);

		final ContextIds contextIds = encryptedVerifiableVote.contextIds();
		checkArgument(electionEventId.equals(contextIds.electionEventId()),
				"The request election event id does not match the voter information election event id.");
		checkArgument(verificationCardSetId.equals(contextIds.verificationCardSetId()),
				"The request verification card set id does not match the confirmation key verification card set id.");
		checkArgument(verificationCardId.equals(contextIds.verificationCardId()),
				"The request verification card id does not match the confirmation key verification card id.");

		LOGGER.debug("Retrieving the short Choice Return Codes... [contextIds: {}]", contextIds);

		return new ChoiceReturnCodesResponsePayload(choiceReturnCodesService.retrieveShortChoiceReturnCodes(encryptedVerifiableVote, ballotId));
	}

	private EncryptedVerifiableVote deserializeEncryptedVerifiableVote(final String electionEventId, final String encryptedVerifiableVoteJson) {
		// Retrieve group data from database.
		final ElectionEventEntity electionEventEntity = electionEventService.retrieveElectionEventEntity(electionEventId);

		final JsonNode encryptionGroupNode;
		try {
			encryptionGroupNode = objectMapper.readTree(electionEventEntity.getEncryptionGroup());
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize encryption group node. [electionEventId: %s]", electionEventId), e);
		}
		// Deserialize it through cache.
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(objectMapper, encryptionGroupNode);

		try {
			return objectMapper.reader()
					.withAttribute("group", encryptionGroup)
					.readValue(encryptedVerifiableVoteJson, EncryptedVerifiableVote.class);
		} catch (final IOException e) {
			throw new UncheckedIOException("Failed to deserialize encrypted verifiable vote.", e);
		}
	}

}
