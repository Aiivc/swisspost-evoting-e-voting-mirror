/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Interface GeneralSettingsService.
 */
public interface GeneralSettingsService {

	/**
	 * Gets the general settings.
	 *
	 * @return the general settings
	 */
	GeneralSettingsData getGeneralSettings();

	/**
	 * Save general settings.
	 *
	 * @param generalSettings the general settings
	 */
	void saveGeneralSettings(GeneralSettings generalSettings);
}
