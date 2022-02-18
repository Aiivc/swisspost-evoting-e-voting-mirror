/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.exception.SDMExportException;
import ch.post.it.evoting.configuration.core.export.rest.resource.SettingsExportResource;

/**
 * The Class SettingsExportResourceListBuilder.
 */
@Component
class SettingsExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * The encryption parameters export resource builder.
	 */
	@Autowired
	private EncryptionParametersExportResourceBuilder encryptionParametersExportResourceBuilder;

	/**
	 * Builds the Settings Export Resource List.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<SettingsExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of SettingsExportResource...");

		final List<SettingsExportResource> settingsExportResources = new ArrayList<SettingsExportResource>();

		final List<ElectionEvent> electionEvents = exportData.getElectionEvents();

		if (electionEvents == null) {
			return settingsExportResources;
		}

		for (final ElectionEvent electionEvent : electionEvents) {

			if (isExportLockSettingSetAndStatusNotLocked(electionEvent)) {
				continue;
			}

			final SettingsExportResource settingsExportResource = new SettingsExportResource();

			final ElectionEventSettings electionEventSettings = electionEvent.getElectionEventSettings();

			checkSettings(electionEvent, electionEventSettings);

			settingsExportResource.getElectionEvent().setId(electionEvent.getId());

			settingsExportResource.setEncryptionParameters(encryptionParametersExportResourceBuilder.build(electionEvent));
			settingsExportResource.setCertificatesValidityPeriod(electionEventSettings.getCertificatesValidityPeriod());
			settingsExportResource.setChallengeLength(electionEventSettings.getChallengeLength());
			settingsExportResource.setChallengeResponseExpirationTime(electionEventSettings.getChallengeResponseExpirationTime());
			settingsExportResource.setAuthTokenExpirationTime(electionEventSettings.getAuthTokenExpirationTime());
			settingsExportResource.setNumberVotesPerVotingCard(electionEventSettings.getNumberVotesPerVotingCard());
			settingsExportResource.setNumberVotesPerAuthToken(electionEventSettings.getNumberVotesPerAuthToken());
			settingsExportResource.setMaximumNumberOfAttempts(electionEventSettings.getMaximumNumberOfAttempts());
			settingsExportResource.setWriteInAlphabet(electionEventSettings.getWriteInAlphabet());

			settingsExportResources.add(settingsExportResource);
		}

		Collections.sort(settingsExportResources);

		return settingsExportResources;
	}

	/**
	 * Check settings.
	 *
	 * @param electionEvent         the election event
	 * @param electionEventSettings the election event settings
	 */
	private void checkSettings(final ElectionEvent electionEvent, final ElectionEventSettings electionEventSettings) {

		if (electionEventSettings == null) {
			final SDMExportException sDMExportException = new SDMExportException(
					"No election event settings found for election event id: " + electionEvent.getId());
			sDMExportException.setCode("export.election.event.settings.not.found");
			throw sDMExportException;
		}
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param electionEvent the election event
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final ElectionEvent electionEvent) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && !electionEvent.getStatus()
				.equals(Status.LOCKED);
	}
}
