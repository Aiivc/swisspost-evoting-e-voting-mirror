/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxBindingsValidator.
 */
@Component
public class BallotBoxBindingsValidator {

	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;

	/**
	 * The voting card set service.
	 */
	@Autowired
	private VotingCardSetService votingCardSetService;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate that bound voting card set ids contain locked entity.
	 *
	 * @param ballotBoxId           the ballot box id
	 * @param boundVotingCardSetIds the bound voting card set ids
	 * @param errors                the errors
	 */
	public void validateThatBoundVotingCardSetIdsContainLockedEntity(final String ballotBoxId, final List<String> boundVotingCardSetIds,
			final Errors errors) {

		LogUtil.debug("Checks if the list of bound voting card set ids contains id of locked entity.");

		final BallotBoxData ballotBoxData = ballotBoxService.getBallotBoxById(ballotBoxId);

		if (ballotBoxData.getErrors().isEmpty()) {

			for (final String votingCardSetId : boundVotingCardSetIds) {

				if (fieldStrictnessValidator.fieldContainsIllegalCharacter(votingCardSetId)) {
					LogUtil.error("Field contains illegal character.");
					errors.rejectValue("id", "votingCardSet.id.contains.illegal.character");
					continue;
				}

				final VotingCardSetData votingCardSetData = votingCardSetService.getVotingCardSetById(votingCardSetId);

				if (votingCardSetData.getErrors().isEmpty()) {
					final VotingCardSet votingCardSet = votingCardSetData.getVotingCardSets().get(0);

					if (votingCardSet.getStatus().equals(Status.LOCKED)) {
						LogUtil.error("The list of bound voting card set ids contains id of locked entity.");
						errors.rejectValue("boundVotingCardSetIds", "boundVotingCardSetIds.contain.locked.entity");
						break;
					}
				} else {
					LogUtil.error("Invalid voting card set id: " + votingCardSetId);
					errors.rejectValue("votingCardSet", "entity.not.found");
					break;
				}
			}
		} else {
			LogUtil.error("Invalid ballot box id: " + ballotBoxId);
			errors.rejectValue("N/A", "entity.not.found");
		}

	}

}
