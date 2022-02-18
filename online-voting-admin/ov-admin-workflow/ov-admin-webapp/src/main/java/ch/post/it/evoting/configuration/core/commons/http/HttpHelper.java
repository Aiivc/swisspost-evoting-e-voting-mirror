/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.http;

import java.util.List;

import org.springframework.http.HttpStatus;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class HttpHelper.
 */
public class HttpHelper {

	/**
	 * Resolve error.
	 *
	 * @param errors the errors
	 * @return the http status
	 */
	public static HttpStatus resolveError(final List<ResponseError> errors) {

		HttpStatus status = HttpStatus.BAD_REQUEST;

		for (final ResponseError error : errors) {
			if (error.getCode().startsWith("system.")) {
				status = HttpStatus.NOT_FOUND;
				break;
			}
		}
		return status;
	}
}
