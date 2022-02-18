/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.rest.client;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface VoterMaterialVotingClient {

	/**
	 * The Constant PARAMETER_VALUE_TENANT_ID.
	 */
	String PARAMETER_VALUE_TENANT_ID = "tenantId";

	/**
	 * The Constant PARAMETER_VALUE_ELECTION_EVENT_ID.
	 */
	String PARAMETER_VALUE_ELECTION_EVENT_ID = "electionEventId";

	/**
	 * The Constant PARAMETER_VALUE_SEARCH_TERM.
	 */
	String PARAMETER_VALUE_SEARCH_TERM = "id";

	/**
	 * The Constant PARAMETER_VALUE_OFFSET.
	 */
	String PARAMETER_VALUE_OFFSET = "offset";

	/**
	 * The Constant PARAMETER_VALUE_LIMIT.
	 */
	String PARAMETER_VALUE_LIMIT = "size";

	@GET("tenant/{tenantId}/electionevent/{electionEventId}/votingcards/query")
	Call<ResponseBody> searchVotingCards( //
			@Path(PARAMETER_VALUE_TENANT_ID)
			final String tenantId,
			@Path(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@Query(PARAMETER_VALUE_SEARCH_TERM)
			final String searchTerm,
			@Query(PARAMETER_VALUE_OFFSET)
			final int offset,
			@Query(PARAMETER_VALUE_LIMIT)
			final int limit);
}
