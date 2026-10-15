/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.configurevoterportal;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.CONFIGURE_VOTER_PORTAL;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.function.Function;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.online.WebClientFactory;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

import reactor.core.publisher.Mono;

@DisplayName("A ConfigureVoterPortalService")
@ExtendWith(MockitoExtension.class)
class ConfigureVoterPortalServiceTest {

	private static final UUIDGenerator UUID_GENERATOR = UUIDGenerator.getInstance();

	private static WebClientFactory webClientFactory;
	private static WorkflowStepRunner workflowStepRunner;
	private static ConfigureVoterPortalService configureVoterPortalService;

	@BeforeAll
	static void setUpAll() {
		webClientFactory = mock(WebClientFactory.class);
		workflowStepRunner = mock(WorkflowStepRunner.class);
		configureVoterPortalService = new ConfigureVoterPortalService(
				mock(PathResolver.class), mock(WorkflowService.class), webClientFactory, workflowStepRunner);
	}

	@Nested
	@DisplayName("uploadVoterPortalConfiguration with")
	class UploadVoterPortalConfigurationTest {

		private String electionEventId;
		private VoterPortalConfigPayload voterPortalConfigPayload;

		@BeforeEach
		void setUp() {
			reset(webClientFactory, workflowStepRunner);
			electionEventId = UUID_GENERATOR.generate();
			voterPortalConfigPayload = new VoterPortalConfigPayload(electionEventId,
					ImmutableByteArray.of((byte) 0x01), ImmutableByteArray.of((byte) 0x02), ImmutableByteArray.of((byte) 0x03));
		}

		@Test
		@DisplayName("a 409 CONFLICT response throws IllegalStateException reporting the event is already configured")
		void uploadWithConflictResponseThrows() {
			stubWebClientExchangeWithStatus(HttpStatus.CONFLICT);

			final Runnable uploadTask = captureUploadTask();

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class, uploadTask::run);
			assertEquals(
					"The election event is already configured, its voter portal configuration can no longer be changed. [electionEventId: %s]".formatted(
							electionEventId),
					exception.getMessage());
		}

		@Test
		@DisplayName("a 412 PRECONDITION_FAILED response throws IllegalStateException reporting an invalid configuration")
		void uploadWithPreconditionFailedResponseThrows() {
			stubWebClientExchangeWithStatus(HttpStatus.PRECONDITION_FAILED);

			final Runnable uploadTask = captureUploadTask();

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class, uploadTask::run);
			assertEquals("Invalid voter portal configuration. [electionEventId: %s]".formatted(electionEventId), exception.getMessage());
		}

		@Test
		@DisplayName("a 200 OK response completes without throwing")
		void uploadWithOkResponseDoesNotThrow() {
			stubWebClientExchangeWithStatus(HttpStatus.OK);

			final Runnable uploadTask = captureUploadTask();

			assertDoesNotThrow(uploadTask::run);
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrowsExactly(NullPointerException.class,
							() -> configureVoterPortalService.uploadVoterPortalConfiguration(null, voterPortalConfigPayload)),
					() -> assertThrowsExactly(NullPointerException.class,
							() -> configureVoterPortalService.uploadVoterPortalConfiguration(electionEventId, null)));
		}

		@Test
		@DisplayName("a non-UUID election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class,
					() -> configureVoterPortalService.uploadVoterPortalConfiguration("invalidElectionEventId", voterPortalConfigPayload));
		}

		private Runnable captureUploadTask() {
			configureVoterPortalService.uploadVoterPortalConfiguration(electionEventId, voterPortalConfigPayload);

			final ArgumentCaptor<WorkflowTask> workflowTaskCaptor = ArgumentCaptor.forClass(WorkflowTask.class);
			verify(workflowStepRunner).run(eq(CONFIGURE_VOTER_PORTAL), workflowTaskCaptor.capture());
			return workflowTaskCaptor.getValue().runnableTask();
		}

		@SuppressWarnings({ "unchecked", "rawtypes" })
		private void stubWebClientExchangeWithStatus(final HttpStatus responseStatus) {
			final WebClient webClient = mock(WebClient.class);
			final WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
			final WebClient.RequestHeadersSpec requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);

			when(webClientFactory.getWebClient(anyString())).thenReturn(webClient);
			when(webClient.post()).thenReturn(requestBodyUriSpec);
			when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodyUriSpec);
			when(requestBodyUriSpec.body(any(), any(Class.class))).thenReturn(requestHeadersSpec);
			when(requestHeadersSpec.exchangeToMono(any())).thenAnswer(invocation -> {
				final Function<ClientResponse, Mono<ResponseEntity<Void>>> responseHandler = invocation.getArgument(0);
				return responseHandler.apply(ClientResponse.create(responseStatus).build());
			});
		}

	}

	@Nested
	@DisplayName("isUploadAllowed with")
	class IsUploadAllowedTest {

		private String electionEventId;

		@BeforeEach
		void setUp() {
			reset(webClientFactory, workflowStepRunner);
			electionEventId = UUID_GENERATOR.generate();
		}

		@Test
		@DisplayName("a 200 OK response carrying true answers true")
		void allowedResponseAnswersTrue() {
			stubWebClientGetWith(HttpStatus.OK, "true");

			assertTrue(configureVoterPortalService.isUploadAllowed(electionEventId));
		}

		@Test
		@DisplayName("a 200 OK response carrying false answers false")
		void refusedResponseAnswersFalse() {
			stubWebClientGetWith(HttpStatus.OK, "false");

			assertFalse(configureVoterPortalService.isUploadAllowed(electionEventId));
		}

		@Test
		@DisplayName("a non 200 response answers false")
		void unavailableVotingServerAnswersFalse() {
			stubWebClientGetWith(HttpStatus.INTERNAL_SERVER_ERROR, "");

			assertFalse(configureVoterPortalService.isUploadAllowed(electionEventId));
		}

		@Test
		@DisplayName("a non UUID election event id throws FailedValidationException")
		void invalidElectionEventIdThrows() {
			assertThrowsExactly(FailedValidationException.class, () -> configureVoterPortalService.isUploadAllowed("invalid"));
		}

		@SuppressWarnings({ "unchecked", "rawtypes" })
		private void stubWebClientGetWith(final HttpStatus responseStatus, final String body) {
			final WebClient webClient = mock(WebClient.class);
			final WebClient.RequestHeadersUriSpec requestHeadersUriSpec = mock(WebClient.RequestHeadersUriSpec.class);

			when(webClientFactory.getWebClient(anyString())).thenReturn(webClient);
			when(webClient.get()).thenReturn(requestHeadersUriSpec);
			when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersUriSpec);
			when(requestHeadersUriSpec.exchangeToMono(any())).thenAnswer(invocation -> {
				final Function<ClientResponse, Mono<Boolean>> responseHandler = invocation.getArgument(0);
				return responseHandler.apply(
						ClientResponse.create(responseStatus).header("Content-Type", "application/json").body(body).build());
			});
		}

	}

}
