/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.rest.client;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Streaming;

/**
 * The Interface to use as a client for voting workflow end points.
 */
public interface ExtendedAuthenticationClient {

	/**
	 * The Constant PARAMETER_VALUE_BLOCKED_STATUS_PATH.
	 */
	String PARAMETER_VALUE_BLOCKED_STATUS_PATH = "pathBlockedStatus";

	/**
	 * The Constant PARAMETER_VALUE_TENANT_ID.
	 */
	String PARAMETER_VALUE_TENANT_ID = "tenantId";

	/**
	 * The Constant PARAMETER_VALUE_ELECTION_EVENT_ID.
	 */
	String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	@GET("tenant/{tenantId}/electionevent/{electionEventId}/status/blocked")
	@Streaming
	Call<ResponseBody> getBlockedAuthentication(
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId);
}
