/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.electoralauthority;

import java.io.IOException;

import javax.json.JsonObject;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.domain.election.validation.ValidationResult;

/**
 * Implements the repository for electoral authority uploadDataInContext.
 */
@Repository
public class ElectoralAuthorityUploadRepository {

	public static final String ADMIN_BOARD_ID_PARAM = "adminBoardId";

	private static final String ENDPOINT_CHECK_IF_EMPTY = "/electioneventdata/tenant/{tenantId}/electionevent/{electionEventId}/status";

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralAuthorityUploadRepository.class);

	private static final String ELECTION_EVENT_ID_PARAM = "electionEventId";

	private static final String TENANT_ID_PARAM = "tenantId";

	private static final String ELECTORAL_AUTHORITY_PARAM = "electoralAuthorityId";

	private static final String UPLOAD_ELECTION_EVENT_DATA_URL = "/electioneventdata/tenant/{tenantId}/electionevent/{electionEventId}/adminboard/{adminBoardId}";

	private static final String UPLOAD_ELECTORAL_DATA_VERIFICATION_CONTEXT_URL = "/electoraldata/tenant/{tenantId}/electionevent/{electionEventId}/electoralauthority/{electoralAuthorityId}/adminboard/{adminBoardId}";

	private static final String UPLOAD_ELECTORAL_DATA_ELECTION_INFORMATION_CONTEXT_URL = "/electoraldata/tenant/{tenantId}/electionevent/{electionEventId}/electoralauthority/{electoralAuthorityId}/adminboard/{adminBoardId}";

	@Value("${AU_URL}")
	private String authenticationURL;

	@Value("${EI_URL}")
	private String electionInformationURL;

	@Value("${VV_URL}")
	private String voteVerificationURL;

	@Value("${tenantID}")
	private String tenantId;

	/**
	 * Uploads the authentication context data.
	 *
	 * @param electionEventId - the election event identifier.
	 * @param adminBoardId
	 * @param json            - the json object containing the authentication context data. @return True if the information is successfully uploaded.
	 *                        Otherwise, false.
	 */
	public boolean uploadAuthenticationContextData(final String electionEventId, final String adminBoardId, final JsonObject json) {

		return uploadContextData(electionEventId, adminBoardId, json, authenticationURL);

	}

	/**
	 * Uploads the election information context data.
	 *
	 * @param electionEventId - the election event identifier.
	 * @param adminBoardId
	 * @param json            - the json object containing the election information context data. @return True if the information is successfully
	 *                        uploaded. Otherwise, false.
	 */
	public boolean uploadElectionInformationContextData(final String electionEventId, final String adminBoardId, final JsonObject json) {

		return uploadContextData(electionEventId, adminBoardId, json, electionInformationURL);

	}

	private boolean uploadContextData(final String electionEventId, final String adminBoardId, final JsonObject json, final String url) {
		final WebTarget target = ClientBuilder.newClient().target(url);
		final Response response = target.path(UPLOAD_ELECTION_EVENT_DATA_URL).resolveTemplate(TENANT_ID_PARAM, tenantId)
				.resolveTemplate(ELECTION_EVENT_ID_PARAM, electionEventId).resolveTemplate(ADMIN_BOARD_ID_PARAM, adminBoardId).request()
				.post(Entity.entity(json.toString(), MediaType.APPLICATION_JSON_TYPE));

		return response.getStatus() == Response.Status.OK.getStatusCode();
	}

	/**
	 * Uploads the electoral data in verification context.
	 *
	 * @param electionEventId      - the election event identifier.
	 * @param electoralAuthorityId - the electoral authority identifier.
	 * @param adminBoardId
	 * @param json                 - the json object containing the electoral authority. @return True if the information is successfully uploaded.
	 *                             Otherwise, false.
	 */
	public boolean uploadElectoralDataInVerificationContext(final String electionEventId, final String electoralAuthorityId, final String adminBoardId,
			final JsonObject json) {

		return uploadDataInContext(electionEventId, electoralAuthorityId, adminBoardId, json, voteVerificationURL,
				UPLOAD_ELECTORAL_DATA_VERIFICATION_CONTEXT_URL);
	}

	/**
	 * Uploads the electoral data in verification context.
	 *
	 * @param electionEventId      - the election event identifier.
	 * @param electoralAuthorityId - the electoral authority identifier.
	 * @param adminBoardId
	 * @param json                 - the json object containing the electoral authority. @return True if the information is successfully uploaded.
	 *                             Otherwise, false.
	 */
	public boolean uploadElectoralDataInElectionInformationContext(final String electionEventId, final String electoralAuthorityId, final String adminBoardId,
			final JsonObject json) {
		return uploadDataInContext(electionEventId, electoralAuthorityId, adminBoardId, json, electionInformationURL,
				UPLOAD_ELECTORAL_DATA_ELECTION_INFORMATION_CONTEXT_URL);
	}

	private boolean uploadDataInContext(final String electionEventId, final String electoralAuthorityId, final String adminBoardId, final JsonObject json, final String url,
			final String uploadUrl) {
		final WebTarget target = ClientBuilder.newClient().target(url);
		final Response response = target.path(uploadUrl).resolveTemplate(TENANT_ID_PARAM, tenantId)
				.resolveTemplate(ELECTION_EVENT_ID_PARAM, electionEventId).resolveTemplate(ELECTORAL_AUTHORITY_PARAM, electoralAuthorityId)
				.resolveTemplate(ADMIN_BOARD_ID_PARAM, adminBoardId).request().post(Entity.entity(json.toString(), MediaType.APPLICATION_JSON_TYPE));

		return response.getStatus() == Response.Status.OK.getStatusCode();
	}

	/**
	 * Checks if the information is empty for the given election event
	 *
	 * @param electionEvent - identifier of the electionevent
	 * @return
	 */
	public boolean checkEmptyElectionEventDataInEI(final String electionEvent) {
		return checkResult(electionEvent, electionInformationURL);
	}

	/**
	 * Checks if there is information for the specific election event ID in the authentication (AU) context.
	 *
	 * @param electionEvent - identifier of the election event
	 * @return
	 */
	public boolean checkEmptyElectionEventDataInAU(final String electionEvent) {
		return checkResult(electionEvent, authenticationURL);
	}

	private boolean checkResult(final String electionEvent, final String url) {
		boolean result = false;
		final WebTarget target = ClientBuilder.newClient().target(url + ENDPOINT_CHECK_IF_EMPTY);

		final Response response = target.resolveTemplate(TENANT_ID_PARAM, tenantId).resolveTemplate(ELECTION_EVENT_ID_PARAM, electionEvent)
				.request(MediaType.APPLICATION_JSON).get();

		final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

		if (response.getStatus() == Response.Status.OK.getStatusCode()) {
			final String json = response.readEntity(String.class);
			try {
				result = objectMapper.readValue(json, ValidationResult.class).isResult();
			} catch (final IOException e) {
				LOGGER.error("Error checking if a ballot box is empty", e);
			}
		}
		return result;
	}
}
