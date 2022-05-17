/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.repository.GeneralSettingsRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Class GeneralSettingsServiceImpl.
 */
@Service
public class GeneralSettingsServiceImpl implements GeneralSettingsService {

	/**
	 * The default settings id.
	 */
	private static final String DEFAULT_SETTINGS_ID = "0";
	/**
	 * The general settings repository.
	 */
	@Autowired
	private GeneralSettingsRepository generalSettingsRepository;

	/**
	 * Gets the general settings.
	 *
	 * @return the general settings
	 */
	@Override
	@Transactional
	public GeneralSettingsData getGeneralSettings() {
		final GeneralSettings generalSettings = generalSettingsRepository.findById(DEFAULT_SETTINGS_ID).orElse(null);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(generalSettings);

		return generalSettingsData;
	}

	/**
	 * Save general settings.
	 *
	 * @param generalSettings the general settings
	 */
	@Override
	@Transactional
	public void saveGeneralSettings(final GeneralSettings generalSettings) {
		generalSettingsRepository.save(generalSettings);
	}
}
