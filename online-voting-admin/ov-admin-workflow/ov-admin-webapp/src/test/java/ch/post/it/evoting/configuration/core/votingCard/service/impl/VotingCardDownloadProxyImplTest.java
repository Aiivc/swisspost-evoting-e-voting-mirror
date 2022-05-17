/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardDownloadProxy;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

@RunWith(MockitoJUnitRunner.class)
public class VotingCardDownloadProxyImplTest {

	private static final String ELECTION_ID = "1";

	private static final String TENANT_ID = "100";

	private static int serverPort;

	@InjectMocks
	private final VotingCardDownloadProxy votingCardDownloadProxy = new VotingCardDownloadProxyImpl();

	@Mock
	private VotingCardsContextUrlBuilder mockVotingCardsContextUrlBuilder;

	@Mock
	private ExtendedAuthenticationContextUrlBuilder mockExtendedAuthenticationContextUrlBuilder;

	@Mock
	private KeyStoreService keyStoreService;

	@Mock
	private ElectionEventService electionEventService;

	@Before
	public void setup() {
		Mockito.when(keyStoreService.getPrivateKey()).thenReturn(getPrivateKey());
		final ElectionEventData value = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		value.getElectionEvents().add(electionEvent);
		Mockito.when(electionEventService.getElectionEventById(ArgumentMatchers.any())).thenReturn(value);

		setupHttpServer();
	}

	private PrivateKey getPrivateKey() {
		final AsymmetricService asymmetricService = new AsymmetricService();
		final KeyPair keyPair = asymmetricService.getKeyPairForSigning();
		return keyPair.getPrivate();
	}

	@Test
	public void testDownloadInactiveVotingCards() {

		/* Expectations */
		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVotingWorkflowVotes()).thenReturn("http://localhost:" + serverPort);
		Mockito.when(mockExtendedAuthenticationContextUrlBuilder.getExtendedAuthenticationContextUrl())
				.thenReturn("http://localhost:" + serverPort + "/extendedauthentication");

		/* Execution */
		final ResponseEntity<InputStreamResource> response = votingCardDownloadProxy.downloadInactiveVotingCards(ELECTION_ID);

		/* Verification */
		assertNotNull(response);
		assertEquals(MediaType.APPLICATION_OCTET_STREAM, response.getHeaders().getContentType());
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	public void setupHttpServer() {
		final Map<String, HttpHandler> httpHandlers = new HashMap<>();
		httpHandlers.put("/tenant/" + TENANT_ID + "/electionevent/" + ELECTION_ID + "/votingcards/states/inactive",
				new DownloadInactiveVotingCardsHandler());
		httpHandlers.put("/tenant/" + TENANT_ID + "/electionevent/" + ELECTION_ID + "/extendedauthentication/status/blocked",
				new DownloadBlockedExtendedAuthenticationsHandler());
		serverPort = TestHttpServer.setupHttpServer(httpHandlers);
	}

	public static class DownloadInactiveVotingCardsHandler implements HttpHandler {
		@Override
		public void handle(final HttpExchange t) throws IOException {
			t.getResponseHeaders().add("Content-Type", "application/octet-stream");
			t.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"inactive.csv\"");
			t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
			final String inactiveVotingCardsResponse = "10001,WRONG_BALLOT_CASTING_KEY";
			t.sendResponseHeaders(200, inactiveVotingCardsResponse.length());
			final OutputStream os = t.getResponseBody();
			os.write(inactiveVotingCardsResponse.getBytes(StandardCharsets.UTF_8));
			os.close();
		}
	}

	public static class DownloadBlockedExtendedAuthenticationsHandler implements HttpHandler {
		@Override
		public void handle(final HttpExchange t) throws IOException {
			t.getResponseHeaders().add("Content-Type", "application/octet-stream");
			t.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"blocked.csv\"");
			t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
			final String blockedExtendedAuthenticationsResponse = "10002,MAX_ATTEMPTS_EXCEED";
			t.sendResponseHeaders(200, blockedExtendedAuthenticationsResponse.length());
			final OutputStream os = t.getResponseBody();
			os.write(blockedExtendedAuthenticationsResponse.getBytes(StandardCharsets.UTF_8));
			os.close();
		}
	}
}
