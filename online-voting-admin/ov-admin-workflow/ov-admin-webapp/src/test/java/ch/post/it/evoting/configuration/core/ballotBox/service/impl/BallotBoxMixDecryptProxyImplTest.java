/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;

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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecryptEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.OneTimeFileManager;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToMixDecrypt;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.votingCard.service.impl.TestHttpServer;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

public class BallotBoxMixDecryptProxyImplTest {

	private static final String ELECTION_EVENT_ID = "1";
	private static final String TENANT_ID = "100";
	private static String url;

	@InjectMocks
	private final BallotBoxMixDecryptProxyImpl ballotBoxMixDecryptProxy = new BallotBoxMixDecryptProxyImpl();

	@Mock
	private ElectionEventService mockElectionEventService;

	@Mock
	private BallotBoxService mockBallotBoxService;

	@Mock
	private BallotBoxesContextUrlBuilder mockBallotBoxesContextUrlBuilder;

	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	@Mock
	private KeyStoreService keyStoreService;

	@Spy
	private MyCustomHttpHandler myCustomHttpHandler;

	private String handlerResponse = "";

	private Path tempDirectory;

	private static Path getPathOfFileInResources(final Path path) throws URISyntaxException {
		final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		final URL resource = classLoader.getResource(path.toString());
		return Paths.get(resource.toURI());
	}

	@Before
	public void setup() {

		MockitoAnnotations.initMocks(this);

		Mockito.when(keyStoreService.getPrivateKey()).thenReturn(getPrivateKey());

		final Map<String, HttpHandler> httpHandlers = new HashMap<>();
		httpHandlers.put("/tenant/" + TENANT_ID + "/electionevent/" + ELECTION_EVENT_ID + "/ballotboxes", myCustomHttpHandler);
		final int httpPort = TestHttpServer.setupHttpServer(httpHandlers);
		url = "http://localhost:" + httpPort;

	}

	private PrivateKey getPrivateKey() {
		final AsymmetricService asymmetricService = new AsymmetricService();
		final KeyPair keyPair = asymmetricService.getKeyPairForSigning();
		return keyPair.getPrivate();
	}

	@Test
	public void testMixDecryptBallotBoxesHappyPathOneResults() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.CLOSED);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse =

				ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);
		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals(1, mixDecrypEntitiesResponse.getIdsReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsReady(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
	}

	@Test
	public void testMixDecryptLockedTestBallotBoxHappyPathOneResults() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.LOCKED);
		bb1.setTest(true);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse = ballotBoxMixDecryptProxy
				.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);

		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals(1, mixDecrypEntitiesResponse.getIdsReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsReady(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
	}

	@Test
	public void testMixDecryptNewTestBallotBoxHappyPathOneResults() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.NEW);
		bb1.setTest(true);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse = ballotBoxMixDecryptProxy
				.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);

		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(1, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertEquals(1, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsNotReady(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
	}

	@Test
	public void testMixDecryptBallotBoxesHappyPathManyResults() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid10");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.CLOSED);

		final BallotBoxData ballotBoxData1 = new BallotBoxData();
		ballotBoxData1.getBallotBoxes().add(bb1);

		final BallotBox bb10 = new BallotBox();
		bb10.setId("bbid10");
		bb10.setBallot(new Ballot());
		bb10.setElectoralAuthority(new ElectoralAuthority());
		bb10.setElectionEvent(electionEvent);
		bb10.setStatus(Status.CLOSED);

		final BallotBoxData ballotBoxData10 = new BallotBoxData();
		ballotBoxData10.getBallotBoxes().add(bb10);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"},{\"ballotBoxId\":\"bbid10\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData1);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid10")).thenReturn(ballotBoxData10);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse =

				ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);
		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals(2, mixDecrypEntitiesResponse.getIdsReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsReady(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
	}

	@Test
	public void testMixDecryptBallotBoxesHappyPathOneResultsNotClosed() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		entitiesToMixDecrypt.setIgnoreNotReady(true);
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);
		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.LOCKED);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"NOT_CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse = ballotBoxMixDecryptProxy
				.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);

		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsReady().size());
		assertEquals(1, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsNotReady(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
	}

	@Test
	public void testMixDecryptBallotBoxesHappyPathOneResultsNotFound() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);
		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.CLOSED);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"NOT_FOUND\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse = ballotBoxMixDecryptProxy
				.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);

		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsReady().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertEquals(1, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertThat(mixDecrypEntitiesResponse.getIdsNotFound(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
	}

	@Test
	public void testMixDecryptBallotBoxesElectionEventErrors() {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse = ballotBoxMixDecryptProxy
				.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);

		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(1, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals("test", mixDecrypEntitiesResponse.getErrors().get(0).getCode());
	}

	@Test
	public void testMixDecryptBallotBoxesDifferentElectionEvent() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");

		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);

		electionEventData.getElectionEvents().add(electionEvent);

		final ElectionEvent otherElectionEvent = new ElectionEvent();
		otherElectionEvent.setId("other_eeid");
		otherElectionEvent.setTenant(tenant);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(otherElectionEvent);
		bb1.setStatus(Status.LOCKED);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse =

				ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);

		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertNull(mixDecrypEntitiesResponse.getResourceType());
		assertEquals(1, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", mixDecrypEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", mixDecrypEntitiesResponse.getErrors().get(0).getField());
		assertEquals("system.invalid.election.event.id.for.ballotBox", mixDecrypEntitiesResponse.getErrors().get(0).getCode());
	}

	@Test
	public void testMixDescryptBallotBoxesBallotBoxNotLocked() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.NEW);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse =

				ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);
		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertNull(mixDecrypEntitiesResponse.getResourceType());
		assertEquals(1, mixDecrypEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", mixDecrypEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("status", mixDecrypEntitiesResponse.getErrors().get(0).getField());
		assertEquals("cannot.mixdec.ballotBox.without.closed.status", mixDecrypEntitiesResponse.getErrors().get(0).getCode());
	}

	@Test
	public void testMixDescryptMultipleBallotBoxesBallotBoxDifferentStatusIgnoresTrue() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid10");
		entitiesToMixDecrypt.setIgnoreNotFound(true);
		entitiesToMixDecrypt.setIgnoreNotReady(true);
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");

		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.CLOSED);

		final BallotBoxData ballotBoxData1 = new BallotBoxData();
		ballotBoxData1.getBallotBoxes().add(bb1);

		final BallotBox bb10 = new BallotBox();
		bb10.setId("bbid10");
		bb10.setBallot(new Ballot());
		bb10.setElectoralAuthority(new ElectoralAuthority());
		bb10.setElectionEvent(electionEvent);
		bb10.setStatus(Status.NEW);

		final BallotBoxData ballotBoxData10 = new BallotBoxData();
		ballotBoxData10.getBallotBoxes().add(bb10);

		handlerResponse = "[{\"ballotBoxId\":\"bbid1\",\"processStatus\":\"CLOSED\"}]";

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData1);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid10")).thenReturn(ballotBoxData10);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse =

				ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);
		/* Verification */
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(1, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsNotReady(), contains("bbid10"));
		assertEquals(1, mixDecrypEntitiesResponse.getIdsReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsReady(), contains("bbid1"));
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
	}

	@Test
	public void testMixDescryptMultipleBallotBoxesBallotBoxAllNotReadyIgnoresTrue() throws IOException, URISyntaxException {

		/* Preparation */
		final EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid1");
		entitiesToMixDecrypt.getIdsToMixDecrypt().add("bbid10");
		entitiesToMixDecrypt.setIgnoreNotFound(true);
		entitiesToMixDecrypt.setIgnoreNotReady(true);
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(ELECTION_EVENT_ID);
		final Tenant tenant = new Tenant();
		tenant.setId(TENANT_ID);
		electionEvent.setTenant(tenant);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bbid1");

		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.NEW);

		final BallotBoxData ballotBoxData1 = new BallotBoxData();
		ballotBoxData1.getBallotBoxes().add(bb1);

		final BallotBox bb10 = new BallotBox();
		bb10.setId("bbid10");
		bb10.setBallot(new Ballot());
		bb10.setElectoralAuthority(new ElectoralAuthority());
		bb10.setElectionEvent(electionEvent);
		bb10.setStatus(Status.NEW);

		final BallotBoxData ballotBoxData10 = new BallotBoxData();
		ballotBoxData10.getBallotBoxes().add(bb10);

		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		/* Mocks */
		Mockito.when(mockElectionEventService.getElectionEventById(ELECTION_EVENT_ID)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxesContextUrlBuilder.getPathMixDecryptBallotBoxes()).thenReturn(url);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid1")).thenReturn(ballotBoxData1);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bbid10")).thenReturn(ballotBoxData10);

		/* Execution */
		final MixDecryptEntitiesResponse mixDecrypEntitiesResponse =

				ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(ELECTION_EVENT_ID, entitiesToMixDecrypt);
		/* Verification */
		Mockito.verifyZeroInteractions(myCustomHttpHandler);
		assertNotNull(mixDecrypEntitiesResponse);
		assertEquals(0, mixDecrypEntitiesResponse.getIdsNotFound().size());
		assertEquals(0, mixDecrypEntitiesResponse.getIdsReady().size());
		assertEquals(2, mixDecrypEntitiesResponse.getIdsNotReady().size());
		assertThat(mixDecrypEntitiesResponse.getIdsNotReady(), contains(entitiesToMixDecrypt.getIdsToMixDecrypt().toArray()));
		assertEquals(0, mixDecrypEntitiesResponse.getErrors().size());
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
