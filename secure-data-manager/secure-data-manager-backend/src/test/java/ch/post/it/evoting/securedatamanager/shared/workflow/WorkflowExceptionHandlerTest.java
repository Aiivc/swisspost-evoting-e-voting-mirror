/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_READ_MANIFEST_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_UNZIP_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.ELECTION_EVENT_ALREADY_CONFIGURED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.BALLOT_BOX_MIXING_ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CHECK_ZIP_PASSWORD;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CONFIGURE_VOTER_PORTAL_ALREADY_CONFIGURED;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CONFIGURE_VOTER_PORTAL_INVALID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CONNECTION_ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.DEFAULT;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.CONFIGURE_VOTER_PORTAL;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.MIX_BALLOT_BOX;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.MIX_DOWNLOAD;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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

	@Nested
	@DisplayName("handles import failure exceptions")
	class ImportFailureHandlingTest {

		@ParameterizedTest
		@EnumSource(value = WorkflowStep.class, names = { "IMPORT_FROM_SETUP_1", "IMPORT_FROM_ONLINE_2", "IMPORT_FROM_SETUP_3",
				"IMPORT_FROM_SETUP_4", "IMPORT_FROM_ONLINE_5" })
		@DisplayName("import step with CANNOT_UNZIP_FILE_MESSAGE returns CHECK_ZIP_PASSWORD")
		void importStepUnzipFailure(final WorkflowStep step) {
			final UncheckedIOException exception = new UncheckedIOException(CANNOT_UNZIP_FILE_MESSAGE, new IOException());
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(step, wrappedException);

			assertEquals(CHECK_ZIP_PASSWORD, code);
		}

		@ParameterizedTest
		@EnumSource(value = WorkflowStep.class, names = { "IMPORT_FROM_SETUP_1", "IMPORT_FROM_ONLINE_2", "IMPORT_FROM_SETUP_3",
				"IMPORT_FROM_SETUP_4", "IMPORT_FROM_ONLINE_5" })
		@DisplayName("import step with CANNOT_READ_MANIFEST_FILE_MESSAGE returns CHECK_ZIP_PASSWORD")
		void importStepManifestReadFailure(final WorkflowStep step) {
			final UncheckedIOException exception = new UncheckedIOException(CANNOT_READ_MANIFEST_FILE_MESSAGE, new IOException());
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(step, wrappedException);

			assertEquals(CHECK_ZIP_PASSWORD, code);
		}
	}

	@Nested
	@DisplayName("handles configure voter portal failure exceptions")
	class ConfigureVoterPortalFailureHandlingTest {

		private String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("CONFIGURE_VOTER_PORTAL step with ELECTION_EVENT_ALREADY_CONFIGURED_MESSAGE returns CONFIGURE_VOTER_PORTAL_ALREADY_CONFIGURED")
		void configureVoterPortalAlreadyConfiguredMessage() {
			final String message = "%s [electionEventId: %s]".formatted(ELECTION_EVENT_ALREADY_CONFIGURED_MESSAGE, electionEventId);
			final IllegalStateException exception = new IllegalStateException(message);
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(CONFIGURE_VOTER_PORTAL, wrappedException);

			assertEquals(CONFIGURE_VOTER_PORTAL_ALREADY_CONFIGURED, code);
		}

		@Test
		@DisplayName("CONFIGURE_VOTER_PORTAL step with another IllegalStateException message returns CONFIGURE_VOTER_PORTAL_INVALID")
		void configureVoterPortalOtherMessage() {
			final String message = "Invalid voter portal configuration. [electionEventId: %s]".formatted(electionEventId);
			final IllegalStateException exception = new IllegalStateException(message);
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(CONFIGURE_VOTER_PORTAL, wrappedException);

			assertEquals(CONFIGURE_VOTER_PORTAL_INVALID, code);
		}

		@Test
		@DisplayName("CONFIGURE_VOTER_PORTAL step with a message-less IllegalStateException returns CONFIGURE_VOTER_PORTAL_INVALID")
		void configureVoterPortalMessageLessIllegalStateException() {
			final IllegalStateException exception = new IllegalStateException();
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(CONFIGURE_VOTER_PORTAL, wrappedException);

			assertEquals(CONFIGURE_VOTER_PORTAL_INVALID, code);
		}

		@Test
		@DisplayName("CONFIGURE_VOTER_PORTAL step with a cause other than IllegalStateException returns DEFAULT")
		void configureVoterPortalOtherException() {
			final IOException exception = new IOException();
			final RuntimeException wrappedException = new RuntimeException(exception);

			final WorkflowExceptionCode code = handler.handleException(CONFIGURE_VOTER_PORTAL, wrappedException);

			assertEquals(DEFAULT, code);
		}
	}
}
