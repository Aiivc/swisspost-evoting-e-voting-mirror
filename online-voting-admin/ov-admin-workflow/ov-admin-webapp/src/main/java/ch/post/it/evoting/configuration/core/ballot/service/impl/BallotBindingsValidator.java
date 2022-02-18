/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class BallotBindingsValidator.
 */
@Component
public class BallotBindingsValidator {

	/**
	 * The ballot service.
	 */
	@Autowired
	private BallotService ballotService;

	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;

	/**
	 * Validate that bound ballot box ids contain locked entity.
	 *
	 * @param ballotId          the ballot id
	 * @param boundBallotBoxIds the bound ballot box ids
	 * @param errors            the errors
	 */
	public void validateThatBoundBallotBoxIdsContainLockedEntity(final String ballotId, final List<String> boundBallotBoxIds, final Errors errors) {

		LogUtil.debug("Checks if the list of bound ballot box ids contains id of locked entity.");

		final BallotData ballotData = ballotService.getBallotById(ballotId);

		if (ballotData.getErrors().isEmpty()) {

			for (final String ballotBoxId : boundBallotBoxIds) {
				final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(ballotBoxId);

				if (ballotBoxData.getErrors().isEmpty()) {
					final BallotBox ballotBox = ballotBoxData.getBallotBoxes().get(0);

					if (ballotBox.getStatus().equals(Status.LOCKED)) {
						LogUtil.error("The list of bound ballot box ids contains id of locked entity.");
						errors.rejectValue("boundBallotBoxIds", "boundBallotBoxIds.contain.locked.entity");
						break;
					}
				} else {
					LogUtil.error("Invalid ballot box id: " + ballotBoxId);
					break;
				}
			}
		} else {
			LogUtil.error("Invalid ballot id: " + ballotId);
			errors.rejectValue("N/A", "entity.not.found");
		}

	}

}
