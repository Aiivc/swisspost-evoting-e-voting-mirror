/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.exception;

import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;

/**
 * The Class FullElectionEventDataImportProxyException.
 */
public class FullElectionEventDataImportProxyException extends Exception {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -3634012779564665220L;

	/**
	 * The full election event import response.
	 */
	private final FullElectionEventImportResponse fullElectionEventImportResponse;

	/**
	 * Instantiates a new full election event data import proxy exception.
	 *
	 * @param fullElectionEventImportResponse the full election event import response
	 */
	public FullElectionEventDataImportProxyException(final FullElectionEventImportResponse fullElectionEventImportResponse) {
		super();
		this.fullElectionEventImportResponse = fullElectionEventImportResponse;
	}

	/**
	 * Gets the full election event import response.
	 *
	 * @return Returns the fullElectionEventImportResponse.
	 */
	public FullElectionEventImportResponse getFullElectionEventImportResponse() {
		return fullElectionEventImportResponse;
	}
}
