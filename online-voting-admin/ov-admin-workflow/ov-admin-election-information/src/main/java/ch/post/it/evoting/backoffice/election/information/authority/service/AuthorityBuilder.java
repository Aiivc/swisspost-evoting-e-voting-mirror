/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.Authority;

/**
 * The Interface AuthorityBuilder.
 */
public interface AuthorityBuilder {

	/**
	 * Builds the.
	 *
	 * @return the electoral authority
	 */
	Authority build();
}
