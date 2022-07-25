/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.api.tally;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import javax.xml.bind.JAXBException;
import javax.xml.stream.XMLStreamException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.xml.sax.SAXException;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.integration.plugin.ExecutionListener;
import ch.post.it.evoting.securedatamanager.integration.plugin.ResultCode;
import ch.post.it.evoting.securedatamanager.integration.plugin.SequentialExecutor;
import ch.post.it.evoting.securedatamanager.services.application.service.ElectionEventService;
import ch.post.it.evoting.securedatamanager.services.domain.model.operation.OperationResult;
import ch.post.it.evoting.securedatamanager.services.domain.model.operation.OperationsData;
import ch.post.it.evoting.securedatamanager.services.domain.model.operation.OperationsOutputCode;

@ExtendWith(MockitoExtension.class)
class OperationsTallyControllerTest {

	private static final String ERROR = "Error";
	private static final String BB_DOWNLOADED = "bb_downloaded";
	private static final String ELECTION_EVENT_ALIAS = "eeAlias";
	private static final String BALLOT_BOX_STATUS = "ballotBoxStatus";
	private static final String BASE64_PRIVATE_KEY = "NDQ0NDQ0NDQ0NDQ0NA";
	private static final String INVALID_ELECTION_EVENT_ID = "invalid-ee-id";
	private static final String ELECTION_EVENT_ID = "a9d805a0d9ef4deeb4b14838f7e8ed8a";

	private final List<String> result = Collections.singletonList("command");

	@Mock
	private Path pathMock;
	@Mock
	private PathResolver pathResolver;
	@Mock
	private SequentialExecutor sequentialExecutor;
	@Mock
	private ElectionEventService electionEventService;
	@Spy
	@InjectMocks
	private OperationsTallyController operationsController;

	@Test
	void testGeneratePostVotingOutputsOperationPrivateKeyInBase64Missing() {
		final OperationsData requestBody = new OperationsData();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> operationsController.generatePostVotingOutputsOperation(ELECTION_EVENT_ID, BALLOT_BOX_STATUS, requestBody));
		assertEquals("PrivateKey parameter is required", exception.getMessage());
	}

	@Test
	void testGeneratePostVotingOutputsOperationErrorStatusNameNoEnumConstant() {
		final OperationsData requestBody = new OperationsData();
		requestBody.setPrivateKeyInBase64(BASE64_PRIVATE_KEY);

		final ResponseEntity<OperationResult> postVotingOutputs = operationsController
				.generatePostVotingOutputsOperation(ELECTION_EVENT_ID, BALLOT_BOX_STATUS, requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, postVotingOutputs.getStatusCode());
		assertEquals(OperationsOutputCode.ERROR_STATUS_NAME.value(), postVotingOutputs.getBody().getError());
	}

	@Test
	void testGeneratePostVotingOutputsOperationStatusNameErrorPhaseNameNull() {
		final String ballotBoxStatus = "new";
		final OperationsData requestBody = new OperationsData();
		requestBody.setPrivateKeyInBase64(BASE64_PRIVATE_KEY);

		final ResponseEntity<OperationResult> postVotingOutputs = operationsController
				.generatePostVotingOutputsOperation(ELECTION_EVENT_ID, ballotBoxStatus, requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, postVotingOutputs.getStatusCode());
		assertEquals(OperationsOutputCode.ERROR_STATUS_NAME.value(), postVotingOutputs.getBody().getError());
	}

	@Test
	void testGeneratePostVotingOutputsOperationWhenCallbackError() throws XMLStreamException, JAXBException, IOException, SAXException {
		doReturn(result).when(operationsController).getCommands(any());
		final OperationsData requestBody = new OperationsData();
		requestBody.setPrivateKeyInBase64(BASE64_PRIVATE_KEY);

		when(electionEventService.getElectionEventAlias(ELECTION_EVENT_ID)).thenReturn(ELECTION_EVENT_ALIAS);
		when(pathResolver.resolve(anyString())).thenReturn(pathMock);

		doAnswer((Answer<ExecutionListener>) invocation -> {
			final Object[] args = invocation.getArguments();
			final ExecutionListener callback = (ExecutionListener) args[2];
			callback.onError(ResultCode.GENERAL_ERROR.value());
			callback.onMessage(ERROR);
			return null;
		}).when(sequentialExecutor).execute(any(), any(), any(ExecutionListener.class));

		final ResponseEntity<OperationResult> postVotingOutputs = operationsController
				.generatePostVotingOutputsOperation(ELECTION_EVENT_ID, BB_DOWNLOADED, requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, postVotingOutputs.getStatusCode());
		assertEquals(ResultCode.GENERAL_ERROR.value(), postVotingOutputs.getBody().getError());
	}

	@Test
	void testGeneratePostVotingOutputsOperationHappyPath() throws XMLStreamException, JAXBException, IOException, SAXException {
		doReturn(result).when(operationsController).getCommands(any());
		final OperationsData requestBody = new OperationsData();
		requestBody.setPrivateKeyInBase64(BASE64_PRIVATE_KEY);

		when(electionEventService.getElectionEventAlias(ELECTION_EVENT_ID)).thenReturn(ELECTION_EVENT_ALIAS);
		when(pathResolver.resolve(anyString())).thenReturn(pathMock);

		final ResponseEntity<OperationResult> postVotingOutputs = operationsController
				.generatePostVotingOutputsOperation(ELECTION_EVENT_ID, BB_DOWNLOADED, requestBody);

		assertEquals(HttpStatus.OK, postVotingOutputs.getStatusCode());
		assertNull(postVotingOutputs.getBody());
	}

	@Test
	void testGeneratePostVotingOutputsOperationInvalidEEId() {
		final OperationsData requestBody = new OperationsData();
		requestBody.setPrivateKeyInBase64(BASE64_PRIVATE_KEY);

		final ResponseEntity<OperationResult> postVotingOutputs = operationsController
				.generatePostVotingOutputsOperation(ELECTION_EVENT_ID, BB_DOWNLOADED, requestBody);

		assertEquals(HttpStatus.NOT_FOUND, postVotingOutputs.getStatusCode());
		assertEquals(OperationsOutputCode.MISSING_PARAMETER.value(), postVotingOutputs.getBody().getError());
	}

	@Test
	void generatePostVotingOutputsOperationWrongElectionEventId() {
		final OperationsData operationsData = new OperationsData();
		assertThrows(FailedValidationException.class,
				() -> operationsController.generatePostVotingOutputsOperation(INVALID_ELECTION_EVENT_ID, BALLOT_BOX_STATUS, operationsData));
	}

}
