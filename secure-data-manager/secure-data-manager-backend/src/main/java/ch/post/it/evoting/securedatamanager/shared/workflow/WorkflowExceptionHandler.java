/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static ch.post.it.evoting.securedatamanager.shared.Constants.BALLOT_BOX_CANNOT_BE_MIXED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.BALLOT_BOX_NOT_CLOSED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_READ_MANIFEST_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_UNZIP_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_MISSING_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.DOWNLOAD_UNSUCCESSFUL_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.GET_STATUS_UNSUCCESSFUL_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_STEP_NOT_EXIST_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.START_ONLINE_MIXING_FAILED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.TOO_SMALL_CHUNK_SIZE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.UNSUCCESSFUL_RESPONSE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.UPLOAD_ELECTION_EVENT_CONTEXT_FAILED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.USB_DIRECTORY_NOT_A_DIRECTORY_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.VOTER_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.BAD_SDM_OUTPUT_FOLDER_PATH;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.BALLOT_BOX_NOT_CLOSED;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CHECK_ZIP_PASSWORD;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CONFIGURATION_ANONYMIZED_MISSING;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.CONNECTION_ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.DEFAULT;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.IMPORT_STEP_NOT_EXIST;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.NEGATIVE_CHUNK_SIZE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.OUTPUT_FOLDER_MISSING;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.TIME_OUT;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.USB_DIRECTORY_NOT_EXIST;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.VOTER_PORTAL_NOT_ENABLED;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.InvalidPathException;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class WorkflowExceptionHandler {

	public WorkflowExceptionCode handleException(final WorkflowStep workflowStep, final Throwable throwable) {
		final WorkflowStep step = checkNotNull(workflowStep);
		final Throwable toCheck = checkNotNull(throwable).getCause();
		switch (step) {
		// case PRE_CONFIGURE is treated in default
		case PRE_COMPUTE -> {
			if (toCheck instanceof IllegalArgumentException && toCheck.getMessage().equals(TOO_SMALL_CHUNK_SIZE_MESSAGE)) {
				return NEGATIVE_CHUNK_SIZE;
			}
			return DEFAULT;
		}
		case EXPORT_TO_ONLINE_1, EXPORT_TO_SETUP_2, EXPORT_TO_ONLINE_3, EXPORT_TO_ONLINE_4, EXPORT_TO_TALLY_5, SETUP_DATA_COLLECTION, TALLY_DATA_COLLECTION -> {
			return handleExportException(toCheck);
		}
		case IMPORT_FROM_SETUP_1, IMPORT_FROM_ONLINE_2, IMPORT_FROM_SETUP_3, IMPORT_FROM_SETUP_4, IMPORT_FROM_ONLINE_5 -> {
			if (toCheck instanceof UncheckedIOException && (toCheck.getMessage().equals(CANNOT_UNZIP_FILE_MESSAGE) || toCheck.getMessage()
					.equals(CANNOT_READ_MANIFEST_FILE_MESSAGE))) {
				return CHECK_ZIP_PASSWORD;
			}
			if (toCheck instanceof IllegalArgumentException && toCheck.getMessage().startsWith(USB_DIRECTORY_NOT_A_DIRECTORY_MESSAGE)) {
				return USB_DIRECTORY_NOT_EXIST;
			}
			if (toCheck instanceof NullPointerException && toCheck.getMessage().startsWith(IMPORT_STEP_NOT_EXIST_MESSAGE)) {
				return IMPORT_STEP_NOT_EXIST;
			}
			if (toCheck instanceof IllegalStateException && toCheck.getMessage().startsWith(IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP_MESSAGE)) {
				return IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP;
			}
			if (toCheck instanceof IllegalStateException && toCheck.getMessage()
					.startsWith(IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_MESSAGE)) {
				return IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT;
			}
			return DEFAULT;
		}
		case REQUEST_CC_KEYS -> {
			return handleConnectionException(toCheck, UPLOAD_ELECTION_EVENT_CONTEXT_FAILED_MESSAGE);
		}
		case COMPUTE -> {
			return handleConnectionException(toCheck, GET_STATUS_UNSUCCESSFUL_MESSAGE);
		}
		case DOWNLOAD, DOWNLOAD_BALLOT_BOX -> {
			return handleConnectionException(toCheck, DOWNLOAD_UNSUCCESSFUL_MESSAGE);
		}
		// case GENERATE treated in default
		case GENERATE_PRINT_FILE -> {
			if (toCheck instanceof IllegalStateException && toCheck.getMessage().startsWith(CONFIG_FILE_MISSING_MESSAGE)) {
				return CONFIGURATION_ANONYMIZED_MISSING;
			}
			return DEFAULT;
		}
		case UPLOAD_CONFIGURATION_1, UPLOAD_CONFIGURATION_2 -> {
			return handleConnectionException(toCheck, UNSUCCESSFUL_RESPONSE_MESSAGE);
		}
		// case CONSTITUTE_ELECTORAL_BOARD treated in default
		case MIX_DOWNLOAD -> {
			if (toCheck instanceof IllegalStateException && toCheck.getMessage().equals(VOTER_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE)) {
				return VOTER_PORTAL_NOT_ENABLED;
			}
			return handleConnectionException(toCheck, START_ONLINE_MIXING_FAILED_MESSAGE);
		}
		case DECRYPT -> {
			if (toCheck instanceof IllegalStateException && (toCheck.getMessage().startsWith(BALLOT_BOX_CANNOT_BE_MIXED_MESSAGE)
					|| toCheck.getMessage().startsWith(BALLOT_BOX_NOT_CLOSED_MESSAGE))) {
				return BALLOT_BOX_NOT_CLOSED;
			}
			return DEFAULT;
		}
		default -> {
			return DEFAULT;
		}
		}
	}

	private static WorkflowExceptionCode handleConnectionException(final Throwable toCheck, final String unsuccessfulResponse) {
		switch (toCheck) {
		case UncheckedIOException e -> {
			return CONNECTION_ERROR;
		}
		case IllegalStateException e -> {
			if (e.getMessage().startsWith(unsuccessfulResponse)) {
				return TIME_OUT;
			}
			return CONNECTION_ERROR;
		}
		case WebClientRequestException e -> {
			return CONNECTION_ERROR;
		}
		case WebClientResponseException e -> {
			return CONNECTION_ERROR;
		}
		default -> {
			return DEFAULT;
		}
		}
	}

	private WorkflowExceptionCode handleExportException(final Throwable throwable) {
		final Throwable toCheck = checkNotNull(throwable);
		if (toCheck instanceof InvalidPathException) {
			return BAD_SDM_OUTPUT_FOLDER_PATH;
		}
		if (toCheck instanceof IOException) {
			return OUTPUT_FOLDER_MISSING;
		}
		if (toCheck instanceof UncheckedIOException) {
			return OUTPUT_FOLDER_MISSING;
		}
		return DEFAULT;
	}
}
