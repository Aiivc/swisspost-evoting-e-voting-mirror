/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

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
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.votingserver.common.Constants;
import ch.post.it.evoting.votingserver.processor.ElectionEventEntity;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;

/**
 * Web service for retrieving the short Vote Cast Return Code (in collaboration with the control components).
 */
@RestController
@RequestMapping("api/v1/processor/voting/confirmvote")
public class VoteCastReturnCodeController {

	private static final Logger LOGGER = LoggerFactory.getLogger(VoteCastReturnCodeController.class);

	private final ObjectMapper objectMapper;
	private final ElectionEventService electionEventService;
	private final VoteCastReturnCodeService voteCastReturnCodeService;

	public VoteCastReturnCodeController(
			final ObjectMapper objectMapper,
			final ElectionEventService electionEventService,
			final VoteCastReturnCodeService voteCastReturnCodeService) {
		this.objectMapper = objectMapper;
		this.electionEventService = electionEventService;
		this.voteCastReturnCodeService = voteCastReturnCodeService;
	}

	/**
	 * Retrieves the short Vote Cast Return Code for a given election event id and voting card id using a Confirmation Key.
	 *
	 * @param electionEventId       the election event identifier.
	 * @param verificationCardSetId the verification card set identifier.
	 * @param credentialId          the credential id
	 * @param verificationCardId    the verification card identifier
	 * @param confirmationKeyJson   the confirmation key json.
	 * @return the short Vote Cast Return Code.
	 */
	@PostMapping("electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/credentialId/{credentialId}/verificationcard/{verificationCardId}")
	public VoteCastReturnCodeResponsePayload retrieveShortVoteCastCode(
			@PathVariable(Constants.PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@PathVariable(Constants.PARAMETER_VALUE_VERIFICATION_CARD_SET_ID)
			final String verificationCardSetId,
			@PathVariable(Constants.PARAMETER_VALUE_CREDENTIAL_ID)
			final String credentialId,
			@PathVariable(Constants.PARAMETER_VALUE_VERIFICATION_CARD_ID)
			final String verificationCardId,
			@RequestBody
			final String confirmationKeyJson) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(credentialId);
		validateUUID(verificationCardId);

		final ConfirmationKey confirmationKey = deserializeConfirmationKey(electionEventId, confirmationKeyJson);

		final ContextIds contextIds = confirmationKey.contextIds();
		checkArgument(electionEventId.equals(contextIds.electionEventId()),
				"The request election event id does not match the confirmation key election event id.");
		checkArgument(verificationCardSetId.equals(contextIds.verificationCardSetId()),
				"The request verification card set id does not match the confirmation key verification card set id.");
		checkArgument(verificationCardId.equals(contextIds.verificationCardId()),
				"The request verification card id does not match the confirmation key verification card id.");

		LOGGER.debug("Retrieving Short Vote Cast Code... [contextIds: {}]", contextIds);

		final String voteCastCode = voteCastReturnCodeService.retrieveShortVoteCastCode(confirmationKey);
		return new VoteCastReturnCodeResponsePayload(voteCastCode);
	}

	private ConfirmationKey deserializeConfirmationKey(final String electionEventId, final String confirmationKeyJson) {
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
					.readValue(confirmationKeyJson, ConfirmationKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException("Failed to deserialize confirmation key.", e);
		}
	}
}
