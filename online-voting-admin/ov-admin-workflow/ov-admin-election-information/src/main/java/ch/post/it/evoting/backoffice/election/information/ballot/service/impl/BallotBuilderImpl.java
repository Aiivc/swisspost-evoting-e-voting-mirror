/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

import java.util.Date;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotBuilder;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.ballot.service.exception.BallotException;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotBuilderImpl.
 */
public class BallotBuilderImpl implements BallotBuilder {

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
	 * The alias.
	 */
	private String alias;
	/**
	 * The ballot.
	 */
	private Ballot ballot;

	/**
	 * Instantiates a new ballot builder impl.
	 *
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 */
	public BallotBuilderImpl(final CreateUpdateBallotRequest requestData, final ElectionEvent electionEvent) {
		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		status = Status.NEW;
		this.electionEvent = electionEvent;
	}

	/**
	 * Instantiates a new ballot builder impl.
	 *
	 * @param ballot        the ballot
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 */
	public BallotBuilderImpl(final Ballot ballot, final CreateUpdateBallotRequest requestData, final ElectionEvent electionEvent) {

		if (requestData == null) {
			throw new BallotException("Ballot is null");
		}

		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		status = Status.NEW;
		this.ballot = ballot;
		this.electionEvent = electionEvent;
	}

	/**
	 * Builds the ballot.
	 *
	 * @return the ballot
	 * @see BallotBuilder#build()
	 */
	@Override
	public Ballot build() {

		validateFields();
		Date now = new Date();

		if (ballot == null) {
			ballot = new Ballot();
			ballot.setId(PrimaryKeyGenerator.generate());
			ballot.setCreated(now);
		}

		ballot.setTitle(title.trim());
		ballot.setAlias(alias);
		ballot.setDescription(description);
		ballot.setElectionEvent(electionEvent);
		ballot.setLastModified(now);
		ballot.setStatus(status);

		return ballot;
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		if (electionEvent == null) {
			LogUtil.error("Election Event is null");
			throw new BallotException("Election Event is null");
		}

		if (title == null || title.isEmpty()) {
			LogUtil.error("Title must not be null in Ballot");
			throw new BallotException("Title must not be null in Ballot");
		}

		if (alias != null) {
			alias = alias.trim();
		}

		if (description != null) {
			description = description.trim();
		}
	}

}
