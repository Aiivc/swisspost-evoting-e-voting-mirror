/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertNotNull;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataImportProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;

/**
 * The Class FullElectionEventDataImportProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class FullElectionEventDataImportProxyImplTest {

	public static final String TENANT_ID = "100";

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final FullElectionEventDataImportProxy classUnderTest = new FullElectionEventDataImportProxyImpl();

	/**
	 * The mock full election event data import validator.
	 */
	@Mock
	private FullElectionEventDataImportValidator mockFullElectionEventDataImportValidator;

	/**
	 * The mock election event data import transformer.
	 */
	@Mock
	private ElectionEventDataImportTransformer mockElectionEventDataImportTransformer;

	/**
	 * The mock election event proxy.
	 */
	@Mock
	private ElectionEventProxy mockElectionEventProxy;

	/**
	 * The mock contest data import handler.
	 */
	@Mock
	private ContestFullDataImportHandler mockContestDataImportHandler;

	/**
	 * The mock ballot full data import handler.
	 */
	@Mock
	private BallotFullDataImportHandler mockBallotFullDataImportHandler;

	/**
	 * The mock electoral authority full data import handler.
	 */
	@Mock
	private ElectoralAuthorityFullDataImportHandler mockElectoralAuthorityFullDataImportHandler;

	/**
	 * The mock ballot box full data import handler.
	 */
	@Mock
	private BallotBoxFullDataImportHandler mockBallotBoxFullDataImportHandler;

	/**
	 * The mock voting card set full data import handler.
	 */
	@Mock
	private VotingCardSetFullDataImportHandler mockVotingCardSetFullDataImportHandler;

	private FullElectionEventDataImportRequest fullElectionEventDataImportRequest;

	private EncriptionParametersImportRequest encriptionParametersImportRequest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		fullElectionEventDataImportRequest = prepareRequest();

		encriptionParametersImportRequest = new EncriptionParametersImportRequest();
		encriptionParametersImportRequest.setG("3");
		encriptionParametersImportRequest.setP("101326835539267656086096702810971872183173872962478082855344632027744072632843");
		encriptionParametersImportRequest.setQ("50663417769633828043048351405485936091586936481239041427672316013872036316421");
		encriptionParametersImportRequest.setSeed("");
	}

	/**
	 * Test store imported data happy path.
	 *
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy exception
	 */
	@Test
	@SuppressWarnings("unchecked")
	public void testStoreImportedDataHappyPath() throws FullElectionEventDataImportProxyException {

		final CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();

		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTenantId(TENANT_ID);

		/* Expectations */
		Mockito.when(mockElectionEventProxy.createElectionEvent(Mockito.any(CreateUpdateElectionEventRequest.class)))
				.thenReturn(createElectionEventResponse);
		Mockito.when(mockElectionEventDataImportTransformer
						.fromImportToElectionEventCreateRequest(Mockito.any(ElectionEventImport.class), Mockito.any(EncriptionParametersImportRequest.class),
								Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class)))
				.thenReturn(request);

		/* Execution */
		final FullElectionEventImportResponse fullElectionEventImportResponse = classUnderTest
				.storeImportedData(fullElectionEventDataImportRequest, encriptionParametersImportRequest, Stream.of("3", "5", "7", "11"),
						"some_data".getBytes(StandardCharsets.UTF_8), "some_data".getBytes(StandardCharsets.UTF_8),
						"some_data".getBytes(StandardCharsets.UTF_8));

		/* Verification */
		assertNotNull(fullElectionEventImportResponse);

	}

	@Test(expected = FullElectionEventDataImportProxyException.class)
	@SuppressWarnings("unchecked")
	public void testStoreImportedDataCreateElectionEventErrors() throws FullElectionEventDataImportProxyException {

		/* Preparation */
		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = prepareRequest();

		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTenantId(TENANT_ID);

		final CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();
		createElectionEventResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */

		Mockito.when(mockElectionEventDataImportTransformer
						.fromImportToElectionEventCreateRequest(Mockito.any(ElectionEventImport.class), Mockito.any(EncriptionParametersImportRequest.class),
								Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class)))
				.thenReturn(request);
		Mockito.when(mockElectionEventProxy.createElectionEvent(Mockito.any(CreateUpdateElectionEventRequest.class)))
				.thenReturn(createElectionEventResponse);

		/* Execution */
		final FullElectionEventImportResponse fullElectionEventImportResponse = classUnderTest
				.storeImportedData(fullElectionEventDataImportRequest, encriptionParametersImportRequest, Stream.of("3", "5", "7", "11"),
						"some_data".getBytes(StandardCharsets.UTF_8), "some_data".getBytes(StandardCharsets.UTF_8),
						"some_data".getBytes(StandardCharsets.UTF_8));

		/* Verification */
		assertNotNull(fullElectionEventImportResponse);

	}

	/**
	 * Prepare request.
	 *
	 * @return the full election event data import request
	 */
	private FullElectionEventDataImportRequest prepareRequest() {

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		final List<ElectionEventImport> electionEventImports = new ArrayList<ElectionEventImport>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setAlias("alias");
		electionEventImport.setDateFrom("12/12/2012 12:12");
		electionEventImport.setDateTo("12/12/2013 12:12");
		electionEventImport.setDescription("description");
		electionEventImport.setTimeZone("timezone");
		electionEventImport.setTitle("title");
		electionEventImport.setGracePeriod("4444");

		final List<BallotImport> ballots = new ArrayList<BallotImport>();
		final BallotImport ballotImport = new BallotImport();
		ballotImport.setAlias("alias");
		ballotImport.setDescription("description");
		ballotImport.setEntityId("bid1");
		ballotImport.setTitle("title");
		final List<ImportedObjectRelation> relC1s = new ArrayList<ImportedObjectRelation>();
		final ImportedObjectRelation c1 = new ImportedObjectRelation();
		c1.setEntityId("vid1");
		relC1s.add(c1);
		ballotImport.setContests(relC1s);
		ballots.add(ballotImport);
		electionEventImport.setBallots(ballots);

		final List<ContestImport> contests = new ArrayList<ContestImport>();
		final ContestImport contestImport = new ContestImport();
		contestImport.setAlias("alias");
		contestImport.setDescription("description");
		contestImport.setEntityId("vid1");
		contestImport.setExplanationText("ExplText");
		contestImport.setTitle("title");
		contests.add(contestImport);
		electionEventImport.setContests(contests);

		final List<BallotBoxImport> ballotBoxes = new ArrayList<BallotBoxImport>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setAlias("alias");
		ballotBoxImport.setDateFrom("12/12/2012 12:12");
		ballotBoxImport.setDateTo("12/12/2013 12:12");
		ballotBoxImport.setDescription("description");
		ballotBoxImport.setEntityId("bbid");
		ballotBoxImport.setTimeZone("timezone");
		ballotBoxImport.setTitle("title");
		ballotBoxImport.setGracePeriod("444");
		final ImportedObjectRelation b1 = new ImportedObjectRelation();
		b1.setEntityId("bid1");
		final ImportedObjectRelation ea1 = new ImportedObjectRelation();
		ea1.setEntityId("eaid1");
		ballotBoxImport.setBallot(b1);
		ballotBoxImport.setElectoralAuthority(ea1);
		ballotBoxes.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxes);

		final List<VotingCardSetImport> votingCardSets = new ArrayList<VotingCardSetImport>();
		final VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setAlias("alias");
		votingCardSetImport.setDescription("description");
		votingCardSetImport.setEntityId("vcid1");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("3");
		votingCardSetImport.setTitle("title");
		final ImportedObjectRelation bb1 = new ImportedObjectRelation();
		bb1.setEntityId("bbid1");
		votingCardSetImport.setBallotBox(bb1);
		votingCardSets.add(votingCardSetImport);
		electionEventImport.setVotingCardSets(votingCardSets);

		final List<ElectoralAuthorityImport> electoralAuthorities = new ArrayList<ElectoralAuthorityImport>();
		final ElectoralAuthorityImport electoralAuthorityImport = new ElectoralAuthorityImport();
		electoralAuthorityImport.setAlias("alias");
		electoralAuthorityImport.setDescription("description");
		electoralAuthorityImport.setEntityId("eaid1");
		electoralAuthorityImport.setMinimumThreshold("2");
		electoralAuthorityImport.setTitle("title");
		electoralAuthorities.add(electoralAuthorityImport);
		electionEventImport.setElectoralAuthorities(electoralAuthorities);

		electionEventImports.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEventImports);

		return fullElectionEventDataImportRequest;
	}

}
