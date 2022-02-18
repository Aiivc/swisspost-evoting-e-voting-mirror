/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import java.util.Date;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetBuilder;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.exception.VotingCardSetException;

/**
 * The Class VotingCardSetBuilderImpl.
 */
public class VotingCardSetBuilderImpl implements VotingCardSetBuilder {

	/**
	 * The title.
	 */
	private final String title;
	/**
	 * The status.
	 */
	private final Status status;
	/**
	 * The election event.
	 */
	private final ElectionEvent electionEvent;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The requested voting cards number.
	 */
	private String requestedVotingCardsNumber;
	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The votingCardSet.
	 */
	private VotingCardSet votingCardSet;

	/**
	 * Instantiates a new voting card set builder impl.
	 *
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 */
	public VotingCardSetBuilderImpl(final CreateUpdateVotingCardSetRequest requestData, final ElectionEvent electionEvent) {
		title = requestData.getTitle();
		description = requestData.getDescription();
		requestedVotingCardsNumber = requestData.getRequestedVotingCardsNumber();
		alias = requestData.getAlias();
		status = Status.NEW;
		this.electionEvent = electionEvent;
	}

	/**
	 * Instantiates a new voting card set builder impl.
	 *
	 * @param votingCardSet the voting card set
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 */
	public VotingCardSetBuilderImpl(final VotingCardSet votingCardSet, final CreateUpdateVotingCardSetRequest requestData,
			final ElectionEvent electionEvent) {

		if (requestData == null) {
			throw new VotingCardSetException("Voting card set is null");
		}

		title = requestData.getTitle();
		description = requestData.getDescription();
		requestedVotingCardsNumber = requestData.getRequestedVotingCardsNumber();
		alias = requestData.getAlias();
		status = Status.NEW;
		this.votingCardSet = votingCardSet;
		this.electionEvent = electionEvent;
	}

	/**
	 * Builds the voting card set.
	 *
	 * @return the voting card set
	 */
	@Override
	public VotingCardSet build() {

		validateFields();
		final Date now = new Date();

		if (votingCardSet == null) {
			votingCardSet = new VotingCardSet();
			votingCardSet.setId(PrimaryKeyGenerator.generate());
			votingCardSet.setVerificationCardSetId(PrimaryKeyGenerator.generate());
			votingCardSet.setCreated(now);
		}

		votingCardSet.setTitle(title.trim());
		votingCardSet.setAlias(alias);
		votingCardSet.setDescription(description);
		votingCardSet.setRequestedVotingCardsNumber(Integer.parseInt(requestedVotingCardsNumber));
		votingCardSet.setLastModified(now);
		votingCardSet.setStatus(status);
		votingCardSet.setElectionEvent(electionEvent);

		return votingCardSet;
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		if (electionEvent == null) {
			LogUtil.error("Election event is null");
			throw new VotingCardSetException("Election event set is null");
		}

		if (title == null || title.isEmpty()) {
			LogUtil.error("Title must not be null in voting card set");
			throw new VotingCardSetException("Title must not be null in voting card set");
		}

		if (alias != null) {
			alias = alias.trim();
		}

		if (description != null) {
			description = description.trim();
		}

		if (requestedVotingCardsNumber != null) {
			requestedVotingCardsNumber = requestedVotingCardsNumber.trim();
		}
	}
}
