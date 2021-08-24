/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;

/**
 * The Interface ElectionEventSettingsService.
 */
public interface ElectionEventSettingsService {

	/**
	 * Store election event settings.
	 *
	 * @param electionEventSettings the election event settings
	 */
	void storeElectionEventSettings(ElectionEventSettings electionEventSettings);

	/**
	 * Creates the from general settings.
	 *
	 * @param generalSettings the general settings
	 * @return the election event settings
	 */
	ElectionEventSettings createFromGeneralSettings(GeneralSettings generalSettings);

}
