/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;

@Component
public class MixDecryptKeysContextUrlBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	public String getPathMixDecryptKeysRequest() {
		final GeneralSettings generalSettings = generalSettingsService.getGeneralSettings().getGeneralSettings();

		return generalSettings.getMixDecryptContextUrl() + generalSettings.getMixDecryptProcessPath();
	}

}
