/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import java.util.UUID;

/**
 * The Class CSRFTokenGenerator.
 */
public class CSRFTokenGenerator {

	/**
	 * Generate.
	 *
	 * @return the string
	 */
	public static String generate() {
		String token = UUID.randomUUID().toString();
		token = token.replaceAll("-", "");
		return token;
	}
}
