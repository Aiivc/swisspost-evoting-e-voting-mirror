/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class ElectoralAuthorityBindingsValidator.
 */
@Component
public class ElectoralAuthorityBindingsValidator {

	/**
	 * The electoral authority service.
	 */
	@Autowired
	private ElectoralAuthorityService electoralAuthorityService;

	/**
	 * The ballot box service.
	 */
	@Autowired
	private BallotBoxService ballotBoxService;

	/**
	 * Validate that bound electoral authority ids contain locked entity.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param boundBallotBoxIds    the bound ballot box ids
	 * @param errors               the errors
	 */
	public void validateThatBoundElectoralAuthorityIdsContainLockedEntity(final String electoralAuthorityId, final List<String> boundBallotBoxIds,
			final Errors errors) {

		LogUtil.debug("Checks if the list of bound ballot box ids contains id of locked entity.");

		final ElectoralAuthorityData electoralAuthorityData = electoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId);

		if (electoralAuthorityData.getErrors().isEmpty()) {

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
					errors.rejectValue("ballotBox", "entity.not.found");
					break;
				}
			}
		} else {
			LogUtil.error("Invalid electoral authority id: " + electoralAuthorityId);
			errors.rejectValue("N/A", "entity.not.found");
		}

	}

}
