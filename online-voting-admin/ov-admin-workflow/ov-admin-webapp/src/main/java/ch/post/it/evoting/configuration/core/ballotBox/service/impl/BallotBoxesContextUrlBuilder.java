/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;

/**
 * The Class VotingCardsContextUrlBuilder.
 */
@Component
public class BallotBoxesContextUrlBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the block voting cards url.
	 *
	 * @return
	 */
	public String getPathVotingWorkflowVotes() {

		final GeneralSettings generalSettings = generalSettingsService.getGeneralSettings().getGeneralSettings();

		return generalSettings.getVotingWorkflowContextUrl() + generalSettings.getVotingWorkflowInformationsPath();
	}

	public String getPathVoterMaterialVotes() {

		final GeneralSettings generalSettings = generalSettingsService.getGeneralSettings().getGeneralSettings();

		return generalSettings.getVoterMaterialContextUrl() + generalSettings.getVoterMaterialCredentialsPath();
	}

	public String getPathMixDecryptBallotBoxes() {
		final GeneralSettings generalSettings = generalSettingsService.getGeneralSettings().getGeneralSettings();

		return generalSettings.getMixDecryptContextUrl() + generalSettings.getMixDecryptProcessPath();
	}

}
