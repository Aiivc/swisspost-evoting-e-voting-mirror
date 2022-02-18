/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly.BallotBoxDateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestRESTResource;

/**
 * The Class BallotListResourceAssembly.
 */
public class BallotListResourceAssembly {

	/**
	 * The Constant BALLOT.
	 */
	private static final String BALLOT = "Ballot";
	/**
	 * The locale.
	 */
	private final Locale locale;
	/**
	 * The ballot list resource.
	 */
	private final BallotListResource ballotListResource;

	/**
	 * Instantiates a new ballot list resource assembly.
	 *
	 * @param locale             the locale
	 * @param ballotListResource the ballot list resource
	 */
	public BallotListResourceAssembly(final Locale locale, final BallotListResource ballotListResource) {
		this.locale = locale;
		this.ballotListResource = ballotListResource;
	}

	/**
	 * To resource.
	 *
	 * @param ballotData the ballot data
	 * @return the ballot list resource
	 */
	public BallotListResource toResource(final BallotData ballotData) {

		ballotListResource.setElectionEventTitle(ballotData.getElectionEventTitle());
		ballotListResource.setResourceType(BALLOT);

		buildList(ballotData.getBallots(), ballotListResource);

		return ballotListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param ballots            the ballots
	 * @param ballotListResource the ballot list resource
	 * @return the ballot list resource
	 */
	private void buildList(final List<Ballot> ballots, final BallotListResource ballotListResource) {

		for (final Ballot ballot : ballots) {

			final BallotResource ballotResource = new BallotResource();

			buildBasicFields(ballotResource, ballot);
			buildBoundContests(ballotResource, ballot);
			buildBoundBallotBoxes(ballotResource, ballot);

			ballotListResource.getEntities().add(ballotResource);
		}
	}

	/**
	 * Builds the bound contests.
	 *
	 * @param ballotResource the ballot resource
	 * @param ballot         the ballot
	 */
	private void buildBoundContests(final BallotResource ballotResource, final Ballot ballot) {

		final Set<ContestsBallots> contestsBallotsSet = ballot.getContestsBallots();

		if (contestsBallotsSet == null || contestsBallotsSet.isEmpty()) {
			return;
		}

		final List<ContestsBallots> contestsBallots = new ArrayList<ContestsBallots>(contestsBallotsSet);

		Collections.sort(contestsBallots, new ContestsBallotsSort());

		for (final ContestsBallots contestsBallot : contestsBallots) {

			final Contest contest = contestsBallot.getPrimaryKey().getContest();
			final ContestRESTResource contestResource = new ContestRESTResource();

			buildBasicContestFields(contestResource, contest);
			ballotResource.getBoundContests().add(contestResource);
		}
	}

	/**
	 * Builds the bound ballot boxes.
	 *
	 * @param ballotResource the ballot resource
	 * @param ballot         the ballot
	 */
	private void buildBoundBallotBoxes(final BallotResource ballotResource, final Ballot ballot) {

		final Set<BallotBox> ballotBoxes = ballot.getBallotBoxes();

		if (ballotBoxes == null || ballotBoxes.isEmpty()) {
			return;
		}

		for (final BallotBox ballotBox : ballotBoxes) {

			final BallotBoxResource ballotBoxResource = new BallotBoxResource();

			buildBasicBallotBoxFields(ballotBoxResource, ballotBox);
			ballotResource.getBoundBallotBoxes().add(ballotBoxResource);
		}
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param ballotResource the ballot resource
	 * @param ballot         the ballot
	 */
	private void buildBasicFields(final BallotResource ballotResource, final Ballot ballot) {
		ballotResource.setResourceId(ballot.getId());
		ballotResource.setAlias(ballot.getAlias() == null ? "" : ballot.getAlias());
		ballotResource.setDescription(ballot.getDescription() == null ? "" : ballot.getDescription());
		ballotResource.setTitle(ballot.getTitle());
		ballotResource.setStatus(ballot.getStatus().getStatusKeyWord());
		ballotResource.setElectionEventId(ballot.getElectionEvent().getId());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(ballot.getLastModified());
		ballotResource.setModificationDate(formattedDate);
	}

	/**
	 * Builds the basic contest fields.
	 *
	 * @param contestResource the contest resource
	 * @param contest         the contest
	 */
	private void buildBasicContestFields(final ContestRESTResource contestResource, final Contest contest) {
		contestResource.setResourceId(contest.getId());
		contestResource.setTitle(contest.getTitle());
		contestResource.setAlias(contest.getAlias() == null ? "" : contest.getAlias());
		contestResource.setDescription(contest.getDescription() == null ? "" : contest.getDescription());
		contestResource.setExplanationText(contest.getExplanationText() == null ? "" : contest.getExplanationText());
		contestResource.setStatus(contest.getStatus().getStatusKeyWord());
		contestResource.setElectionEventId(contest.getElectionEvent().getId());

		final String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(contest.getLastModified());

		contestResource.setModificationDate(formattedDate);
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
