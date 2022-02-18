/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.config.commons.utils.JsonUtils;
import ch.post.it.evoting.securedatamanager.services.application.exception.DatabaseException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.SynchronizeStatus;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electionevent.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electoralauthority.ElectoralAuthorityRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electoralauthority.ElectoralAuthorityUploadRepository;

/**
 * Service which uploads files to voter portal after creating the electoral authorities
 */
@Service
public class ElectoralAuthoritiesUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralAuthoritiesUploadService.class);

	private static final String CONSTANT_AUTHENTICATION_CONTEXT_DATA = "authenticationContextData";

	private static final String CONSTANT_ELECTION_PUBLIC_KEY = "electionPublicKey";

	private static final String CONSTANT_AUTHENTICATION_VOTER_DATA = "authenticationVoterData";

	private static final String NULL_ELECTION_EVENT_ID = "";

	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	@Autowired
	private ElectoralAuthorityUploadRepository electoralAuthorityUploadRepository;

	@Autowired
	private PathResolver pathResolver;

	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * Uploads the available electoral authorities texts to the voter portal.
	 */
	public void uploadSynchronizableElectoralAuthorities(final String electionEvent) throws IOException {

		final Map<String, Object> params = new HashMap<>();
		addSigned(params);
		addPendingToSynchronize(params);

		if (thereIsAnElectionEventIdAsAParameter(electionEvent)) {
			addElectionEventId(electionEvent, params);
		}

		final String documents = electoralAuthorityRepository.list(params);
		final JsonArray electoralAuthorities = JsonUtils.getJsonObject(documents).getJsonArray(JsonConstants.RESULT);

		for (int i = 0; i < electoralAuthorities.size(); i++) {

			final JsonObject electoralAuthoritiesInArray = electoralAuthorities.getJsonObject(i);
			final String electoralAuthorityId = electoralAuthoritiesInArray.getString(JsonConstants.ID);
			final String electionEventId = electoralAuthoritiesInArray.getJsonObject(JsonConstants.ELECTION_EVENT).getString(JsonConstants.ID);

			final JsonObject eEvent = JsonUtils.getJsonObject(electionEventRepository.find(electionEventId));
			final JsonObject adminBoard = eEvent.getJsonObject(JsonConstants.ADMINISTRATION_AUTHORITY);

			final String adminBoardId = adminBoard.getString(JsonConstants.ID);

			LOGGER.info("Uploading the signed authentication context configuration");
			final boolean authResult = uploadAuthenticationContextData(electionEventId, adminBoardId);

			LOGGER.info("Uploading the signed election information context configuration");
			final boolean eiResult = uploadElectionInformationData(electionEventId, adminBoardId);

			LOGGER.info("Uploading the signed election public key");
			final boolean electionPublicKeyUploadResult = uploadElectionPublicKey(electionEventId, electoralAuthorityId, adminBoardId);

			final JsonObjectBuilder jsonObjectBuilder = Json.createObjectBuilder();
			if (authResult && eiResult && electionPublicKeyUploadResult) {

				LOGGER.info("Changing the status of the electoral authority");
				jsonObjectBuilder.add(JsonConstants.ID, electoralAuthorityId);
				jsonObjectBuilder.add(JsonConstants.SYNCHRONIZED, SynchronizeStatus.SYNCHRONIZED.getIsSynchronized().toString());
				jsonObjectBuilder.add(JsonConstants.DETAILS, SynchronizeStatus.SYNCHRONIZED.getStatus());
				LOGGER.info("The electoral authority was uploaded successfully");
			} else {
				LOGGER.error("An error occurred while uploading the signed electoral authority");
				jsonObjectBuilder.add(JsonConstants.ID, electoralAuthorityId);
				jsonObjectBuilder.add(JsonConstants.DETAILS, SynchronizeStatus.FAILED.getStatus());

			}

			try {
				electoralAuthorityRepository.update(jsonObjectBuilder.build().toString());
			} catch (final DatabaseException ex) {
				LOGGER.error("An error occurred while updating the signed electoral authority", ex);
			}
		}

	}

	private void addElectionEventId(final String electionEvent, final Map<String, Object> params) {
		params.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEvent);
	}

	private boolean thereIsAnElectionEventIdAsAParameter(final String electionEvent) {
		return !NULL_ELECTION_EVENT_ID.equals(electionEvent);
	}

	private void addPendingToSynchronize(final Map<String, Object> params) {
		params.put(JsonConstants.SYNCHRONIZED, SynchronizeStatus.PENDING.getIsSynchronized().toString());
	}

	private void addSigned(final Map<String, Object> params) {
		params.put(JsonConstants.STATUS, Status.SIGNED.name());
	}

	private boolean uploadAuthenticationContextData(final String electionEventId, final String adminBoardId) throws IOException {

		if (electoralAuthorityUploadRepository.checkEmptyElectionEventDataInAU(electionEventId)) {
			final Path authenticationPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR, electionEventId, Constants.CONFIG_DIR_NAME_ONLINE,
					Constants.CONFIG_DIR_NAME_AUTHENTICATION);

			final Path authenticationContextPath = pathResolver.resolve(authenticationPath.toString(), Constants.CONFIG_FILE_NAME_SIGNED_AUTH_CONTEXT_DATA);
			final Path authenticationVoterDataPath = pathResolver.resolve(authenticationPath.toString(), Constants.CONFIG_FILE_NAME_SIGNED_AUTH_VOTER_DATA);
			final JsonObject authenticationContexData = JsonUtils
					.getJsonObject(new String(Files.readAllBytes(authenticationContextPath), StandardCharsets.UTF_8));
			final JsonObject authenticationVoterData = JsonUtils
					.getJsonObject(new String(Files.readAllBytes(authenticationVoterDataPath), StandardCharsets.UTF_8));
			final JsonObject jsonInput = Json.createObjectBuilder().add(CONSTANT_AUTHENTICATION_CONTEXT_DATA, authenticationContexData.toString())
					.add(CONSTANT_AUTHENTICATION_VOTER_DATA, authenticationVoterData.toString()).build();

			return electoralAuthorityUploadRepository.uploadAuthenticationContextData(electionEventId, adminBoardId, jsonInput);
		}

		return true;
	}

	private boolean uploadElectionInformationData(final String electionEventId, final String adminBoardId) throws IOException {

		if (electoralAuthorityUploadRepository.checkEmptyElectionEventDataInEI(electionEventId)) {
			final Path electionInformationPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR, electionEventId, Constants.CONFIG_DIR_NAME_ONLINE,
					Constants.CONFIG_DIR_NAME_ELECTIONINFORMATION);

			final Path electionInformationContextPath = pathResolver
					.resolve(electionInformationPath.toString(), Constants.CONFIG_FILE_NAME_SIGNED_ELECTION_INFORMATION_CONTENTS);

			final byte[] electionInformationContextDataBytes = Files.readAllBytes(electionInformationContextPath);

			final JsonObject electionInformationContextData = JsonUtils
					.getJsonObject(new String(electionInformationContextDataBytes, StandardCharsets.UTF_8));

			return electoralAuthorityUploadRepository
					.uploadElectionInformationContextData(electionEventId, adminBoardId, electionInformationContextData);

		}
		return true;
	}

	private boolean uploadElectionPublicKey(final String electionEventId, final String electoralAuthorityId, final String adminBoardId) throws IOException {

		final JsonObject electionPublicKeyJSON = getSignedElectionPublicKeyJSON(electionEventId, electoralAuthorityId);
		final JsonObject jsonInput = prepareSignedElectionPublicKeyToBeUploaded(electionPublicKeyJSON);

		final boolean uploadEAtoVVResult = uploadElectionPublicKeyToVoteVerificationContext(electoralAuthorityId, electionEventId, adminBoardId, jsonInput);
		final boolean uploadEAtoEIResult = uploadElectionPublicKeyToElectionInformationContext(electoralAuthorityId, electionEventId, adminBoardId,
				jsonInput);

		return uploadEAtoEIResult && uploadEAtoVVResult;
	}

	private JsonObject prepareSignedElectionPublicKeyToBeUploaded(final JsonObject electionPublicKey) {
		return Json.createObjectBuilder().add(CONSTANT_ELECTION_PUBLIC_KEY, electionPublicKey).build();
	}

	private JsonObject getSignedElectionPublicKeyJSON(final String electionEventId, final String electoralAuthorityId) throws IOException {

		final Path signedElectionPublicKeyDataPath = pathResolver
				.resolve(Constants.CONFIG_FILES_BASE_DIR, electionEventId, Constants.CONFIG_DIR_NAME_ONLINE,
						Constants.CONFIG_DIR_NAME_ELECTORAL_AUTHORITY, electoralAuthorityId,
						Constants.CONFIG_FILE_NAME_SIGNED_ELECTION_PUBLIC_KEY_JSON);

		return JsonUtils.getJsonObject(new String(Files.readAllBytes(signedElectionPublicKeyDataPath), StandardCharsets.UTF_8));
	}

	private boolean uploadElectionPublicKeyToVoteVerificationContext(final String electoralAuthorityId, final String electionEventId, final String adminBoardId,
			final JsonObject jsonInput) {

		return electoralAuthorityUploadRepository
				.uploadElectoralDataInVerificationContext(electionEventId, electoralAuthorityId, adminBoardId, jsonInput);
	}

	private boolean uploadElectionPublicKeyToElectionInformationContext(final String electoralAuthorityId, final String electionEventId,
			final String adminBoardId, final JsonObject jsonInput) {

		return electoralAuthorityUploadRepository
				.uploadElectoralDataInElectionInformationContext(electionEventId, electoralAuthorityId, adminBoardId, jsonInput);
	}

}
