/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static ch.post.it.evoting.securedatamanager.shared.Constants.MIXING_FAILED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.BALLOT_BOX_MIXING_ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CONNECTION_ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.MIX_BALLOT_BOX;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.MIX_DOWNLOAD;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("WorkflowExceptionHandler")
class WorkflowExceptionHandlerTest {

	private static WorkflowExceptionHandler handler;

	@BeforeAll
	static void setUpAll() {
		handler = new WorkflowExceptionHandler();
	}

	@Nested
	@DisplayName("handles mixing failure exceptions")
	class MixingFailureHandling {

		@Test
		@DisplayName("MIX_BALLOT_BOX step with MIXING_FAILED_MESSAGE returns BALLOT_BOX_MIXING_ERROR")
		void mixBallotBoxMixingFailedMessage() {
			final String message = String.format("Mixing failed. [electionEventId: %s, ballotBoxId: %s]", "test-election", "test-ballot");
			final IllegalStateException exception = new IllegalStateException(message);
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(MIX_BALLOT_BOX, wrappedException);

			assertEquals(BALLOT_BOX_MIXING_ERROR, code);
		}

		@Test
		@DisplayName("MIX_DOWNLOAD step with MIXING_FAILED_MESSAGE returns BALLOT_BOX_MIXING_ERROR")
		void mixDownloadMixingFailedMessage() {
			final String message = String.format("Mixing failed. [electionEventId: %s, ballotBoxId: %s]", "test-election", "test-ballot");
			final IllegalStateException exception = new IllegalStateException(message);
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(MIX_DOWNLOAD, wrappedException);

			assertEquals(BALLOT_BOX_MIXING_ERROR, code);
		}

		@Test
		@DisplayName("MIX_BALLOT_BOX step with generic IllegalStateException returns CONNECTION_ERROR")
		void mixBallotBoxGenericIllegalStateException() {
			final IllegalStateException exception = new IllegalStateException("Some other error");
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(MIX_BALLOT_BOX, wrappedException);

			assertEquals(CONNECTION_ERROR, code);
		}

		@Test
		@DisplayName("MIX_DOWNLOAD step with generic IllegalStateException returns CONNECTION_ERROR")
		void mixDownloadGenericIllegalStateException() {
			final IllegalStateException exception = new IllegalStateException("Some other error");
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(MIX_DOWNLOAD, wrappedException);

			assertEquals(CONNECTION_ERROR, code);
		}
	}
}
