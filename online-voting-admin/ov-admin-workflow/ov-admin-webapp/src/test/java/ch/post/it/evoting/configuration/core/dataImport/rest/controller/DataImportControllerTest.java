/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.dataImport.service.impl.CreateFullElectionEventDataRecordResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.bean.ImportEntityCounterHolder;
import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordListResourceWithPagination;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataImportProxy;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataRecordProxy;

/**
 * The Class DataImportControllerTest.
 */
public class DataImportControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final DataImportController classUnderTest = new DataImportController();
	/**
	 * The erroneous data.
	 */
	private final String erroneousData = "erroneous data";
	MockMultipartFile correctAPElectionImportJsonFile;
	MockMultipartFile correctAPElectionImportJsonSignatureFile;
	MockMultipartFile erroneosJsonFile;
	MockMultipartFile encryptionParametersFile;
	MockMultipartFile erroneosParametersFile;
	MockMultipartFile representationParametersFile;
	MockMultipartFile representationParametersFileSignature;
	/**
	 * The mock full election event data import proxy.
	 */
	@Mock
	private FullElectionEventDataImportProxy mockFullElectionEventDataImportProxy;
	/**
	 * The mockfull election event data record proxy.
	 */
	@Mock
	private FullElectionEventDataRecordProxy mockfullElectionEventDataRecordProxy;

	/**
	 * Setup.
	 *
	 * @throws IOException
	 */
	@Before
	public void setup() throws IOException {
		MockitoAnnotations.initMocks(this);

		/* Files Preparation */

		correctAPElectionImportJsonFile = new MockMultipartFile("AP_election_import_Test_alliance_EA1.json",
				"AP_election_import_Test_alliance_EA1.json", "text/plain",
				getClass().getClassLoader().getResourceAsStream("AP_election_import_Test_alliance_EA1.json"));

		correctAPElectionImportJsonSignatureFile = new MockMultipartFile("AP_election_import_Test_alliance_EA1.json.p7",
				"AP_election_import_Test_alliance_EA1.json.p7", "text/plain",
				getClass().getClassLoader().getResourceAsStream("AP_election_import_Test_alliance_EA1.json.p7"));

		encryptionParametersFile = new MockMultipartFile("encryptionParameters20191104192303176000000.json.sign",
				"encryptionParameters20191104192303176000000.json.sign", "text/plain",
				getClass().getClassLoader().getResourceAsStream("encryptionParameters20191104192303176000000.json.sign"));

		representationParametersFile = new MockMultipartFile("representationParametersFile.csv", "representationParametersFile.csv", "text/plain",
				getClass().getClassLoader().getResourceAsStream("primes.csv"));

		representationParametersFileSignature = new MockMultipartFile("representationParametersFile.csv.p7", "representationParametersFile.csv.p7",
				"text/plain", getClass().getClassLoader().getResourceAsStream("primes.csv.p7"));

		erroneosJsonFile = new MockMultipartFile("testJson.txt", "testJson.txt", "text/plain", erroneousData.getBytes(StandardCharsets.UTF_8));

		erroneosParametersFile = new MockMultipartFile("testJson.txt", "testJson.txt", "text/plain", erroneousData.getBytes(StandardCharsets.UTF_8));

	}

	/**
	 * Test import election events happy path.
	 *
	 * @throws JsonProcessingException                   the json processing exception
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy
	 *                                                   exception
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testImportElectionEventsHappyPath() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();

		CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecordResponse = new CreateFullElectionEventDataRecordResponse();

		/* Expectation */
		Mockito.when(mockFullElectionEventDataImportProxy
				.storeImportedData(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(EncriptionParametersImportRequest.class),
						Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class)))
				.thenReturn(fullElectionEventImportResponse);

		Mockito.when(mockfullElectionEventDataRecordProxy
				.createFullElectionEventDataRecord(Mockito.anyString(), Mockito.anyString(), Mockito.any(FullElectionEventImportResponse.class),
						Mockito.any(ImportEntityCounterHolder.class))).thenReturn(createFullElectionEventDataRecordResponse);

		/* Execution */
		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, encryptionParametersFile,
						representationParametersFile, representationParametersFileSignature);

		/* Verification */
		Mockito.verify(mockFullElectionEventDataImportProxy)
				.storeImportedData(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(EncriptionParametersImportRequest.class),
						Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class));

		Mockito.verify(mockfullElectionEventDataRecordProxy)
				.createFullElectionEventDataRecord(Mockito.anyString(), Mockito.anyString(), Mockito.any(FullElectionEventImportResponse.class),
						Mockito.any(ImportEntityCounterHolder.class));

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	/**
	 * Test import election events with response errors.
	 *
	 * @throws JsonProcessingException                   the json processing exception
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy
	 *                                                   exception
	 */
	@Test
	@SuppressWarnings("unchecked")
	public void testImportElectionEventsWithResponseErrors() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();

		CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecordResponse = new CreateFullElectionEventDataRecordResponse();
		createFullElectionEventDataRecordResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectation */
		Mockito.when(mockFullElectionEventDataImportProxy
				.storeImportedData(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(EncriptionParametersImportRequest.class),
						Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class)))
				.thenReturn(fullElectionEventImportResponse);

		Mockito.when(mockfullElectionEventDataRecordProxy
				.createFullElectionEventDataRecord(Mockito.anyString(), Mockito.anyString(), Mockito.any(FullElectionEventImportResponse.class),
						Mockito.any(ImportEntityCounterHolder.class))).thenReturn(createFullElectionEventDataRecordResponse);

		/* Execution */
		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, encryptionParametersFile,
						representationParametersFile, representationParametersFileSignature);

		/* Verification */
		Mockito.verify(mockFullElectionEventDataImportProxy)
				.storeImportedData(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(EncriptionParametersImportRequest.class),
						Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class));

		Mockito.verify(mockfullElectionEventDataRecordProxy)
				.createFullElectionEventDataRecord(Mockito.anyString(), Mockito.anyString(), Mockito.any(FullElectionEventImportResponse.class),
						Mockito.any(ImportEntityCounterHolder.class));

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
	}

	/**
	 * Test import election events with unparsable json.
	 *
	 * @throws JsonProcessingException                   the json processing exception
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy
	 *                                                   exception
	 */
	@Test
	public void testImportElectionEventsWitUnparsableAPImportJson() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(erroneosJsonFile, correctAPElectionImportJsonSignatureFile, encryptionParametersFile,
						representationParametersFile, representationParametersFileSignature);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.json.invalid.file.structure", response.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testImportElectionEventsWitNullAPImportJson() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, null, encryptionParametersFile, representationParametersFile,
						representationParametersFileSignature);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.jsonSignature.empty", response.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testImportElectionEventsWitNullAPImportJsonSignature() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, null, encryptionParametersFile, representationParametersFile,
						representationParametersFileSignature);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.jsonSignature.empty", response.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testImportElectionEventsWithUnparsableEncryptedParametersJson()
			throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, erroneosParametersFile,
						representationParametersFile, representationParametersFileSignature);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.encryptionParameters.parsing.error", response.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testImportElectionEventsWithNullEncryptedParametersJson() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, null, representationParametersFile,
						representationParametersFileSignature);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.encryptionParameters.file.empty", response.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testImportElectionEventsNullRepresentationFile() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, encryptionParametersFile, null,
						representationParametersFileSignature);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.representation.file.empty", response.getBody().getErrors().get(0).getCode());
	}

	@Test
	public void testImportElectionEventsNullRepresentationFileSignature() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, encryptionParametersFile,
						representationParametersFile, null);

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("import", response.getBody().getErrors().get(0).getResource());
		assertEquals("N/A", response.getBody().getErrors().get(0).getField());
		assertEquals("import.representationSignature.file.empty", response.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test import election events throw exception.
	 *
	 * @throws JsonProcessingException                   the json processing exception
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy
	 *                                                   exception
	 */
	@Test
	@SuppressWarnings("unchecked")
	public void testImportElectionEventsThrowException() throws JsonProcessingException, FullElectionEventDataImportProxyException {

		CreateFullElectionEventDataRecordResponse createFullElectionEventDataRecordResponse = new CreateFullElectionEventDataRecordResponse();

		FullElectionEventImportResponse fullElectionEventImportResponse = new FullElectionEventImportResponse();
		fullElectionEventImportResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		FullElectionEventDataImportProxyException fullElectionEventDataImportProxyException = new FullElectionEventDataImportProxyException(
				fullElectionEventImportResponse);

		/* Expectation */
		Mockito.when(mockFullElectionEventDataImportProxy
				.storeImportedData(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(EncriptionParametersImportRequest.class),
						Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class)))
				.thenThrow(fullElectionEventDataImportProxyException);

		Mockito.when(mockfullElectionEventDataRecordProxy
				.createFullElectionEventDataRecord(Mockito.anyString(), Mockito.anyString(), Mockito.any(FullElectionEventImportResponse.class),
						Mockito.any(ImportEntityCounterHolder.class))).thenReturn(createFullElectionEventDataRecordResponse);

		/* Execution */
		ResponseEntity<FullElectionEventImportResponse> response = classUnderTest
				.importElectionEvents(correctAPElectionImportJsonFile, correctAPElectionImportJsonSignatureFile, encryptionParametersFile,
						representationParametersFile, representationParametersFileSignature);

		/* Verification */
		Mockito.verify(mockFullElectionEventDataImportProxy)
				.storeImportedData(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(EncriptionParametersImportRequest.class),
						Mockito.any(Stream.class), Mockito.any(byte[].class), Mockito.any(byte[].class), Mockito.any(byte[].class));

		Mockito.verify(mockfullElectionEventDataRecordProxy)
				.createFullElectionEventDataRecord(Mockito.anyString(), Mockito.anyString(), Mockito.any(FullElectionEventImportResponse.class),
						Mockito.any(ImportEntityCounterHolder.class));

		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("test", response.getBody().getErrors().get(0).getResource());
		assertEquals("test", response.getBody().getErrors().get(0).getField());
		assertEquals("test", response.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test get import record list happy path.
	 */
	@Test
	public void testGetImportRecordListHappyPath() {

		/* Preparation */
		ImportRecordListResourceWithPagination importRecordListResourceWithPagination = new ImportRecordListResourceWithPagination();

		/* Expectation */
		Mockito.when(mockfullElectionEventDataRecordProxy.getImporRecordsWithPagination(Mockito.any(PaginationInfo.class)))
				.thenReturn(importRecordListResourceWithPagination);

		/* Execution */
		ResponseEntity<ImportRecordListResourceWithPagination> response = classUnderTest.getImportRecordList("0", "DESC", "name", "10");

		/* Verification */
		assertNotNull(response.getBody());
	}

	/**
	 * Test get import record list with errors.
	 */
	@Test
	public void testGetImportRecordListWithErrors() {

		/* Preparation */
		ImportRecordListResourceWithPagination importRecordListResourceWithPagination = new ImportRecordListResourceWithPagination();
		importRecordListResourceWithPagination.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectation */
		Mockito.when(mockfullElectionEventDataRecordProxy.getImporRecordsWithPagination(Mockito.any(PaginationInfo.class)))
				.thenReturn(importRecordListResourceWithPagination);

		/* Execution */
		ResponseEntity<ImportRecordListResourceWithPagination> response = classUnderTest.getImportRecordList("0", "DESC", "name", "10");

		/* Verification */
		assertNotNull(response.getBody());
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("test", response.getBody().getErrors().get(0).getResource());
		assertEquals("test", response.getBody().getErrors().get(0).getField());
		assertEquals("test", response.getBody().getErrors().get(0).getCode());
	}
}
