/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.rest.client;

import java.util.List;

import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxMixDecryptRequest;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxProcessStatus;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * The Interface to use as a client for voting workflow end points.
 */
public interface MixDecryptBallotBoxesClient {

	/**
	 * The Constant PARAMETER_VALUE_TENANT_ID.
	 */
	String PARAMETER_VALUE_TENANT_ID = "tenantId";

	/**
	 * The Constant PARAMETER_VALUE_ELECTION_EVENT_ID.
	 */
	String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	@POST("tenant/{tenantId}/electionevent/{electionEventId}/ballotboxes")
	Call<List<BallotBoxProcessStatus>> mixDecryptBallotBoxes(
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@Body
			final List<BallotBoxMixDecryptRequest> ballotBoxProcessStatusRequest);
}
