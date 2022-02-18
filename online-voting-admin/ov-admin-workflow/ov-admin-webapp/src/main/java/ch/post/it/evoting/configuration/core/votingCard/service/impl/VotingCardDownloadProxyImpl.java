/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.security.PrivateKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardDownloadProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.rest.client.ExtendedAuthenticationClient;
import ch.post.it.evoting.configuration.core.votingCard.service.rest.client.VotingWorkflowVotingClient;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import okhttp3.ResponseBody;
import retrofit2.Retrofit;

/**
 * The Class VotingCardDownloadProxyImpl.
 */
@Component
public class VotingCardDownloadProxyImpl implements VotingCardDownloadProxy {

	/**
	 * The voting cards context url builder.
	 */
	@Autowired
	private VotingCardsContextUrlBuilder votingCardsContextUrlBuilder;

	/**
	 * The extended authentication context url builder.
	 */
	@Autowired
	private ExtendedAuthenticationContextUrlBuilder extendedAuthenticationContextUrlBuilder;

	@Autowired
	private KeyStoreService keyStoreService;
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * Download inactive voting cards.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@Override
	public ResponseEntity<InputStreamResource> downloadInactiveVotingCards(final String electionEventId) {

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);
		if (!electionEventData.getErrors().isEmpty()) {
			throw new RuntimeException("Election not found with id " + electionEventId);
		}

		final String tenantId = electionEventData.getElectionEvents().get(0).getTenant().getId();

		final InputStream inactiveVotingCards = getInactiveVotingCards(tenantId, electionEventId);
		final InputStream blockedAuthenticationVotingCards = getBlockedAuthenticationVotingCards(tenantId, electionEventId);

		final SequenceInputStream combinedStream = new SequenceInputStream(inactiveVotingCards, blockedAuthenticationVotingCards);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new InputStreamResource(combinedStream));

	}

	private InputStream getInactiveVotingCards(final String tenantId, final String electionEventId) {
		final String pathVotes = votingCardsContextUrlBuilder.getPathVotingWorkflowVotes();

		final Retrofit client = getRestAdapter(pathVotes);
		final VotingWorkflowVotingClient votingWorkflowVotingClient = client.create(VotingWorkflowVotingClient.class);

		try {
			LogUtil.debug("Calling destination end point for getting inactive Voting Cards...");
			final ResponseBody processResponse = RetrofitConsumer
					.processResponse(votingWorkflowVotingClient.getInactiveVotingCards(tenantId, electionEventId));
			if (processResponse != null) {
				return processResponse.byteStream();
			}
		} catch (final RetrofitException e) {
			LogUtil.error(e, "Failed to get data from remote service");
		}
		return new ByteArrayInputStream(new byte[0]);
	}

	private InputStream getBlockedAuthenticationVotingCards(final String tenantId, final String electionEventId) {
		final String contextUrl = extendedAuthenticationContextUrlBuilder.getExtendedAuthenticationContextUrl();
		final Retrofit client = getRestAdapter(contextUrl);
		final ExtendedAuthenticationClient eaClient = client.create(ExtendedAuthenticationClient.class);

		try {
			LogUtil.debug("Calling destination end point for getting blocked authentication credentials...");
			final ResponseBody processResponse = RetrofitConsumer.processResponse(eaClient.getBlockedAuthentication(tenantId, electionEventId));
			if (processResponse != null) {
				return processResponse.byteStream();
			}
		} catch (final RetrofitException e) {
			LogUtil.error(e, "Failed to get data from remote service");
		}
		return new ByteArrayInputStream(new byte[0]);
	}

	private Retrofit getRestAdapter(final String remoteUrl) {

		LogUtil.debug("Retrieving PrivateKey for signing the request...");

		final PrivateKey privateKey = keyStoreService.getPrivateKey();

		LogUtil.debug("URL (remoteUrl) to be called: " + remoteUrl);

		return RestClientConnectionManager.getInstance().getRestClientWithInterceptor(remoteUrl, privateKey, NodeIdentifier.ADMIN_PORTAL);

	}

}
