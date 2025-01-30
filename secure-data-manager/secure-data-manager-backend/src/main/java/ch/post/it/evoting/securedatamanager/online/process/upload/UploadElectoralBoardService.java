/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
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

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoardRepository;
import ch.post.it.evoting.securedatamanager.shared.process.JsonUtils;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentPublicKeysPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.SynchronizeStatus;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

/**
 * Service which uploads files to voter portal after creating the electoral board
 */
@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class UploadElectoralBoardService {

	private static final Logger LOGGER = LoggerFactory.getLogger(UploadElectoralBoardService.class);

	private final ElectoralBoardRepository electoralBoardRepository;
	private final UploadSetupComponentPublicKeysRepository uploadSetupComponentPublicKeysRepository;
	private final SetupComponentPublicKeysPayloadService setupComponentPublicKeysPayloadService;
	private final VerificationCardSetRepository verificationCardSetRepository;
	private final SetupComponentVerificationCardKeystoresPayloadService setupComponentVerificationCardKeystoresPayloadService;

	public UploadElectoralBoardService(
			final VerificationCardSetRepository verificationCardSetRepository,
			final ElectoralBoardRepository electoralBoardRepository,
			final UploadSetupComponentPublicKeysRepository uploadSetupComponentPublicKeysRepository,
			final SetupComponentPublicKeysPayloadService setupComponentPublicKeysPayloadService,
			final SetupComponentVerificationCardKeystoresPayloadService setupComponentVerificationCardKeystoresPayloadService) {
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.electoralBoardRepository = electoralBoardRepository;
		this.uploadSetupComponentPublicKeysRepository = uploadSetupComponentPublicKeysRepository;
		this.setupComponentPublicKeysPayloadService = setupComponentPublicKeysPayloadService;
		this.setupComponentVerificationCardKeystoresPayloadService = setupComponentVerificationCardKeystoresPayloadService;
	}

	/**
	 * Uploads the signed authentication context configuration to the voter portal:
	 * <ul>
	 *     <li>The setup component public keys payload.</li>
	 *     <li>The setup component verification card keystores payloads.</li>
	 * </ul>
	 */
	public void upload(final String electionEventId) {
		validateUUID(electionEventId);

		final ImmutableMap<String, Object> params = ImmutableMap.of(
				JsonConstants.STATUS, Status.SIGNED.name(),
				JsonConstants.SYNCHRONIZED, SynchronizeStatus.PENDING.getIsSynchronized().toString(),
				JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId
		);

		final String documents = electoralBoardRepository.list(params);
		final JsonArray electoralBoards = JsonUtils.getJsonObject(documents).getJsonArray(JsonConstants.RESULT);

		for (int i = 0; i < electoralBoards.size(); i++) {

			final JsonObject electoralBoardsInArray = electoralBoards.getJsonObject(i);
			final String electoralBoardId = electoralBoardsInArray.getString(JsonConstants.ID);
			checkArgument(
					electionEventId.equals(electoralBoardsInArray.getJsonObject(JsonConstants.ELECTION_EVENT).getString(JsonConstants.ID)));

			LOGGER.debug("Uploading the signed authentication context configuration. [electionEventId: {}, electoralBoardId: {}]",
					electionEventId, electoralBoardId);

			uploadSetupComponentPublicKeysPayload(electionEventId);
			uploadSetupComponentVerificationCardKeystoresPayloads(electionEventId);

			final JsonObjectBuilder jsonObjectBuilder = Json.createObjectBuilder();
			jsonObjectBuilder.add(JsonConstants.ID, electoralBoardId);
			jsonObjectBuilder.add(JsonConstants.SYNCHRONIZED, SynchronizeStatus.SYNCHRONIZED.getIsSynchronized().toString());
			jsonObjectBuilder.add(JsonConstants.DETAILS, SynchronizeStatus.SYNCHRONIZED.getStatus());

			try {
				electoralBoardRepository.update(jsonObjectBuilder.build().toString());

				LOGGER.info("The electoral board was uploaded successfully. [electionEventId: {}, electoralBoardId: {}]", electionEventId,
						electoralBoardId);
			} catch (final DatabaseException ex) {
				LOGGER.error(String.format(
						"An error occurred while updating the signed electoral board. [electionEventId: %s, electoralBoardId: %s]",
						electionEventId, electoralBoardId), ex);
			}
		}

	}

	/**
	 * Uploads the setup component public keys payload.
	 *
	 * @param electionEventId the election event id.
	 * @throws IllegalStateException            if an error occurred while verifying the signature of the setup component public keys payload or the
	 *                                          request for uploading the setup component public keys failed.
	 * @throws InvalidPayloadSignatureException if the signature of the setup component public keys payload is invalid.
	 */
	private void uploadSetupComponentPublicKeysPayload(final String electionEventId) {

		LOGGER.info("Uploading setup component public keys payload... [electionEventId: {}]", electionEventId);

		final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload = setupComponentPublicKeysPayloadService.load(electionEventId);

		uploadSetupComponentPublicKeysRepository.upload(setupComponentPublicKeysPayload);
		LOGGER.info("Successfully uploaded setup component public keys payload. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Uploads the setup component verification card keystores payloads.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 * @throws NullPointerException      if the election event id is null.
	 */
	private void uploadSetupComponentVerificationCardKeystoresPayloads(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.info("Uploading setup component verification card keystores payloads... [electionEventId: {}]", electionEventId);

		final ImmutableList<String> verificationCardSetIds = verificationCardSetRepository.findAllVerificationCardSetIdsByStatus(
				electionEventId, Status.SIGNED);

		final ImmutableList<SetupComponentVerificationCardKeystoresPayload> setupComponentVerificationCardKeystoresPayloads =
				verificationCardSetIds.stream()
						.map(verificationCardId -> setupComponentVerificationCardKeystoresPayloadService.load(electionEventId, verificationCardId))
						.collect(toImmutableList());

		setupComponentVerificationCardKeystoresPayloadService.upload(setupComponentVerificationCardKeystoresPayloads);

		LOGGER.info("Successfully uploaded setup component verification card keystores payloads. [electionEventId: {}]", electionEventId);
	}

}
