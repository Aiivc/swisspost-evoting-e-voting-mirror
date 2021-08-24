/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.assembly;

import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.assembly.BallotBoxDateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetResource;

/**
 * The Class VotingCardSetListResourceAssembly.
 */
public class VotingCardSetListResourceAssembly {

	/**
	 * The Constant VOTING_CARD_SET.
	 */
	private static final String VOTING_CARD_SET = "VotingCardSet";
	/**
	 * The locale.
	 */
	private final Locale locale;
	/**
	 * The ballot box list resource.
	 */
	private final VotingCardSetListResource votingCardSetListResource;

	/**
	 * Instantiates a new ballot box list resource assembly.
	 *
	 * @param locale                    the locale
	 * @param votingCardSetListResource the ballot box list resource
	 */
	public VotingCardSetListResourceAssembly(final Locale locale, final VotingCardSetListResource votingCardSetListResource) {
		this.locale = locale;
		this.votingCardSetListResource = votingCardSetListResource;
	}

	/**
	 * To resource.
	 *
	 * @param votingCardSetData the voting card set data
	 * @return the voting card set list resource
	 */
	public VotingCardSetListResource toResource(final VotingCardSetData votingCardSetData) {
		votingCardSetListResource.setElectionEventTitle(votingCardSetData.getElectionEventTitle());
		votingCardSetListResource.setResourceType(VOTING_CARD_SET);

		buildList(votingCardSetData.getVotingCardSets(), votingCardSetListResource);

		return votingCardSetListResource;
	}

	/**
	 * Builds the list.
	 *
	 * @param votingCardSets            the voting card sets
	 * @param votingCardSetListResource the voting card set list resource
	 */
	private void buildList(final List<VotingCardSet> votingCardSets, final VotingCardSetListResource votingCardSetListResource) {

		for (VotingCardSet VotingCardSet : votingCardSets) {

			VotingCardSetResource VotingCardSetResource = new VotingCardSetResource();

			buildFields(VotingCardSetResource, VotingCardSet);

			votingCardSetListResource.getEntities().add(VotingCardSetResource);
		}
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildFields(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		buildBasicFields(votingCardSetResource, votingCardSet);
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildBasicFields(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {

		votingCardSetResource.setResourceId(votingCardSet.getId());
		votingCardSetResource.setTitle(votingCardSet.getTitle());

		buildAlias(votingCardSetResource, votingCardSet);
		buildDescription(votingCardSetResource, votingCardSet);
		buildRequestNumber(votingCardSetResource, votingCardSet);

		votingCardSetResource.setStatus(votingCardSet.getStatus().getStatusKeyWord());
		votingCardSetResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(votingCardSet.getLastModified()));

		votingCardSetResource.setElectionEventId(votingCardSet.getElectionEvent().getId());

		buildBoundBallotBox(votingCardSetResource, votingCardSet);
	}

	/**
	 * Builds the alias.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildAlias(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		if (votingCardSet.getAlias() == null) {
			votingCardSetResource.setAlias("");
		} else {
			votingCardSetResource.setAlias(votingCardSet.getAlias());
		}
	}

	/**
	 * Builds the description.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildDescription(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		if (votingCardSet.getDescription() == null) {
			votingCardSetResource.setDescription("");
		} else {
			votingCardSetResource.setDescription(votingCardSet.getDescription());
		}
	}

	/**
	 * Builds the request number.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildRequestNumber(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {
		Integer number = votingCardSet.getRequestedVotingCardsNumber();
		if (number == null) {
			votingCardSetResource.setRequestedVotingCardsNumber("");
		} else {
			votingCardSetResource.setRequestedVotingCardsNumber(number.toString());
		}
	}

	/**
	 * Builds the bound ballot box.
	 *
	 * @param votingCardSetResource the voting card set resource
	 * @param votingCardSet         the voting card set
	 */
	private void buildBoundBallotBox(final VotingCardSetResource votingCardSetResource, final VotingCardSet votingCardSet) {

		if (votingCardSet.getBallotBox() == null) {
			return;
		}

		BallotBoxResource ballotBoxResource = new BallotBoxResource();
		ballotBoxResource.setResourceId(votingCardSet.getBallotBox().getId());
		ballotBoxResource.setTitle(votingCardSet.getBallotBox().getTitle());
		ballotBoxResource.setAlias(votingCardSet.getBallotBox().getAlias());
		ballotBoxResource.setDescription(votingCardSet.getBallotBox().getDescription());
		String formattedDate = DateTimeHelper.getDateFormattedToUTCWithISO(votingCardSet.getBallotBox().getLastModified());
		ballotBoxResource.setModificationDate(formattedDate);

		BallotBoxDateTimeHelper.buildDateTimeFrom(ballotBoxResource, votingCardSet.getBallotBox().getDateFrom(), locale);

		BallotBoxDateTimeHelper.buildDateTimeTo(ballotBoxResource, votingCardSet.getBallotBox().getDateTo(), locale);

		ballotBoxResource.setStatus(votingCardSet.getBallotBox().getStatus().toString());
		ballotBoxResource.setElectionEventId(votingCardSet.getBallotBox().getElectionEvent().getId());
		votingCardSetResource.setBoundBallotBox(ballotBoxResource);
	}
}
