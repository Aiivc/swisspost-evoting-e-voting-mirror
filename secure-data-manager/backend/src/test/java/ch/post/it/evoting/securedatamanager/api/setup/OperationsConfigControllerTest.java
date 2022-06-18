/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.api.setup;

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

@ExtendWith(MockitoExtension.class)
class OperationsConfigControllerTest {

	private static final String ERROR = "Error";

	private static final String ELECTION_EVENT_ALIAS = "eeAlias";

	private static final String BASE64_PRIVATE_KEY = "NDQ0NDQ0NDQ0NDQ0NA";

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
	private OperationsConfigController operationsController;

	@Test
	void testGeneratePreVotingOutputsOperationPrivateKeyInBase64Missing() {
		final OperationsData requestBody = new OperationsData();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> operationsController.generatePreVotingOutputsOperation(ELECTION_EVENT_ID, requestBody));
		assertEquals("PrivateKey parameter is required", exception.getMessage());
	}

	@Test
	void testGeneratePreVotingOutputsOperationWhenCallbackError() throws XMLStreamException, JAXBException, IOException, SAXException {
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

		final ResponseEntity<OperationResult> preVotingOutputs = operationsController.generatePreVotingOutputsOperation(ELECTION_EVENT_ID,
				requestBody);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, preVotingOutputs.getStatusCode());
		assertEquals(ResultCode.GENERAL_ERROR.value(), preVotingOutputs.getBody().getError());
	}

	@Test
	void testGeneratePreVotingOutputsHappyPath() throws XMLStreamException, JAXBException, IOException, SAXException {
		doReturn(result).when(operationsController).getCommands(any());
		final OperationsData requestBody = new OperationsData();
		requestBody.setPrivateKeyInBase64(BASE64_PRIVATE_KEY);

		when(electionEventService.getElectionEventAlias(ELECTION_EVENT_ID)).thenReturn(ELECTION_EVENT_ALIAS);
		when(pathResolver.resolve(anyString())).thenReturn(pathMock);

		final ResponseEntity<OperationResult> preVotingOutputs = operationsController.generatePreVotingOutputsOperation(ELECTION_EVENT_ID,
				requestBody);

		assertEquals(HttpStatus.OK, preVotingOutputs.getStatusCode());
		assertNull(preVotingOutputs.getBody());
	}

	@Test
	void generatePreVotingOutputsOperationWrongElectionEventId() {
		final OperationsData operationsData = new OperationsData();
		assertThrows(FailedValidationException.class, () -> operationsController.generatePreVotingOutputsOperation("34dfasG3", operationsData));
	}

	@Test
	void generatePreVotingOutputsOperationEmptyElectionEventId() {
		final OperationsData operationsData = new OperationsData();
		assertThrows(FailedValidationException.class, () -> operationsController.generatePreVotingOutputsOperation("", operationsData));
	}
}
