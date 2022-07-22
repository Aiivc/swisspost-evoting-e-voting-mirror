/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import javax.ws.rs.core.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.securedatamanager.services.application.exception.VotingCardSetChoiceCodesServiceException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.RestClientService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.OrchestratorClient;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;

@Service
public class VotingCardSetChoiceCodesService {

	private final ObjectMapper mapper;

	@Value("${voting.portal.enabled:true}")
	private boolean isVotingPortalEnabled;

	@Value("${OR_URL}")
	private String orchestratorUrl;

	@Value("${tenantID}")
	private String tenantId;

	@Autowired
	public VotingCardSetChoiceCodesService(final ObjectMapper mapper) {
		this.mapper = mapper;
	}

	/**
	 * Send the necessary input data to the endpoint to compute the choice return codes and the vote cast return code
	 */
	public void sendToCompute(final SetupComponentVerificationDataPayload payload) throws IOException {

		checkState(isVotingPortalEnabled, "The voting-portal connection is not enabled.");

		// Encapsulate the payload into a typed input stream.
		final byte[] inputBytes = mapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8);
		final RequestBody requestBody = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), inputBytes);

		final Response<ResponseBody> response = getOrchestratorClient().compute(requestBody).execute();

		if (!response.isSuccessful()) {
			final String errorBodyString;
			try {
				errorBodyString = response.errorBody().string();
			} catch (final IOException e) {
				throw new UncheckedIOException("Failed to convert response body to string.", e);
			}
			throw new VotingCardSetChoiceCodesServiceException(String.format("Failed to compute voting card set choice codes: %s", errorBodyString));
		}
	}

	/**
	 * Download the contributions of the control components to generate the choice return codes and the vote cast return code
	 */
	public InputStream download(final String electionEventId, final String verificationCardSetId, final int chunkId) throws IOException {

		checkState(isVotingPortalEnabled, "The voting-portal connection is not enabled.");

		final Response<ResponseBody> response = getOrchestratorClient().download(tenantId, electionEventId, verificationCardSetId, chunkId).execute();

		if (!response.isSuccessful()) {
			final String errorBodyString;
			try {
				errorBodyString = response.errorBody().string();
			} catch (final IOException e) {
				throw new UncheckedIOException("Failed to convert response body to string.", e);
			}
			throw new VotingCardSetChoiceCodesServiceException(String.format("Failed to download node contributions: %s", errorBodyString));
		}

		return response.body().byteStream();
	}

	/**
	 * Get the orchestrator Retrofit client
	 */
	private OrchestratorClient getOrchestratorClient() {
		final Retrofit restAdapter = RestClientService.getInstance().getRestClientWithJacksonConverter(orchestratorUrl);
		return restAdapter.create(OrchestratorClient.class);
	}
}
