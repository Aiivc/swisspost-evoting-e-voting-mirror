/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.exception;

public class CleansingOutputsDownloadServiceException extends RuntimeException {

	private static final long serialVersionUID = 1739724214530186991L;

	public CleansingOutputsDownloadServiceException(final Throwable cause) {
		super(cause);
	}

	public CleansingOutputsDownloadServiceException(final String message) {
		super(message);
	}

	public CleansingOutputsDownloadServiceException(final String message, final Throwable cause) {
		super(message, cause);
	}
}
