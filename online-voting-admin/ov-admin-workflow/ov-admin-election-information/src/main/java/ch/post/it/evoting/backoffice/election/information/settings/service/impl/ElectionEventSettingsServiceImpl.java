/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventSettingsRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.ElectionEventSettingsService;

/**
 * The Class ElectionEventSettingsServiceImpl.
 */
@Service
public class ElectionEventSettingsServiceImpl implements ElectionEventSettingsService {

	@Autowired
	private ElectionEventSettingsRepository electionEventSettingsRepository;

	/**
	 * Store election event settings.
	 *
	 * @param electionEventSettings the election event settings
	 */
	@Override
	@Transactional
	public void storeElectionEventSettings(final ElectionEventSettings electionEventSettings) {

		LogUtil.debug(ActionOnResource.CREATE, "Creating election event settings...");
		electionEventSettingsRepository.save(electionEventSettings);
	}

	/**
	 * Creates the from general settings.
	 *
	 * @param generalSettings the general settings
	 * @return the election event settings
	 */
	@Override
	public ElectionEventSettings createFromGeneralSettings(final GeneralSettings generalSettings) {

		LogUtil.debug("Mapping election event settings from general settings...");

		if (generalSettings == null) {
			return null;
		}

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();

		electionEventSettings.setId(PrimaryKeyGenerator.generate());
		electionEventSettings.setAuthTokenExpirationTime(generalSettings.getDefaultAuthTokenExpirationTime());
		electionEventSettings.setCertificatesValidityPeriod(generalSettings.getDefaultCertificatesValidityPeriod());
		electionEventSettings.setChallengeLength(generalSettings.getDefaultChallengeLength());
		electionEventSettings.setChallengeResponseExpirationTime(generalSettings.getDefaultChallengeResponseExpirationTime());
		electionEventSettings.setMaximumNumberOfAttempts(generalSettings.getDefaultMaximumNumberOfAttempts());
		electionEventSettings.setNumberVotesPerAuthToken(generalSettings.getDefaultNumberVotesPerAuthToken());
		electionEventSettings.setNumberVotesPerVotingCard(generalSettings.getDefaultNumberVotesPerVotingCard());
		electionEventSettings.setSupportedTranslationLocales(generalSettings.getDefaultSupportedTranslationLocales());
		electionEventSettings.setWriteInAlphabet(generalSettings.getDefaultWriteInAlphabet());

		return electionEventSettings;
	}
}
