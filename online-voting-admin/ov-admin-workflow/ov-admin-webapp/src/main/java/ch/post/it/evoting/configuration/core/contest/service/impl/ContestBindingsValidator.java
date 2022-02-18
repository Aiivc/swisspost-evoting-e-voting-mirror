/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class ContestBindingsValidator.
 */
@Component
public class ContestBindingsValidator {

	/**
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;

	/**
	 * Validate that binding ballots are not locked.
	 *
	 * @param boundBallotIds the bound ballot ids
	 * @param errors         the errors
	 */
	public void validateThatBindingBallotsAreNotLocked(final List<String> boundBallotIds, final Errors errors) {

		LogUtil.debug("Validates that the bound ballots are not in state Locked");

		for (final String ballotId : boundBallotIds) {

			final BallotData ballotData = ballotService.getBallotById(ballotId);

			if (!ballotData.getErrors().isEmpty()) {
				return;
			}

			if (ballotData.getBallots().get(0).getStatus().equals(Status.LOCKED)) {
				LogUtil.error("The given ballot is locked and it cannot be bound to a contest. Ballot id: " + ballotId);
				errors.rejectValue("boundBallotIds", "boundBallotIds.list.contains.locked.entities");
				break;
			}
		}

	}
}
