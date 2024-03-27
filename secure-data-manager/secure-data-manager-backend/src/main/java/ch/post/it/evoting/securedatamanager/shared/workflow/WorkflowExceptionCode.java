/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

public enum WorkflowExceptionCode {
	// Pre-configure
	// Pre-compute
	NEGATIVE_CHUNK_SIZE,
	// Export
	BAD_SDM_OUTPUT_FOLDER_PATH,
	OUTPUT_FOLDER_MISSING,
	// Import
	CHECK_ZIP_PASSWORD,
	// Request CC keys
	TIME_OUT,
	// Generate print file
	CONFIGURATION_ANONYMIZED_MISSING,
	// Mix download
	VOTER_PORTAL_NOT_ENABLED,
	// Decrypt
	BALLOT_BOX_NOT_CLOSED,
	// General
	CONNECTION_ERROR,
	DEFAULT,
	NONE
}
