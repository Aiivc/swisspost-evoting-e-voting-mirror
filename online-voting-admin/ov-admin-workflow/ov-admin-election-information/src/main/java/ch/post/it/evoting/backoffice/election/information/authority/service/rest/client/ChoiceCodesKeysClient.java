/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.rest.client;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ChoiceCodesKeysResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.KeyGenerationRequestParameters;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * The Interface to use as a client for Choice Codes keys endpoints.
 */
public interface ChoiceCodesKeysClient {

	/**
	 * The Constant PARAMETER_VALUE_TENANT_ID.
	 */
	String PARAMETER_VALUE_TENANT_ID = "tenantId";

	/**
	 * The Constant PARAMETER_VALUE_ELECTION_EVENT_ID.
	 */
	String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	@POST("tenant/{tenantId}/electionevent/{electionEventId}/keys")
	Call<ChoiceCodesKeysResponse> requestChoiceCodesKeys(
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@Body
			final KeyGenerationRequestParameters keyGenerationRequestParameters);
}
