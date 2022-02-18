/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import java.util.Date;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.data.ElectoralAuthorityDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ElectoralAuthorityDefaultDataBuilderImpl.
 */
@Component
public class ElectoralAuthorityDefaultDataBuilderImpl implements ElectoralAuthorityDefaultDataBuilder {

	/**
	 * Builds the electoral authority.
	 *
	 * @param electionEvent the election event
	 * @param currentDate   the current date
	 * @return the electoral authority
	 */
	@Override
	public ElectoralAuthority buildElectoralAuthority(final ElectionEvent electionEvent, final Date currentDate) {

		final ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		electoralBoardMember1.setId(PrimaryKeyGenerator.generate());
		electoralBoardMember1.setName("Member 1");
		electoralBoardMember1.setOrder(0);

		final ElectoralBoardMember electoralBoardMember2 = new ElectoralBoardMember();
		electoralBoardMember2.setId(PrimaryKeyGenerator.generate());
		electoralBoardMember2.setName("Member 2");
		electoralBoardMember2.setOrder(1);

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(PrimaryKeyGenerator.generate());
		electoralAuthority.setTitle("Default Electoral Authority Title");
		electoralAuthority.setAlias("Default EA Alias");
		electoralAuthority.setDescription("Default Electoral Authority Description");
		electoralAuthority.setCreated(currentDate);
		electoralAuthority.setLastModified(currentDate);
		electoralAuthority.setMinimumThreshold(1);
		electoralAuthority.setStatus(Status.NEW);
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.getElectoralBoardMembers().add(electoralBoardMember1);
		electoralAuthority.getElectoralBoardMembers().add(electoralBoardMember2);

		return electoralAuthority;
	}

}
