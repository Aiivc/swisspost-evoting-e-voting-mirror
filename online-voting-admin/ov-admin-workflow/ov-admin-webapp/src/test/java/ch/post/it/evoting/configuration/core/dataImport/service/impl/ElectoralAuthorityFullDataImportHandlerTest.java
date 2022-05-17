/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;

@RunWith(MockitoJUnitRunner.class)
public class ElectoralAuthorityFullDataImportHandlerTest {

	@InjectMocks
	private final ElectoralAuthorityFullDataImportHandler classUnderTest = new ElectoralAuthorityFullDataImportHandler();

	@Mock
	private ElectoralAuthorityDataImportTransformer mockElectoralAuthorityDataImportTransformer;

	@Mock
	private ElectoralAuthorityProxy mockElectoralAuthorityProxy;

	@Test
	public void testDoElectoralAuthorityCreateHappyPath() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final ElectoralAuthorityImport electoralAuthorityImport = new ElectoralAuthorityImport();
		electoralAuthorityImport.setEntityId("extId1");
		electoralAuthorityImport.setAlias("alias");
		electoralAuthorityImport.setMinimumThreshold("1");
		electoralAuthorityImport.setTitle("title");
		electoralAuthorityImport.setDescription("descr");
		final List<ElectoralAuthorityImport> electoralAuthorityImports = new ArrayList<ElectoralAuthorityImport>();
		electoralAuthorityImports.add(electoralAuthorityImport);
		electionEventImport.setElectoralAuthorities(electoralAuthorityImports);

		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelation = new HashMap<String, String>();
		electoralAuthoritiesIdsAndExternalIdsRelation.put("extId1", "id1");

		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = new CreateElectoralAuthorityResponse();

		final CreateUpdateElectoralAuthorityRequest createElectoralAuthorityRequest = new CreateUpdateElectoralAuthorityRequest();

		/* Expectations */
		Mockito.when(
						mockElectoralAuthorityDataImportTransformer.fromImportToElectoralAuthorityCreateRequest(electoralAuthorityImport, electionEventId))
				.thenReturn(createElectoralAuthorityRequest);

		Mockito.when(mockElectoralAuthorityProxy.createElectoralAuthority(createElectoralAuthorityRequest))
				.thenReturn(createElectoralAuthorityResponse);

		/* Execution */
		classUnderTest.doElectoralAuthorityCreate(electionEventImport, electionEventId, electoralAuthoritiesIdsAndExternalIdsRelation, errors);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityDataImportTransformer)
				.fromImportToElectoralAuthorityCreateRequest(electoralAuthorityImport, electionEventId);

		Mockito.verify(mockElectoralAuthorityProxy).createElectoralAuthority(createElectoralAuthorityRequest);

		assertEquals(0, errors.size());
		assertEquals(1, electoralAuthoritiesIdsAndExternalIdsRelation.size());
	}

	@Test
	public void testDoElectoralAuthorityCreateWithErrors() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final ElectoralAuthorityImport electoralAuthorityImport = new ElectoralAuthorityImport();
		electoralAuthorityImport.setEntityId("extId1");
		electoralAuthorityImport.setAlias("alias");
		electoralAuthorityImport.setMinimumThreshold("1");
		electoralAuthorityImport.setTitle("title");
		electoralAuthorityImport.setDescription("descr");
		final List<ElectoralAuthorityImport> electoralAuthorityImports = new ArrayList<ElectoralAuthorityImport>();
		electoralAuthorityImports.add(electoralAuthorityImport);
		electionEventImport.setElectoralAuthorities(electoralAuthorityImports);

		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelation = new HashMap<String, String>();

		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = new CreateElectoralAuthorityResponse();
		createElectoralAuthorityResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		final CreateUpdateElectoralAuthorityRequest createElectoralAuthorityRequest = new CreateUpdateElectoralAuthorityRequest();

		/* Expectations */
		Mockito.when(
						mockElectoralAuthorityDataImportTransformer.fromImportToElectoralAuthorityCreateRequest(electoralAuthorityImport, electionEventId))
				.thenReturn(createElectoralAuthorityRequest);

		Mockito.when(mockElectoralAuthorityProxy.createElectoralAuthority(createElectoralAuthorityRequest))
				.thenReturn(createElectoralAuthorityResponse);

		/* Execution */
		classUnderTest.doElectoralAuthorityCreate(electionEventImport, electionEventId, electoralAuthoritiesIdsAndExternalIdsRelation, errors);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityDataImportTransformer)
				.fromImportToElectoralAuthorityCreateRequest(electoralAuthorityImport, electionEventId);

		Mockito.verify(mockElectoralAuthorityProxy).createElectoralAuthority(createElectoralAuthorityRequest);

		assertEquals(1, errors.size());
		assertEquals(0, electoralAuthoritiesIdsAndExternalIdsRelation.size());
	}

	@Test
	public void testDoElectoralAuthorityCreateNullImport() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelation = new HashMap<String, String>();

		/* Execution */
		classUnderTest.doElectoralAuthorityCreate(electionEventImport, electionEventId, electoralAuthoritiesIdsAndExternalIdsRelation, errors);

		/* Verification */
		assertEquals(0, errors.size());
	}

}
