/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.batch.batch.exceptions;

/**
 * Implementation of the invalid signature exception
 */
public class InvalidSignatureException extends Exception {

	private static final long serialVersionUID = 7006873886931014849L;

	private static final String ERROR_MESSAGE_TEMPLATE = "The signature of payload for %s %s does not match its contents";

	public InvalidSignatureException(final String entityName, final String entityId) {
		this(String.format(ERROR_MESSAGE_TEMPLATE, entityName, entityId));
	}

	public InvalidSignatureException(final String message) {
		super(message);
	}
}
