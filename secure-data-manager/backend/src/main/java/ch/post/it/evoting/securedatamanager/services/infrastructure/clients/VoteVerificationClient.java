/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.clients;

import javax.ws.rs.core.MediaType;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.securedatamanager.commons.Constants;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface VoteVerificationClient {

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
