/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetResource;

/**
 * The Class BallotBoxListResourceAssembly.
 */
public class BallotBoxListResourceAssembly {

	/**
	 * The Constant BALLOT_BOX.
	 */
	private static final String BALLOT_BOX = "BallotBox";
	/**
	 * The locale.
	 */
	private final Locale locale;
	/**
	 * The ballot box list resource.
	 */
	private final BallotBoxListResource ballotBoxListResource;

	/**
	 * Instantiates a new ballot box list resource assembly.
	 *
	 * @param locale                the locale
	 * @param ballotBoxListResource the ballot box list resource
	 */
	public BallotBoxListResourceAssembly(final Locale locale, final BallotBoxListResource ballotBoxListResource) {
		this.locale = locale;
		this.ballotBoxListResource = ballotBoxListResource;
	}

	/**
	 * To resource.
	 *
	 * @param ballotBoxData the ballot box data
	 * @return the ballot box list resource
	 */
	public BallotBoxListResource toResource(final BallotBoxData ballotBoxData) {

		ballotBoxListResource.setElectionEventTitle(ballotBoxData.getElectionEventTitle());
		ballotBoxListResource.setResourceType(BALLOT_BOX);

		buildList(ballotBoxData.getBallotBoxes(), ballotBoxListResource);

		return ballotBoxListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param ballotBoxes           the ballot boxes
	 * @param ballotBoxListResource the ballot box list resource
	 */
	private void buildList(final List<BallotBox> ballotBoxes, final BallotBoxListResource ballotBoxListResource) {

		for (final BallotBox ballotBox : ballotBoxes) {

			final BallotBoxResource ballotBoxResource = new BallotBoxResource();

			buildBasicFields(ballotBoxResource, ballotBox);
			buildBoundVotingCardSets(ballotBoxResource, ballotBox);
			buildBoundBallot(ballotBoxResource, ballotBox);
			buildBoundElectoralAuthority(ballotBoxResource, ballotBox);

			ballotBoxListResource.getEntities().add(ballotBoxResource);
		}
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param ballotBox         the ballot box
	 */
	private void buildBasicFields(final BallotBoxResource ballotBoxResource, final BallotBox ballotBox) {

		ballotBoxResource.setResourceId(ballotBox.getId());
		ballotBoxResource.setTitle(ballotBox.getTitle());
		ballotBoxResource.setAlias(ballotBox.getAlias() == null ? "" : ballotBox.getAlias());
		ballotBoxResource.setDescription(ballotBox.getDescription() == null ? "" : ballotBox.getDescription());
		ballotBoxResource.setTimeZone(ballotBox.getTimeZone());
		ballotBoxResource.setStatus(ballotBox.getStatus().getStatusKeyWord());
		ballotBoxResource.setElectionEventId(ballotBox.getElectionEvent().getId());
		ballotBoxResource.setTest(ballotBox.isTest());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(ballotBox.getLastModified());
		ballotBoxResource.setModificationDate(formattedDate);

		BallotBoxDateTimeHelper.buildDateTimeFrom(ballotBoxResource, ballotBox.getDateFrom(), locale);

		BallotBoxDateTimeHelper.buildDateTimeTo(ballotBoxResource, ballotBox.getDateTo(), locale);

		ballotBoxResource.setGracePeriod(String.valueOf(ballotBox.getGracePeriod()));

	}

	/**
	 * Builds the bound voting card sets.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param ballotBox         the ballot box
	 */
	private void buildBoundVotingCardSets(final BallotBoxResource ballotBoxResource, final BallotBox ballotBox) {

		final Set<VotingCardSet> votingCardSets = ballotBox.getVotingCardSets();

		if (votingCardSets == null || votingCardSets.isEmpty()) {
			return;
		}

		for (final VotingCardSet votingCardSet : votingCardSets) {

			final VotingCardSetResource votingCardSetResource = new VotingCardSetResource();

			buildBasicVotingCardSetFields(votingCardSetResource, votingCardSet);
			ballotBoxResource.getBoundVotingCardSets().add(votingCardSetResource);
		}
	}

	/**
	 * Builds the basic voting card set fields.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildBasicVotingCardSetFields(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {

		votingCardSetResource.setResourceId(votingCardSet.getId());
		votingCardSetResource.setTitle(votingCardSet.getTitle());
		votingCardSetResource.setAlias(votingCardSet.getAlias() == null ? "" : votingCardSet.getAlias());
		votingCardSetResource.setDescription(votingCardSet.getDescription() == null ? "" : votingCardSet.getDescription());
		votingCardSetResource.setRequestedVotingCardsNumber(votingCardSet.getRequestedVotingCardsNumber().toString());
		votingCardSetResource.setStatus(votingCardSet.getStatus().getStatusKeyWord());
		votingCardSetResource.setElectionEventId(votingCardSet.getElectionEvent().getId());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(votingCardSet.getLastModified());
		votingCardSetResource.setModificationDate(formattedDate);
	}

	/**
	 * Builds the bound ballot.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param ballotBox         the ballot box
	 */
	private void buildBoundBallot(final BallotBoxResource ballotBoxResource, final BallotBox ballotBox) {

		if (ballotBox.getBallot() == null) {
			return;
		}

		final BallotResource ballotResource = new BallotResource();
		ballotResource.setResourceId(ballotBox.getBallot().getId());
		ballotResource.setTitle(ballotBox.getBallot().getTitle());
		ballotResource.setAlias(ballotBox.getBallot().getAlias());
		ballotResource.setDescription(ballotBox.getBallot().getDescription());
		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(ballotBox.getBallot().getLastModified());
		ballotResource.setModificationDate(formattedDate);
		ballotResource.setStatus(ballotBox.getBallot().getStatus().getStatusKeyWord());
		ballotResource.setElectionEventId(ballotBox.getBallot().getElectionEvent().getId());
		ballotBoxResource.setBoundBallot(ballotResource);
	}

	/**
	 * Builds the bound electoral authority.
	 *
	 * @param ballotBoxResource the ballot box resource
	 * @param ballotBox         the ballot box
	 */
	private void buildBoundElectoralAuthority(final BallotBoxResource ballotBoxResource, final BallotBox ballotBox) {

		if (ballotBox.getElectoralAuthority() == null) {
			return;
		}

		final ElectoralAuthorityResource electoralAuthorityResource = new ElectoralAuthorityResource();
		electoralAuthorityResource.setResourceId(ballotBox.getElectoralAuthority().getId());
		electoralAuthorityResource.setTitle(ballotBox.getElectoralAuthority().getTitle());
		electoralAuthorityResource.setAlias(ballotBox.getElectoralAuthority().getAlias());
		electoralAuthorityResource.setDescription(ballotBox.getElectoralAuthority().getDescription());
		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(ballotBox.getElectoralAuthority().getLastModified());
		electoralAuthorityResource.setModificationDate(formattedDate);
		electoralAuthorityResource.setStatus(ballotBox.getElectoralAuthority().getStatus().getStatusKeyWord());
		electoralAuthorityResource.setElectionEventId(ballotBox.getElectoralAuthority().getElectionEvent().getId());
		ballotBoxResource.setBoundElectoralAuthority(electoralAuthorityResource);

		buildElectoralBoardMembers(ballotBox.getElectoralAuthority().getElectoralBoardMembers(), electoralAuthorityResource);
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
}
