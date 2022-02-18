/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.resource.assembly;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly.BallotBoxDateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;

/**
 * The Class ElectoralAuthorityListResourceAssembly.
 */
public class ElectoralAuthorityListResourceAssembly {

	/**
	 * The Constant ELECTORAL_AUTHORITY.
	 */
	private static final String ELECTORAL_AUTHORITY = "ElectoralAuthority";
	/**
	 * The locale.
	 */
	private final Locale locale;
	/**
	 * The electoral authority list resource.
	 */
	private final ElectoralAuthorityListResource electoralAuthorityListResource;

	/**
	 * Instantiates a new electoral authority list resource assembly.
	 *
	 * @param locale                         the locale
	 * @param electoralAuthorityListResource the electoral authority list resource
	 */
	public ElectoralAuthorityListResourceAssembly(final Locale locale, final ElectoralAuthorityListResource electoralAuthorityListResource) {

		this.locale = locale;
		this.electoralAuthorityListResource = electoralAuthorityListResource;
	}

	/**
	 * To resource.
	 *
	 * @param electoralAuthorityData the electoral authority data
	 * @return the electoral authority list resource
	 */
	public ElectoralAuthorityListResource toResource(final ElectoralAuthorityData electoralAuthorityData) {

		electoralAuthorityListResource.setElectionEventTitle(electoralAuthorityData.getElectionEventTitle());
		electoralAuthorityListResource.setResourceType(ELECTORAL_AUTHORITY);

		buildList(electoralAuthorityData.getElectoralAuthorities(), electoralAuthorityListResource);

		return electoralAuthorityListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param electoralAuthorities           the electoral authorities
	 * @param electoralAuthorityListResource the electoral authority list resource
	 */
	private void buildList(final List<ElectoralAuthority> electoralAuthorities, final ElectoralAuthorityListResource electoralAuthorityListResource) {

		for (final ElectoralAuthority electoralAuthority : electoralAuthorities) {

			final ElectoralAuthorityResource electoralAuthorityResource = new ElectoralAuthorityResource();

			buildBasicFields(electoralAuthorityResource, electoralAuthority);
			buildBoundBallotBoxes(electoralAuthorityResource, electoralAuthority);

			electoralAuthorityListResource.getEntities().add(electoralAuthorityResource);
		}
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param electoralAuthorityResource the electoral authority resource
	 * @param electoralAuthority         the electoral authority
	 */
	private void buildBasicFields(final ElectoralAuthorityResource electoralAuthorityResource, final ElectoralAuthority electoralAuthority) {

		electoralAuthorityResource.setResourceId(electoralAuthority.getId());
		electoralAuthorityResource.setAlias(electoralAuthority.getAlias() == null ? "" : electoralAuthority.getAlias());
		electoralAuthorityResource.setDescription(electoralAuthority.getDescription() == null ? "" : electoralAuthority.getDescription());
		electoralAuthorityResource.setTitle(electoralAuthority.getTitle());
		electoralAuthorityResource.setStatus(electoralAuthority.getStatus().getStatusKeyWord());
		electoralAuthorityResource.setElectionEventId(electoralAuthority.getElectionEvent().getId());

		electoralAuthorityResource.setMinimumThreshold(electoralAuthority.getMinimumThreshold());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(electoralAuthority.getLastModified());
		electoralAuthorityResource.setModificationDate(formattedDate);

		buildElectoralBoardMembers(electoralAuthority.getElectoralBoardMembers(), electoralAuthorityResource);
	}

	/**
	 * Builds the electoral board members.
	 *
	 * @param electoralBoardMembers      the electoral board members
	 * @param electoralAuthorityResource the electoral authority resource
	 */
	private void buildElectoralBoardMembers(final Set<ElectoralBoardMember> electoralBoardMembers,
			final ElectoralAuthorityResource electoralAuthorityResource) {

		for (final ElectoralBoardMember electoralBoardMember : electoralBoardMembers) {
			final BoardMember boardMember = new BoardMember();
			boardMember.setMemberName(electoralBoardMember.getName());
			boardMember.setOrder(electoralBoardMember.getOrder());
			electoralAuthorityResource.getElectoralBoardMembers().add(boardMember);
		}
	}

	/**
	 * Builds the bound ballot boxes.
	 *
	 * @param electoralAuthorityResource the electoral authority resource
	 * @param electoralAuthority         the electoral authority
	 */
	private void buildBoundBallotBoxes(final ElectoralAuthorityResource electoralAuthorityResource, final ElectoralAuthority electoralAuthority) {

		final Set<BallotBox> ballotBoxes = electoralAuthority.getBallotBoxes();

		if (ballotBoxes == null || ballotBoxes.isEmpty()) {
			return;
		}

		for (final BallotBox ballotBox : ballotBoxes) {

			final BallotBoxResource ballotBoxResource = new BallotBoxResource();

			buildBasicBallotBoxFields(ballotBoxResource, ballotBox);
			electoralAuthorityResource.getBoundBallotBoxes().add(ballotBoxResource);
		}
	}

	/**
	 * Builds the basic ballot box fields.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param ballotBox         the ballot box
	 */
	private void buildBasicBallotBoxFields(final BallotBoxResource ballotBoxResource, final BallotBox ballotBox) {

		ballotBoxResource.setResourceId(ballotBox.getId());
		ballotBoxResource.setTitle(ballotBox.getTitle());
		ballotBoxResource.setAlias(ballotBox.getAlias() == null ? "" : ballotBox.getAlias());
		ballotBoxResource.setDescription(ballotBox.getDescription() == null ? "" : ballotBox.getDescription());
		ballotBoxResource.setStatus(ballotBox.getStatus().getStatusKeyWord());
		ballotBoxResource.setElectionEventId(ballotBox.getElectionEvent().getId());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(ballotBox.getLastModified());
		ballotBoxResource.setModificationDate(formattedDate);

		BallotBoxDateTimeHelper.buildDateTimeFrom(ballotBoxResource, ballotBox.getDateFrom(), locale);

		BallotBoxDateTimeHelper.buildDateTimeTo(ballotBoxResource, ballotBox.getDateTo(), locale);
	}
}
