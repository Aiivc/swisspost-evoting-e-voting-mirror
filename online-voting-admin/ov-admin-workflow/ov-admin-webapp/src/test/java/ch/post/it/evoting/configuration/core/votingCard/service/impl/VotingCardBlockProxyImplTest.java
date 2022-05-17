/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/*
 *
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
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

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.OneTimeFileManager;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.BlockEntitiesResponse;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.EntitiesToBlock;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardBlockProxy;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

@RunWith(MockitoJUnitRunner.class)
public class VotingCardBlockProxyImplTest {

	private static final String ELECTION_EVENT_ID = "1";

	private static final String TENANT_ID = "100";
	private static String url;

	@InjectMocks
	private final VotingCardBlockProxy votingCardBlockProxy = new VotingCardBlockProxyImpl();

	@Mock
	private ElectionEventService mockElectionEventService;

	@Mock
	private VotingCardsContextUrlBuilder mockVotingCardsContextUrlBuilder;

	@Mock
	private KeyStoreService keyStoreService;

	private String handlerResponse = "";
	private Path tempDirectory;

	private static Path getPathOfFileInResources(final Path path) throws URISyntaxException {
		final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		final URL resource = classLoader.getResource(path.toString());
		return Paths.get(resource.toURI());
	}

	@Before
	public void setup() {
		Mockito.when(keyStoreService.getPrivateKey()).thenReturn(getPrivateKey());

		final Map<String, HttpHandler> httpHandlers = new HashMap<>();
		httpHandlers.put("/tenant/" + TENANT_ID + "/electionevent/" + ELECTION_EVENT_ID + "/votingcards/block", new MyCustomHttpHandler());
		final int httpPort = TestHttpServer.setupHttpServer(httpHandlers);
		url = "http://localhost:" + httpPort;

	}

	private PrivateKey getPrivateKey() {
		final AsymmetricService asymmetricService = new AsymmetricService();
		final KeyPair keyPair = asymmetricService.getKeyPairForSigning();
		return keyPair.getPrivate();
	}

	@Test
	public void testBlockVotingCardsHappyPathManyResults() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToBlock entitiesToBlock = new EntitiesToBlock();
		entitiesToBlock.getIdsToBlock().add("vcid1");
		entitiesToBlock.getIdsToBlock().add("vcid2");
		entitiesToBlock.getIdsToBlock().add("vcid3");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		handlerResponse = "[{\"votingCardId\":\"vcid1\",\"status\":\"BLOCKED\"},{\"votingCardId\":\"vcid10\",\"status\":\"CAST\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVotingWorkflowVotes()).thenReturn(url);

		/* Execution */
		final BlockEntitiesResponse blockEntitiesResponse = votingCardBlockProxy.blockVotingCards(ELECTION_EVENT_ID, entitiesToBlock);

		/* Verification */
		assertNotNull(blockEntitiesResponse);
		assertEquals(1, blockEntitiesResponse.getNumberOfEntitiesNotBlocked());
		assertEquals(0, blockEntitiesResponse.getErrors().size());
		assertEquals(1, blockEntitiesResponse.getIdsNotBlocked().size());
		assertEquals("vcid10", blockEntitiesResponse.getIdsNotBlocked().get(0));
	}

	@Test
	public void testBlockVotingCardsHappyPathOneResults() {

		/* Preparation */
		final EntitiesToBlock entitiesToBlock = new EntitiesToBlock();
		entitiesToBlock.getIdsToBlock().add("vcid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		handlerResponse = "{\"votingCardId\":\"vcid1\",\"status\":\"BLOCKED\"}";

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVotingWorkflowVotes()).thenReturn(url);

		/* Execution */
		/// tenant/{tenantId}/electionevent/{electionEventId}/votingcards/block
		final BlockEntitiesResponse blockEntitiesResponse = votingCardBlockProxy.blockVotingCards(ELECTION_EVENT_ID, entitiesToBlock);

		/* Verification */
		assertNotNull(blockEntitiesResponse);
		assertEquals(0, blockEntitiesResponse.getNumberOfEntitiesNotBlocked());
		assertEquals(0, blockEntitiesResponse.getErrors().size());
		assertEquals(0, blockEntitiesResponse.getIdsNotBlocked().size());
	}

	@Test
	public void testBlockVotingCardsHappyPathOneResultsNotBlocked() {

		final EntitiesToBlock entitiesToBlock = new EntitiesToBlock();
		entitiesToBlock.getIdsToBlock().add("vcid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		handlerResponse = "{\"votingCardId\":\"vcid1\",\"status\":\"CAST\"}";

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockVotingCardsContextUrlBuilder.getPathVotingWorkflowVotes()).thenReturn(url);

		/* Execution */
		final BlockEntitiesResponse blockEntitiesResponse = votingCardBlockProxy.blockVotingCards(ELECTION_EVENT_ID, entitiesToBlock);

		/* Verification */
		assertNotNull(blockEntitiesResponse);
		assertEquals(1, blockEntitiesResponse.getNumberOfEntitiesNotBlocked());
		assertEquals(0, blockEntitiesResponse.getErrors().size());
		assertEquals(1, blockEntitiesResponse.getIdsNotBlocked().size());
		assertEquals("vcid1", blockEntitiesResponse.getIdsNotBlocked().get(0));
	}

	@Test
	public void testBlockVotingCardsElectionEventErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final EntitiesToBlock entitiesToBlock = new EntitiesToBlock();
		entitiesToBlock.getIdsToBlock().add("vcid1");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final BlockEntitiesResponse blockEntitiesResponse = votingCardBlockProxy.blockVotingCards(electionEventId, entitiesToBlock);

		/* Verification */

		assertNotNull(blockEntitiesResponse);
		assertEquals(1, blockEntitiesResponse.getErrors().size());
		assertEquals("test", blockEntitiesResponse.getErrors().get(0).getCode());
	}

	private void copyTestFiles() throws IOException, URISyntaxException {
		final Path sourceTestFilesPath = getPathOfFileInResources(Paths.get("VotingCardBlockProxyImplTest"));
		tempDirectory = Files.createTempDirectory("VotingCardBlockProxyImplTest");
		FileUtils.copyDirectory(sourceTestFilesPath.toFile(), tempDirectory.toFile());
	}

	public class MyCustomHttpHandler implements HttpHandler {
		@Override
		public void handle(final HttpExchange t) throws IOException {
			t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
			t.getResponseHeaders().add("Content-Type", "application/json");
			t.sendResponseHeaders(200, handlerResponse.length());
			final OutputStream os = t.getResponseBody();
			os.write(handlerResponse.getBytes(StandardCharsets.UTF_8));
			os.close();
		}
	}
}
