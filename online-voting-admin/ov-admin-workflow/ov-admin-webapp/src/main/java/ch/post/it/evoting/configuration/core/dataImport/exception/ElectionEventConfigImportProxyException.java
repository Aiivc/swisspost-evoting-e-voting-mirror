/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.exception;

import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventConfigImportResponse;

/**
 * The Class ElectionEventConfigImportProxyException.
 */
public class ElectionEventConfigImportProxyException extends Exception {
	private static final long serialVersionUID = 5776238372569047493L;

	/**
	 * The election event config import response.
	 */
	private final ElectionEventConfigImportResponse electionEventConfigImportResponse;

	/**
	 * Instantiates a new full election event data import proxy exception.
	 *
	 * @param electionEventConfigImportResponse the full election event import response
	 */
	public ElectionEventConfigImportProxyException(final ElectionEventConfigImportResponse electionEventConfigImportResponse) {
		super();
		this.electionEventConfigImportResponse = electionEventConfigImportResponse;
	}

	/**
	 * Gets the election event config import response.
	 *
	 * @return Returns the electionEventConfigImportResponse.
	 */
	public ElectionEventConfigImportResponse getElectionEventConfigImportResonse() {
		return electionEventConfigImportResponse;
	}
}
