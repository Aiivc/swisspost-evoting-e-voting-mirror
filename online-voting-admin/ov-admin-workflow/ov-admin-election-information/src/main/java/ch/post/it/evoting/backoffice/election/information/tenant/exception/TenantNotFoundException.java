/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.tenant.exception;

public class TenantNotFoundException extends RuntimeException {

	private static final long serialVersionUID = -2051932393887962112L;

	public TenantNotFoundException(final String message) {
		super(message);
	}

	public TenantNotFoundException(final String message, final Throwable throwable) {
		super(message, throwable);
	}
}
