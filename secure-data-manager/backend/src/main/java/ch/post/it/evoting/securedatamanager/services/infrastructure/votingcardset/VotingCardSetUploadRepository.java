/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.domain.configuration.CredentialDataPayload;
import ch.post.it.evoting.domain.configuration.VoterInformationDataPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.ExtendedAuthenticationDataPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.ExtendedAuthenticationClient;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.VoterMaterialClient;
import ch.post.it.evoting.securedatamanager.services.infrastructure.exception.VotingCardSetUploadRepositoryException;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * implementation of the repository using a REST CLIENT
 */
@Repository
public class VotingCardSetUploadRepository {

	private static final String VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE = "The voting-portal connection is not enabled.";

	private final VoterMaterialClient voterMaterialClient;
	private final ExtendedAuthenticationClient extendedAuthenticationClient;
	private final String tenantId;
	private final boolean isVotingPortalEnabled;

	public VotingCardSetUploadRepository(
			final VoterMaterialClient voterMaterialClient,
			final ExtendedAuthenticationClient extendedAuthenticationClient,
			@Value("${tenantID}")
			final String tenantId,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {

		this.voterMaterialClient = voterMaterialClient;
		this.extendedAuthenticationClient = extendedAuthenticationClient;
		this.tenantId = tenantId;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Uploads the voter information represented by a given stream. Client is responsible for closing the stream.
	 *
	 * @param electionEventId the election event identifier
	 * @param votingCardSetId the voting card set identifier
	 * @param adminBoardId    the administrative board identifier
	 * @param stream          the information
	 * @throws IOException failed to upload the information.
	 */
	public void uploadVoterInformation(final String electionEventId, final String votingCardSetId, final String adminBoardId,
			final InputStream stream) throws IOException {

		checkState(isVotingPortalEnabled, VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE);

		final byte[] byteArray = IOUtils.toByteArray(stream);
		final VoterInformationDataPayload voterInformationDataPayload = new VoterInformationDataPayload(byteArray);

		final Response<ResponseBody> response = voterMaterialClient
				.saveVoterInformationData(tenantId, electionEventId, votingCardSetId, adminBoardId, voterInformationDataPayload).execute();

		handleErrorResponse(response, "Failed to upload voter information: ");
	}

	/**
	 * Uploads the credential data represented by a given stream. Client is responsible for closing the stream.
	 *
	 * @param electionEventId the election event identifier
	 * @param votingCardSetId the voting card set identifier
	 * @param stream          the data
	 * @throws IOException failed to upload the data.
	 */
	public void uploadCredentialData(final String electionEventId, final String votingCardSetId, final String adminBoardId, final InputStream stream)
			throws IOException {

		checkState(isVotingPortalEnabled, VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE);

		final byte[] byteArray = IOUtils.toByteArray(stream);
		final CredentialDataPayload credentialDataPayload = new CredentialDataPayload(byteArray);

		final Response<ResponseBody> response = voterMaterialClient.saveCredentialData(tenantId, electionEventId, votingCardSetId, adminBoardId,
				credentialDataPayload).execute();

		handleErrorResponse(response, "Failed to upload credential data: ");
	}

	/**
	 * Uploads the extended authentication represented by a given stream, Client is responsible for closing the stream.
	 *
	 * @param electionEventId the election event identifier
	 * @param adminBoardId    the adminBoard id
	 * @param stream          the data
	 * @throws IOException failed to upload the data.
	 */
	public void uploadExtendedAuthData(final String electionEventId, final String adminBoardId, final InputStream stream) throws IOException {

		checkState(isVotingPortalEnabled, VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE);

		final byte[] byteArray = IOUtils.toByteArray(stream);
		final ExtendedAuthenticationDataPayload extendedAuthenticationDataPayload = new ExtendedAuthenticationDataPayload(byteArray);

		final Response<ResponseBody> response = extendedAuthenticationClient
				.saveExtendedAuthenticationData(tenantId, electionEventId, adminBoardId, extendedAuthenticationDataPayload).execute();

		handleErrorResponse(response, "Failed to upload extended authentication data: ");
	}

	/**
	 * Handles response if the request failed.
	 *
	 * @param response     the response of the failed request to handle.
	 * @param errorMessage an error message if the request failed.
	 * @throws VotingCardSetUploadRepositoryException with {@code errorMessage} if the request failed.
	 * @throws UncheckedIOException                   if the failure response could not be converted to a String.
	 */
	private void handleErrorResponse(final Response<ResponseBody> response, final String errorMessage) {
		if (!response.isSuccessful()) {
			final String errorBodyString;
			try {
				errorBodyString = response.errorBody().string();
			} catch (final IOException e) {
				throw new UncheckedIOException("Failed to convert response body to string.", e);
			}
			throw new VotingCardSetUploadRepositoryException(String.format("%s%s", errorMessage, errorBodyString));
		}
	}

}
