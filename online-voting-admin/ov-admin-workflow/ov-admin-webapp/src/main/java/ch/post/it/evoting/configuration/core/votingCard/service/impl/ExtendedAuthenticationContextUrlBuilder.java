/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;

/**
 * The Class VotingCardsContextUrlBuilder.
 */
@Component
public class ExtendedAuthenticationContextUrlBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the blocked extended authentication url.
	 *
	 * @return
	 */
	public String getExtendedAuthenticationContextUrl() {

		final GeneralSettings generalSettings = generalSettingsService.getGeneralSettings().getGeneralSettings();

		return generalSettings.getExtendedAuthenticationContextUrl();
	}
}
