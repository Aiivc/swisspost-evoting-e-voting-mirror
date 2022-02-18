/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

public class CleansingOutputsDownloadException extends Exception {

	public CleansingOutputsDownloadException(final String message) {
		super(message);
	}

	public CleansingOutputsDownloadException(final String message, final Throwable cause) {
		super(message, cause);
	}
}
