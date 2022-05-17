/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.BusinessObjectCounters;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.configuration.core.binding.service.AdministrationAuthorityAndElectionEventsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.locale.rest.resource.ContentLocaleSettingsResource;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ExcludedElectionEvents;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventLockProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventRemoveProxy;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;

/**
 * The Class ElectionEventControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventControllerTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventController classUnderTest = new ElectionEventController();
	private final String erroneousData = "erroneous data";
	private final String electionEventJson = "{\"title\":\"Title 1\",\"alias\":\"Alias 1\",\"description\":\"Description 1\",\"dateFrom\":\"12/12/2012 00:00\",\"dateTo\":\"13/12/2012 00:00\",\"timeZone\":\" 02:00\",\"gracePeriod\":\"0\"}";
	MockMultipartFile erroneosJsonFile;
	MockMultipartFile encryptionParametersFile;
	MockMultipartFile erroneosParametersFile;
	MockMultipartFile representationParametersFile;
	MockMultipartFile representationParametersFileEmpty;
	MockMultipartFile representationParametersFileSignature;
	MockMultipartFile representationParametersFileSignatureEmpty;
	/**
	 * The mocked election proxy.
	 */
	@Mock
	private ElectionEventProxy mockedElectionProxy;
	/**
	 * The mocked election event list resource.
	 */
	@Mock
	private ElectionEventListResourceWithPagination mockedElectionEventListResource;
	/**
	 * The mocked election event remove proxy.
	 */
	@Mock
	private ElectionEventRemoveProxy mockedElectionEventRemoveProxy;
	/**
	 * The mock election event lock proxy.
	 */
	@Mock
	private ElectionEventLockProxy mockElectionEventLockProxy;
	/**
	 * The mock administration authority and election events binding proxy service.
	 */
	@Mock
	private AdministrationAuthorityAndElectionEventsBindingProxyService mockAdministrationAuthorityAndElectionEventsBindingProxyService;
	/**
	 * The mock election event list resource with pagination.
	 */
	@Mock
	private ElectionEventListResourceWithPagination mockElectionEventListResourceWithPagination;
	/**
	 * The mock election event translation service.
	 */
	@Mock
	private ElectionEventTranslationService mockElectionEventTranslationService;

	@BeforeClass
	public static void setupAll() {
		ENVIRONMENT_VARIABLES.set("TENANT_ID", "100");
	}

	/**
	 * Setup.
	 *
	 * @throws IOException
	 * @throws JsonMappingException
	 * @throws JsonParseException
	 */
	@Before
	public void setup() throws JsonParseException, JsonMappingException, IOException {
		encryptionParametersFile = new MockMultipartFile("encryptionParameters20191104192303176000000.json.sign",
				"encryptionParameters20191104192303176000000.json.sign", "text/plain",
				getClass().getClassLoader().getResourceAsStream("encryptionParameters20191104192303176000000.json.sign"));

		representationParametersFile = new MockMultipartFile("representationParametersFile.csv", "representationParametersFile.csv", "text/plain",
				getClass().getClassLoader().getResourceAsStream("primes.csv"));

		representationParametersFileEmpty = new MockMultipartFile("representationParametersFile.csv", "representationParametersFile.csv",
				"text/plain", "".getBytes(StandardCharsets.UTF_8));

		representationParametersFileSignature = new MockMultipartFile("representationParametersFile.csv.p7", "representationParametersFile.csv.p7",
				"text/plain", getClass().getClassLoader().getResourceAsStream("primes.csv.p7"));

		representationParametersFileSignatureEmpty = new MockMultipartFile("representationParametersFile.csv.p7",
				"representationParametersFile.csv.p7", "text/plain", "".getBytes(StandardCharsets.UTF_8));

		erroneosJsonFile = new MockMultipartFile("testJson.txt", "testJson.txt", "text/plain", erroneousData.getBytes(StandardCharsets.UTF_8));

		erroneosParametersFile = new MockMultipartFile("testJson.txt", "testJson.txt", "text/plain", erroneousData.getBytes(StandardCharsets.UTF_8));

	}

	/**
	 * Test get election event normal test1.
	 */
	@Test
	public void testGetElectionEventFieldCheckPath1() {

		/* Preparation */
		ElectionEventListResource electionEventListResource = new ElectionEventListResource();
		ElectionEventResource electionEventResource = new ElectionEventResource();
		electionEventResource.setAlias("alias");
		electionEventResource.setTitle("title");
		electionEventResource.setResourceId("100");
		electionEventResource.setStatus("NEW");
		electionEventListResource.getEntities().add(electionEventResource);

		/* Expectations */
		Mockito.when(mockedElectionProxy.getElectionEvents("id", "100")).thenReturn(electionEventListResource);

		/* Execute */
		ResponseEntity<ElectionEventListResource> result = classUnderTest.getElectionEvents("id", "100");

		/* Verify */
		Mockito.verify(mockedElectionProxy).getElectionEvents("id", "100");

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
	}

	/**
	 * Test get election event with errors.
	 */
	@Test
	public void testGetElectionEventWithErrors() {

		/* Preparation */
		ElectionEventListResource electionEventListResource = new ElectionEventListResource();
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setResource("ElectionEvent");
		error.setField("id");
		error.setCode("election.event.id.field.not.supported");
		errors.add(error);

		List<ResponseError> electionEventListResourceErrors = electionEventListResource.getErrors();

		for (ResponseError responseError : errors) {
			electionEventListResourceErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockedElectionProxy.getElectionEvents("id", "100")).thenReturn(electionEventListResource);

		/* Execute */
		ResponseEntity<ElectionEventListResource> result = classUnderTest.getElectionEvents("id", "100");

		/* Verify */
		Mockito.verify(mockedElectionProxy).getElectionEvents("id", "100");

		/* Assertions */
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test create election event.
	 *
	 * @throws IOException
	 * @throws JsonMappingException
	 * @throws JsonParseException
	 */
	@Test
	public void testCreateElectionEventHappyPath1() throws JsonParseException, JsonMappingException, IOException {

		/* Prepare Data */
		CreateElectionEventResponse response = new CreateElectionEventResponse();
		response.setId("1");

		/* Expectations */
		Mockito.when(mockedElectionProxy.createElectionEvent(Mockito.any(CreateUpdateElectionEventRequest.class))).thenReturn(response);

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, encryptionParametersFile, representationParametersFile,
						representationParametersFileSignature);

		/* Assertions */
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("1", responseEntity.getBody().getId());
	}

	@Test
	public void testCreateElectionEventNullElectionEventJsonParameters() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(null, encryptionParametersFile, representationParametersFile, representationParametersFileSignature);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.json.invalid.file.structure", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventUnparsableElectionEventJsonParameters() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(erroneousData, encryptionParametersFile, representationParametersFile, representationParametersFileSignature);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.json.invalid.file.structure", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventNullEncryptionParameters() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, null, representationParametersFile, representationParametersFileSignature);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.encryptionParameters.file.empty", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventEmptyRepresentations() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, encryptionParametersFile, representationParametersFileEmpty,
						representationParametersFileSignature);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.representation.file.empty", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventNullRepresentations() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, encryptionParametersFile, null, representationParametersFileSignature);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.representation.file.empty", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventNullRepresentationsSignature() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, encryptionParametersFile, representationParametersFile, null);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.representationSignature.file.empty", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventEmptyRepresentationsSignature() throws IOException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, encryptionParametersFile, representationParametersFile,
						representationParametersFileSignatureEmpty);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.representationSignature.file.empty", responseEntity.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testCreateElectionEventWithUnparsableEncryptedParametersJson()
			throws JsonProcessingException, FullElectionEventDataImportProxyException {

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, erroneosParametersFile, representationParametersFile, representationParametersFileSignature);

		/* Assertions */
		assertNotNull(responseEntity.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("import", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("import.encryptionParameters.parsing.error", responseEntity.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test create election event 400 bad request.
	 *
	 * @throws IOException
	 * @throws JsonMappingException
	 * @throws JsonParseException
	 */
	@Test
	public void testCreateElectionEvent400BadRequest() throws JsonParseException, JsonMappingException, IOException {

		/* Prepare Data */
		CreateElectionEventResponse response = new CreateElectionEventResponse();
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("res");
		errors.add(error);

		List<ResponseError> responseErrors = response.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockedElectionProxy.createElectionEvent(Mockito.any(CreateUpdateElectionEventRequest.class))).thenReturn(response);

		/* Execute */
		ResponseEntity<CreateElectionEventResponse> responseEntity = classUnderTest
				.createElectionEvent(electionEventJson, encryptionParametersFile, representationParametersFile,
						representationParametersFileSignature);

		/* Assertions */
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(1, responseEntity.getBody().getErrors().size());
	}

	/**
	 * Test update election events happy path1.
	 */
	@Test
	public void testUpdateElectionEventsHappyPath1() {

		/* Prepare Data */
		CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		request.setDateFrom("12/12/2012");
		request.setDateTo("12/12/2012");

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();
		ElectionEventResource electionEventResource = new ElectionEventResource();
		electionEventResource.setAlias("alias");
		electionEventResource.setTitle("title");
		electionEventResource.setDescription("desc");
		electionEventResource.setResourceId("100");
		electionEventResource.setStatus("NEW");
		electionEventListResource.getEntities().add(electionEventResource);

		/* Expectations */
		Mockito.when(mockedElectionProxy.updateElectionEvents(request, "id", "1")).thenReturn(electionEventListResource);

		/* Execute */
		ResponseEntity<ElectionEventListResource> result = classUnderTest.updateElectionEvents(request, "id", "1");

		assertNotNull(result.getBody());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test update election events not found.
	 */
	@Test
	public void testUpdateElectionEventsNotFound() {

		/* Prepare Data */
		CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		request.setDateFrom("12/12/2012");
		request.setDateTo("12/12/2012");

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();

		ResponseError error = new ResponseError();
		error.setCode("system.test");
		error.setField("field");
		error.setResource("res");
		electionEventListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockedElectionProxy.updateElectionEvents(request, "id", "1")).thenReturn(electionEventListResource);

		/* Execute */
		ResponseEntity<ElectionEventListResource> result = classUnderTest.updateElectionEvents(request, "id", "1");

		assertNotNull(result.getBody().getErrors());
		assertEquals("system.test", result.getBody().getErrors().get(0).getCode());
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
	}

	/**
	 * Test update election events bad request.
	 */
	@Test
	public void testUpdateElectionEventsBadRequest() {

		/* Prepare Data */
		CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		request.setDateFrom("12/12/2012");
		request.setDateTo("12/12/2012");

		ElectionEventListResource electionEventListResource = new ElectionEventListResource();

		ResponseError error = new ResponseError();
		error.setCode("test");
		error.setField("field");
		error.setResource("res");
		electionEventListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockedElectionProxy.updateElectionEvents(request, "id", "1")).thenReturn(electionEventListResource);

		/* Execute */
		ResponseEntity<ElectionEventListResource> result = classUnderTest.updateElectionEvents(request, "id", "1");

		assertNotNull(result.getBody().getErrors());
		assertEquals("test", result.getBody().getErrors().get(0).getCode());
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test get election event overview happy path.
	 */
	@Test
	public void testGetElectionEventOverviewHappyPath() {
		// Preparation
		String electionEventId = "123";
		String title = "Paris Elections 2015";

		ElectionEventOverview electionEventOverview = new ElectionEventOverview();

		BusinessObjectCounters businessObjectCounters = new BusinessObjectCounters();

		businessObjectCounters.setBallotsCount(11);
		businessObjectCounters.setVotationsCount(33);
		businessObjectCounters.setBallotBoxesCount(44);
		businessObjectCounters.setVotingCardSetsCount(55);
		businessObjectCounters.setElectionAuthoritiesCount(66);
		businessObjectCounters.setReportsCount(77);

		electionEventOverview.setTitle(title);
		electionEventOverview.setCounters(businessObjectCounters);

		// Expectations
		when(mockedElectionProxy.getElectionEventOverview(electionEventId)).thenReturn(electionEventOverview);

		// Execution
		ResponseEntity<ElectionEventOverview> responseEntity = classUnderTest.getElectionEventOverview(electionEventId);

		// Verifications
		assertEquals(11, responseEntity.getBody().getCounters().getBallotsCount());
		assertEquals(66, responseEntity.getBody().getCounters().getElectionAuthoritiesCount());
		assertEquals(33, responseEntity.getBody().getCounters().getVotationsCount());
		assertEquals(44, responseEntity.getBody().getCounters().getBallotBoxesCount());
		assertEquals(55, responseEntity.getBody().getCounters().getVotingCardSetsCount());
		assertEquals(66, responseEntity.getBody().getCounters().getElectionAuthoritiesCount());
		assertEquals(77, responseEntity.getBody().getCounters().getReportsCount());
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
	}

	/**
	 * Test get election event overview with errors.
	 */
	@Test
	public void testGetElectionEventOverviewWithErrors() {
		// Preparation
		String electionEventId = "123";
		ElectionEventOverview electionEventOverview = new ElectionEventOverview();

		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);
		electionEventOverview.setId(electionEventId);

		List<ResponseError> electionEventOverviewErrors = electionEventOverview.getErrors();

		for (ResponseError responseError : errors) {
			electionEventOverviewErrors.add(responseError);
		}

		// Expectations
		when(mockedElectionProxy.getElectionEventOverview(electionEventId)).thenReturn(electionEventOverview);

		// Execution
		ResponseEntity<ElectionEventOverview> responseEntity = classUnderTest.getElectionEventOverview(electionEventId);

		// Verifications
		assertEquals("code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals(electionEventId, responseEntity.getBody().getId());
	}

	/**
	 * Test remove election events happy path.
	 */
	@Test
	public void testRemoveElectionEventsHappyPath() {
		/* Prepare Data */
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeElectionEventsResponse = new RemoveEntitiesResponse();
		removeElectionEventsResponse.setResourceType("ElectionEvent");

		/* Expectations */
		Mockito.when(mockedElectionEventRemoveProxy.removeElectionEvents(entitiesToRemove)).thenReturn(removeElectionEventsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeElectionEvents(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove election events with errors.
	 */
	@Test
	public void testRemoveElectionEventsWithErrors() {

		/* Prepare Data */
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeElectionEventsResponse = new RemoveEntitiesResponse();
		removeElectionEventsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockedElectionEventRemoveProxy.removeElectionEvents(entitiesToRemove)).thenReturn(removeElectionEventsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeElectionEvents(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Prepare Data */
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectionEvent");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockedElectionEventRemoveProxy.hasBindings(entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockedElectionEventRemoveProxy).hasBindings(entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectionEvent", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Prepare Data */
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectionEvent");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockedElectionEventRemoveProxy.hasBindings(entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockedElectionEventRemoveProxy).hasBindings(entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectionEvent", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test get election event list not bound to administration authority.
	 */
	@Test
	public void testGetElectionEventListNotBoundToAdministrationAuthority() {

		// Preparation
		String administrationAuthorityId = "bID";
		String offset = "0";
		String orderDirection = "ASC";
		String orderFieldName = "title";
		String size = "10";

		ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		List<String> excludedElectionEventIds = new ArrayList<String>();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventIds);
		excludedElectionEvents.setOffset(offset);
		excludedElectionEvents.setOrderDirection(orderDirection);
		excludedElectionEvents.setOrderFieldName(orderFieldName);
		excludedElectionEvents.setSize(size);

		PaginationInfo paginationInfo = new PaginationInfo(excludedElectionEvents.getOffset(), excludedElectionEvents.getSize(),
				excludedElectionEvents.getOrderFieldName(), excludedElectionEvents.getOrderDirection());

		// Expectations
		when(mockAdministrationAuthorityAndElectionEventsBindingProxyService
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority(eq(administrationAuthorityId),
						eq(excludedElectionEvents.getExcludedElectionEventIds()), argThat(
								argument -> argument.getOffset().equals(offset) && argument.getOrderDirections().equals(orderDirection) &&
										argument.getOrderFieldNames().equals(orderFieldName) && argument.getLimit().equals(size))))
				.thenReturn(mockElectionEventListResourceWithPagination);

		// Execution
		ResponseEntity<ElectionEventListResourceWithPagination> result = classUnderTest
				.getElectionEventListNotBoundToAdministrationAuthority(administrationAuthorityId, excludedElectionEvents);

		// Verifications
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test lock election events happy path.
	 */
	@Test
	public void testLockElectionEventsHappyPath() {
		/* Prepare Data */
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectionEvent");

		/* Expectations */
		Mockito.when(mockElectionEventLockProxy.lockElectionEvents(entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockElectionEvents(entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventLockProxy).lockElectionEvents(entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectionEvent", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock election events with errors.
	 */
	@Test
	public void testLockElectionEventsWithErrors() {
		/* Prepare Data */
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectionEvent");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectionEventLockProxy.lockElectionEvents(entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockElectionEvents(entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventLockProxy).lockElectionEvents(entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectionEvent", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test get content translation locales happy path.
	 */
	@Test
	public void testGetContentTranslationLocalesHappyPath() {

		/* Prepare Data */
		ContentLocaleSettingsResource contentLocaleSettingsResource = new ContentLocaleSettingsResource();
		contentLocaleSettingsResource.setResourceType("ElectionEvent");
		contentLocaleSettingsResource.setDefaultContentLocale("en-GB");
		contentLocaleSettingsResource.getSupportedContentLocales().add("en-GB");
		contentLocaleSettingsResource.getSupportedContentLocales().add("fr-CH");
		contentLocaleSettingsResource.getSupportedContentLocales().add("de-CH");

		/* Expectations */
		Mockito.when(mockElectionEventTranslationService.getContentLocaleSettings("1")).thenReturn(contentLocaleSettingsResource);

		/* Execution */
		ResponseEntity<ContentLocaleSettingsResource> result = classUnderTest.getContentTranslationLocales("1");

		/* Verification */

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectionEvent", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
		assertEquals("en-GB", result.getBody().getDefaultContentLocale());
		assertEquals(3, result.getBody().getSupportedContentLocales().size());
	}

	/**
	 * Test get content translation locales with errors.
	 */
	@Test
	public void testGetContentTranslationLocalesWithErrors() {

		/* Prepare Data */
		ContentLocaleSettingsResource contentLocaleSettingsResource = new ContentLocaleSettingsResource();
		contentLocaleSettingsResource.setResourceType("ElectionEvent");
		contentLocaleSettingsResource.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectionEventTranslationService.getContentLocaleSettings("1")).thenReturn(contentLocaleSettingsResource);

		/* Execution */
		ResponseEntity<ContentLocaleSettingsResource> result = classUnderTest.getContentTranslationLocales("1");

		/* Verification */

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectionEvent", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}
}
