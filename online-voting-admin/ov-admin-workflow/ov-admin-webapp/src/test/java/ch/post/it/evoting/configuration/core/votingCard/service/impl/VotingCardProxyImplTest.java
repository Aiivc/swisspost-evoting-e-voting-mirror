/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;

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
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardProxy;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

/**
 * The Class VotingCardProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class VotingCardProxyImplTest {

	private static String url;

	@InjectMocks
	private final VotingCardProxy classUnderTest = new VotingCardProxyImpl();

	@Mock
	private PaginationInfoValidator mockPaginationInfoValidator;

	@Mock
	private ElectionEventService mockElectionEventService;

	@Mock
	private VotingCardsContextUrlBuilder mockVotingCardsContextUrlBuilder;

	@Mock
	private KeyStoreService keyStoreService;

	private String searchHandlerResponse = "";
	private String vcStatusHandlerResponse = "";

	@Before
	public void setup() {
		Mockito.when(keyStoreService.getPrivateKey()).thenReturn(getPrivateKey());
		final Map<String, HttpHandler> httpHandlers = new HashMap<>();
		final String ELECTION_EVENT_ID = "1";
		final String TENANT_ID = "100";
		httpHandlers.put("/tenant/" + TENANT_ID + "/electionevent/" + ELECTION_EVENT_ID + "/votingcards/query", new SearchHttpHandler());
		httpHandlers.put("/tenant/" + TENANT_ID + "/electionevent/" + ELECTION_EVENT_ID + "/votingcards/states", new VCStatusHttpHandler());
		final int httpPort = TestHttpServer.setupHttpServer(httpHandlers);
		url = "http://localhost:" + httpPort;
	}

	private PrivateKey getPrivateKey() {
		final AsymmetricService asymmetricService = new AsymmetricService();
		final KeyPair keyPair = asymmetricService.getKeyPairForSigning();
		return keyPair.getPrivate();
	}

	@Test
	public void testSearchVotingCardsHappyPathSingle() {

		/* Preparation */
		final String electionEventId = "1";
		final String idSearchTerm = "1";
		final PaginationInfo paginationInfo = new PaginationInfo("0", "10");

		final ElectionEventData electionEventData = new ElectionEventData();
		final Tenant tenant = new Tenant();
		tenant.setId("100");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVoterMaterialVotes()).thenReturn(url);
		searchHandlerResponse = "{\"votingCards\":[{\"id\":\"vcid1\",\"votingCardSetId\":\"vcsetid1\"}],\"pagination\":{\"limit\":10,\"offset\":0,\"count\":104}}";

		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVotingWorkflowVotes()).thenReturn(url);

		vcStatusHandlerResponse = "{\"votingCardId\":\"vcid1\",\"status\":\"NOT_SENT\"}";

		/* Execution */
		final VotingCardListResourceWithPagination result = classUnderTest.searchVotingCards(electionEventId, idSearchTerm, paginationInfo);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		assertNotNull(result);
		assertEquals(1, result.getEntities().size());
		assertEquals("1", result.getEntities().get(0).getElectionEventId());
		assertEquals("vcid1", result.getEntities().get(0).getResourceId());
		assertEquals("NOT_SENT", result.getEntities().get(0).getStatus());
		assertEquals("vcsetid1", result.getEntities().get(0).getVotingCardSetId());
		assertEquals("VotingCard", result.getResourceType());
		assertEquals(0, result.getPagination().getOffset());
		assertEquals(10, result.getPagination().getLimit());
		assertEquals(104, result.getPagination().getCount());
	}

	@Test
	@SuppressWarnings("unchecked")
	public void testSearchVotingCardsHappyPathMultiple() {

		/* Preparation */
		final String electionEventId = "1";
		final String idSearchTerm = "1";
		final PaginationInfo paginationInfo = new PaginationInfo("0", "10");

		final ElectionEventData electionEventData = new ElectionEventData();
		final Tenant tenant = new Tenant();
		tenant.setId("100");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVoterMaterialVotes()).thenReturn(url);
		searchHandlerResponse = "{\"votingCards\":[{\"id\":\"vcid1\",\"votingCardSetId\":\"vcsetid1\"},{\"id\":\"vcid10\","
				+ "\"votingCardSetId\":\"vcsetid10\"}],\"pagination\":{\"limit\":10,\"offset\":0,\"count\":104}}";

		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVotingWorkflowVotes()).thenReturn(url);

		vcStatusHandlerResponse = "[{\"votingCardId\":\"vcid1\",\"status\":\"NOT_SENT\"},{\"votingCardId\":\"vcid10\",\"status\":\"WRONG_BALLOT_CASTING_KEY\"}]";

		/* Execution */
		final VotingCardListResourceWithPagination result = classUnderTest.searchVotingCards(electionEventId, idSearchTerm, paginationInfo);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		assertNotNull(result);
		assertEquals(2, result.getEntities().size());

		assertThat(result.getEntities(), hasItems(hasProperty("status", is("NOT_SENT")), hasProperty("status", is("SENT_BUT_NOT_CAST"))));

	}

	public class SearchHttpHandler implements HttpHandler {
		@Override
		public void handle(final HttpExchange t) throws IOException {
			t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
			t.getResponseHeaders().add("Content-Type", "application/json");
			t.sendResponseHeaders(200, searchHandlerResponse.length());
			final OutputStream os = t.getResponseBody();
			os.write(searchHandlerResponse.getBytes(StandardCharsets.UTF_8));
			os.close();
		}
	}

	public class VCStatusHttpHandler implements HttpHandler {
		@Override
		public void handle(final HttpExchange t) throws IOException {
			t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
			t.getResponseHeaders().add("Content-Type", "application/json");
			t.sendResponseHeaders(200, vcStatusHandlerResponse.length());
			final OutputStream os = t.getResponseBody();
			os.write(vcStatusHandlerResponse.getBytes(StandardCharsets.UTF_8));
			os.close();
		}
	}
}
