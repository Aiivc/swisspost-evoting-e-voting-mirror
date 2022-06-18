/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.clients;

import javax.ws.rs.core.MediaType;

import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.securedatamanager.commons.Constants;

import jakarta.validation.constraints.NotNull;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface VoteVerificationClient {

	@POST("verificationcarddata/tenant/{tenantId}/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/adminboard/{adminBoardId}")
	Call<ResponseBody> saveVerificationCardData(
			@Path(Constants.TENANT_ID)
			final String tenantId,
			@Path(Constants.ELECTION_EVENT_ID)
			final String electionEventId,
			@Path(Constants.VERIFICATION_CARD_SET_ID_PARAM)
			final String votingCardSetId,
			@Path(Constants.ADMIN_BOARD_ID)
			final String adminBoardId,
			@NotNull
			@Body
			final RequestBody body);

	@POST("api/v1/configuration/electioncontext/electionevent/{electionEventId}")
	@Headers("Accept:" + MediaType.APPLICATION_JSON)
	Call<Void> uploadElectionEventContext(
			@Path(Constants.ELECTION_EVENT_ID)
			final String electionEventId,
			@Body
			final ElectionEventContextPayload electionEventContextPayload);

	@POST("api/v1/configuration/returncodesmappingtable/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}")
	@Headers("Accept:" + MediaType.APPLICATION_JSON)
	Call<ResponseBody> saveReturnCodeMappingTable(
			@Path(Constants.ELECTION_EVENT_ID)
			final String electionEventId,
			@Path(Constants.VERIFICATION_CARD_SET_ID_PARAM)
			final String verificationCardSetId,
			@Body
			final SetupComponentCMTablePayload setupComponentCMTablePayload);

	@POST("verificationcarddata/api/v1/configuration/setupcomponentverificationcardkeystores/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}")
	@Headers("Accept:" + MediaType.APPLICATION_JSON)
	Call<ResponseBody> uploadSetupComponentVerificationCardKeystores(
			@Path(Constants.ELECTION_EVENT_ID)
			final String electionEventId,
			@Path(Constants.VERIFICATION_CARD_SET_ID_PARAM)
			final String verificationCardSetId,
			@Body
			final SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload);
}
