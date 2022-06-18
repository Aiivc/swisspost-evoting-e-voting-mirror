/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.security.cert.CertificateException;

import org.bouncycastle.cms.CMSException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.securedatamanager.ControlComponentPublicKeysService;
import ch.post.it.evoting.securedatamanager.services.application.exception.ConsistencyCheckException;
import ch.post.it.evoting.securedatamanager.services.application.service.ElectionEventService;
import ch.post.it.evoting.securedatamanager.services.application.service.ExportImportService;
import ch.post.it.evoting.securedatamanager.services.domain.model.operation.OperationResult;
import ch.post.it.evoting.securedatamanager.services.domain.model.operation.OperationsData;
import ch.post.it.evoting.securedatamanager.services.domain.model.operation.OperationsOutputCode;

@ExtendWith(MockitoExtension.class)
class OperationsControllerTest {

	private static final String ERROR = "Error";
	private static final String TEST_PATH = "testPath";
	private static final String ELECTION_EVENT_ALIAS = "eeAlias";
	private static final String ELECTION_EVENT_ID = "a9d805a0d9ef4deeb4b14838f7e8ed8a";
	@Mock
	private ExportImportService exportImportService;
	@Mock
	private ElectionEventService electionEventService;
	@Mock
	private ControlComponentPublicKeysService controlComponentPublicKeysService;

	@Spy
	@InjectMocks
	private OperationsController operationsController;

	@Test
	void testExportOperationPathParameterIsRequired() {
		final OperationsData requestBody = new OperationsData();

		final ResponseEntity<byte[]> exportOperation = operationsController.exportOperation(ELECTION_EVENT_ID, requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exportOperation.getStatusCode());
	}

	@Test
	void testExportOperationElectionEventNotFound() {
		final String electionEventId = "17ccbe962cf341bc93208c26e911090c";
		final OperationsData requestBody = new OperationsData();

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(true);

		final ResponseEntity<byte[]> exportOperation = operationsController.exportOperation(electionEventId, requestBody);

		assertEquals(HttpStatus.NOT_FOUND, exportOperation.getStatusCode());
	}

	@Test
	void testExportOperationCCKeysMissing() {
		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(false);

		final OperationsData requestBody = new OperationsData();
		requestBody.setPath(TEST_PATH);
		final ResponseEntity<byte[]> exportOperation = operationsController.exportOperation(ELECTION_EVENT_ID, requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exportOperation.getStatusCode());
	}

	@Test
	void testExportOperationWhenExportElectionEventError() throws IOException {
		final OperationsData requestBody = new OperationsData();
		requestBody.setElectionEventData(true);

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(true);

		doThrow(new IOException("Export Election Event Error")).when(exportImportService)
				.exportElectionEventWithoutElectionInformation(anyString(), anyString(), anyString());

		when(electionEventService.getElectionEventAlias(anyString())).thenReturn("electionEventAlias");

		final ResponseEntity<byte[]> exportOperation = operationsController.exportOperation(ELECTION_EVENT_ID, requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exportOperation.getStatusCode());
	}

	@Test
	void testExportOperationHappyPath() throws IOException {
		final OperationsData requestBody = new OperationsData();

		when(controlComponentPublicKeysService.exist(anyString())).thenReturn(true);
		when(electionEventService.getElectionEventAlias(ELECTION_EVENT_ID)).thenReturn(ELECTION_EVENT_ALIAS);

		final ResponseEntity<byte[]> exportOperation = operationsController.exportOperation(ELECTION_EVENT_ID, requestBody);

		assertEquals(HttpStatus.OK, exportOperation.getStatusCode());
		assertNull(exportOperation.getBody());
	}

	@Test
	void testImportOperationPathParameterMissing() {
		MockMultipartFile multipartFile = new MockMultipartFile("test", (byte[]) null);
		final ResponseEntity<OperationResult> importOperation = operationsController.importOperation(multipartFile);

		assertEquals(HttpStatus.BAD_REQUEST, importOperation.getStatusCode());
		assertEquals(OperationsOutputCode.MISSING_PARAMETER.value(), importOperation.getBody().getError());
	}

	@Test
	void testImportOperationLoadDatabaseError()
			throws IOException, CertificateException, ConsistencyCheckException, GeneralCryptoLibException, CMSException {

		doThrow(new IOException(ERROR)).when(exportImportService).importDatabase();

		MockMultipartFile multipartFile = new MockMultipartFile("test", new byte[] { 1, 2, 3, 4 });
		final ResponseEntity<OperationResult> importOperation = operationsController.importOperation(multipartFile);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, importOperation.getStatusCode());
		assertEquals(OperationsOutputCode.ERROR_IO_OPERATIONS.value(), importOperation.getBody().getError());
	}

	@Test
	void testImportOperationWhenCallBackError() throws IOException {
		doThrow(new IOException(ERROR)).when(exportImportService).importData(anyString());

		MockMultipartFile multipartFile = new MockMultipartFile("test", new byte[] { 1, 2, 3, 4 });
		final ResponseEntity<OperationResult> importOperation = operationsController.importOperation(multipartFile);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, importOperation.getStatusCode());
		assertEquals(OperationsOutputCode.ERROR_IO_OPERATIONS.value(), importOperation.getBody().getError());
	}

	@Test
	void testImportOperationConsistencyCheckError()
			throws CertificateException, ConsistencyCheckException, GeneralCryptoLibException, CMSException, IOException {
		doThrow(new ConsistencyCheckException("Encryption parameters consistency check between election event data and signed jwt failed."))
				.when(exportImportService).importDatabase();

		MockMultipartFile multipartFile = new MockMultipartFile("test", new byte[] { 1, 2, 3, 4 });
		final ResponseEntity<OperationResult> importOperation = operationsController.importOperation(multipartFile);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, importOperation.getStatusCode());
		assertEquals(OperationsOutputCode.CONSISTENCY_ERROR.value(), importOperation.getBody().getError());
	}

	@Test
	void testImportOperationHappyPath() {
		MockMultipartFile multipartFile = new MockMultipartFile("test", new byte[] { 1, 2, 3, 4 });
		final ResponseEntity<OperationResult> importOperation = operationsController.importOperation(multipartFile);

		assertEquals(HttpStatus.OK, importOperation.getStatusCode());
		assertNull(importOperation.getBody());
	}
}
