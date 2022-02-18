/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service.bean;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;

/**
 * The Class GeneralSettingsData.
 */
public class GeneralSettingsData {

	/**
	 * The general settings.
	 */
	private GeneralSettings generalSettings;

	/**
	 * Gets the general settings.
	 *
	 * @return Returns the generalSettings.
	 */
	public GeneralSettings getGeneralSettings() {
		return generalSettings;
	}

	/**
	 * Sets the general settings.
	 *
	 * @param generalSettings The generalSettings to set.
	 */
	public void setGeneralSettings(final GeneralSettings generalSettings) {
		this.generalSettings = generalSettings;
	}

}
