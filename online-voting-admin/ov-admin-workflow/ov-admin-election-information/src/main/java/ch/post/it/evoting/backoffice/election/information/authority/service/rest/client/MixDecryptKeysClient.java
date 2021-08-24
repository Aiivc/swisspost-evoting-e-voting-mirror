/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.rest.client;

import ch.post.it.evoting.backoffice.election.information.commons.bean.KeyGenerationRequestParameters;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecKeysResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * The Interface to use as a client for Mix Decrypt Keys endpoints.
 */
public interface MixDecryptKeysClient {

	/**
	 * The Constant PARAMETER_VALUE_TENANT_ID.
	 */
	String PARAMETER_VALUE_TENANT_ID = "tenantId";

	/**
	 * The Constant PARAMETER_VALUE_ELECTION_EVENT_ID.
	 */
	String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	@POST("tenant/{tenantId}/electionevent/{electionEventId}/keys")
	Call<MixDecKeysResponse> requestMixDecryptKeys(
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@Body
			final KeyGenerationRequestParameters keyGenerationRequestParameters);
}
