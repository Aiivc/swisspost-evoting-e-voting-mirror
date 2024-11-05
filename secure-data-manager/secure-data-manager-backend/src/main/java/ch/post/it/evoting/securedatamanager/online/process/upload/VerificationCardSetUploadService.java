/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.process.JsonUtils;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.SynchronizeStatus;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

/**
 * Service which will upload the information related to the verification card sets.
 */
@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class VerificationCardSetUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerificationCardSetUploadService.class);

	private final VerificationCardSetRepository verificationCardSetRepository;
	private final SetupComponentCMTablePayloadUploadService setupComponentCMTablePayloadUploadService;
	private final LongVoteCastReturnCodesAllowListUploadService longVoteCastReturnCodesAllowListUploadService;
	private final SetupComponentVoterAuthenticationPayloadUploadService setupComponentVoterAuthenticationPayloadUploadService;

	public VerificationCardSetUploadService(
			final VerificationCardSetRepository verificationCardSetRepository,
			final SetupComponentCMTablePayloadUploadService setupComponentCMTablePayloadUploadService,
			final LongVoteCastReturnCodesAllowListUploadService longVoteCastReturnCodesAllowListUploadService,
			final SetupComponentVoterAuthenticationPayloadUploadService setupComponentVoterAuthenticationPayloadUploadService) {
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.setupComponentCMTablePayloadUploadService = setupComponentCMTablePayloadUploadService;
		this.longVoteCastReturnCodesAllowListUploadService = longVoteCastReturnCodesAllowListUploadService;
		this.setupComponentVoterAuthenticationPayloadUploadService = setupComponentVoterAuthenticationPayloadUploadService;
	}

	/**
	 * Uploads to the voter portal:
	 * <ul>
	 *     <li>the voter information.</li>
	 *     <li>the return codes mapping tables.</li>
	 *     <li>the long Vote Cast Return Codes allow lists.</li>
	 * </ul>
	 */
	public void uploadVerificationCardSets(final String electionEventId) {
		validateUUID(electionEventId);

		final ImmutableMap<String, Object> verificationCardSetsParams = ImmutableMap.of(
				JsonConstants.STATUS, Status.SIGNED.name(),
				JsonConstants.SYNCHRONIZED, SynchronizeStatus.PENDING.getIsSynchronized().toString(),
				JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId
		);

		final String verificationCardSetDocuments = verificationCardSetRepository.list(verificationCardSetsParams);
		final JsonArray verificationCardSets = JsonUtils.getJsonObject(verificationCardSetDocuments).getJsonArray(JsonConstants.RESULT);

		for (int i = 0; i < verificationCardSets.size(); i++) {
			final JsonObject verificationCardSetInArray = verificationCardSets.getJsonObject(i);

			checkArgument(electionEventId.equals(verificationCardSetInArray.getJsonObject(JsonConstants.ELECTION_EVENT).getString(JsonConstants.ID)));

			final String verificationCardSetId = verificationCardSetInArray.getString(JsonConstants.ID);

			LOGGER.debug("Uploading voter authentication... [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
					verificationCardSetId);
			setupComponentVoterAuthenticationPayloadUploadService.upload(electionEventId, verificationCardSetId);

			LOGGER.debug("Uploading return codes mapping table... [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
					verificationCardSetId);
			setupComponentCMTablePayloadUploadService.upload(electionEventId, verificationCardSetId);

			LOGGER.debug("Uploading long Vote Cast Return Codes allow list... [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
					verificationCardSetId);
			longVoteCastReturnCodesAllowListUploadService.upload(electionEventId, verificationCardSetId);

			LOGGER.info("The voting card and verification card sets where successfully uploaded. [electionEventId: {}, verificationCardSetId: {}]",
					electionEventId, verificationCardSetId);

			final JsonObjectBuilder builder = Json.createObjectBuilder();
			builder.add(JsonConstants.ID, verificationCardSetId);
			builder.add(JsonConstants.SYNCHRONIZED, SynchronizeStatus.SYNCHRONIZED.getIsSynchronized().toString());
			builder.add(JsonConstants.DETAILS, SynchronizeStatus.SYNCHRONIZED.getStatus());

			verificationCardSetRepository.update(builder.build().toString());
			LOGGER.info("Changed the state of the verification card set. [verificationCardSetId: {}]", verificationCardSetId);
		}
	}

}
