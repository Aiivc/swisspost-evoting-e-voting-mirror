/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data;

import java.util.Date;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;

/**
 * The Interface ElectoralAuthorityDefaultDataBuilder.
 */
public interface ElectoralAuthorityDefaultDataBuilder {

	/**
	 * Builds the electoral authority.
	 *
	 * @param electionEvent the election event
	 * @param currentDate   the current date
	 * @return the electoral authority
	 */
	ElectoralAuthority buildElectoralAuthority(final ElectionEvent electionEvent, final Date currentDate);
}
