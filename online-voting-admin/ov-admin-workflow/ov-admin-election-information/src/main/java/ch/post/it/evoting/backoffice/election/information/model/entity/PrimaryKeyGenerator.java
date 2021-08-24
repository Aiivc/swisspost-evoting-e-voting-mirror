/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.util.UUID;

/**
 * The Class PrimaryKeyGenerator.
 */
public class PrimaryKeyGenerator {

	/**
	 * Generate.
	 *
	 * @return the string
	 */
	public static String generate() {
		String pk = UUID.randomUUID().toString();
		pk = pk.replaceAll("-", "");
		return pk;
	}
}
