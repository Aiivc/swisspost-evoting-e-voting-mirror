/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;

import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest.MODE_TYPE;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;

/**
 * The Class ElectionEventDataImportTransformerTest.
 */
public class ElectionEventDataImportTransformerTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	private final ElectionEventDataImportTransformer classUnderTest = new ElectionEventDataImportTransformer();

	@BeforeClass
	public static void setup() {
		ENVIRONMENT_VARIABLES.set("TENANT_ID", "100");
	}

	/**
	 * Test from import to electionEvent create request.
	 */
	@Test
	public void testFromImportToElectionEventCreateRequest() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setTitle("title");
		electionEventImport.setAlias("alias");
		electionEventImport.setDescription("description");
		electionEventImport.setDateFrom("dateFrom");
		electionEventImport.setDateTo("dateTo");
		electionEventImport.setGracePeriod("4444");

		final EncriptionParametersImportRequest encriptionParametersImportRequest = new EncriptionParametersImportRequest();
		encriptionParametersImportRequest.setG("3");
		encriptionParametersImportRequest.setP("101326835539267656086096702810971872183173872962478082855344632027744072632843");
		encriptionParametersImportRequest.setQ("50663417769633828043048351405485936091586936481239041427672316013872036316421");
		encriptionParametersImportRequest.setSeed("");


		/* Execution */
		final CreateUpdateElectionEventRequest createUpdateElectionEventRequest = classUnderTest
				.fromImportToElectionEventCreateRequest(electionEventImport, encriptionParametersImportRequest, Stream.of("3", "5", "7", "11"),
						"some_data".getBytes(StandardCharsets.UTF_8), "some_data".getBytes(StandardCharsets.UTF_8),
						"some_data".getBytes(StandardCharsets.UTF_8));

		/* Verifications */
		assertEquals(electionEventImport.getTitle(), createUpdateElectionEventRequest.getTitle());
		assertEquals(electionEventImport.getAlias(), createUpdateElectionEventRequest.getAlias());
		assertEquals(electionEventImport.getDescription(), createUpdateElectionEventRequest.getDescription());
		assertEquals(electionEventImport.getDateFrom(), createUpdateElectionEventRequest.getDateFrom());
		assertEquals(electionEventImport.getDateTo(), createUpdateElectionEventRequest.getDateTo());
		assertEquals(electionEventImport.getGracePeriod(), createUpdateElectionEventRequest.getGracePeriod());

		assertEquals(MODE_TYPE.CREATE, createUpdateElectionEventRequest.getMode());
	}

}
