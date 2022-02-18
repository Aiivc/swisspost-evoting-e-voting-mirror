/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class AdministrationAuthorityBindingsValidator.
 */
@Component
public class AdministrationAuthorityBindingsValidator {

	/**
	 * The property to indicate if ignore bounds between entities
	 **/
	private static final String IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY = "locked.ignore.strategy";
	/**
	 * Boolean value for ignore locked strategy
	 **/
	private static final Boolean lockedIgnoreStrategy = Boolean.valueOf(PropertiesLoader.getProperty(IGNORE_LOCKED_BOUND_ENTITIES_STRATEGY));
	/**
	 * The electoral authority service.
	 */
	@Autowired
	private AdministrationAuthorityService administrationAuthorityService;
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * Validate that bound administration authority ids contain locked entity.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param boundElectionEventIds     the bound election event ids
	 * @param errors                    the errors
	 */
	public void validateThatBoundAdministrationAuthorityIdsContainLockedEntity(final String administrationAuthorityId,
			final List<String> boundElectionEventIds, final Errors errors) {

		LogUtil.debug("Checks if the list of election event box ids contains id of locked entity.");

		final AdministrationAuthorityData administrationAuthorityData = administrationAuthorityService
				.getAdministrationAuthorityById(administrationAuthorityId);

		if (administrationAuthorityData.getErrors().isEmpty()) {

			for (final String electionEventId : boundElectionEventIds) {
				final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

				if (electionEventData.getErrors().isEmpty()) {
					final ElectionEvent electionEvent = electionEventData.getElectionEvents().get(0);

					if (electionEvent.getStatus().equals(Status.LOCKED) && !lockedIgnoreStrategy) {
						LogUtil.error("The list of election event box ids contains id of locked entity.");
						errors.rejectValue("boundElectionEventIds", "boundElectionEventIds.contain.locked.entity");
						break;
					}
				} else {
					LogUtil.error("Invalid election event id: " + electionEventId);
					errors.rejectValue("electionEvent", "entity.not.found");
					break;
				}
			}
		} else {
			LogUtil.error("Invalid electoral authority id: " + administrationAuthorityId);
			errors.rejectValue("N/A", "entity.not.found");
		}

	}
}
