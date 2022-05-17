/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.rest.client;

import java.util.List;

import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardStatusRequest;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * The Interface to use as a client for voting workflow end points.
 */
public interface VotingWorkflowVotingClient {

	String PARAMETER_VALUE_TENANT_ID = "tenantId";

	// The name of the parameter value election event id.
	String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	@PUT("tenant/{tenantId}/electionevent/{electionEventId}/votingcards/block")
	Call<ResponseBody> blockVotingCards(
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@Body
			final List<VotingCardStatusRequest> blockVotingCardsJsonString);

	@POST("tenant/{tenantId}/electionevent/{electionEventId}/votingcards/states")
	Call<ResponseBody> getVotingCardStatus(
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@Body
			final List<VotingCardStatusRequest> blockVotingCardsJsonString);

	@GET("tenant/{tenantId}/electionevent/{electionEventId}/votingcards/states/inactive")
	Call<ResponseBody> getInactiveVotingCards( //
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId);
}
