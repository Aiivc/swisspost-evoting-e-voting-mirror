/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.ElectionEventExportResource;

/**
 * The Class ElectionEventExportResourceListBuilder.
 */
@Component
class ElectionEventExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the election event export resource list.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<ElectionEventExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of ElectionEventExportResource...");

		final List<ElectionEventExportResource> electionEventExportResources = new ArrayList<ElectionEventExportResource>();

		final List<ElectionEvent> electionEvents = exportData.getElectionEvents();

		if (electionEvents == null) {
			return electionEventExportResources;
		}

		for (final ElectionEvent electionEvent : electionEvents) {

			if (isExportLockSettingSetAndStatusNotLocked(electionEvent)) {
				continue;
			}

			final ElectionEventExportResource electionEventExportResource = new ElectionEventExportResource();

			electionEventExportResource.setId(electionEvent.getId());
			electionEventExportResource.setDefaultTitle(electionEvent.getTitle());
			electionEventExportResource.setDefaultDescription(electionEvent.getDescription());
			electionEventExportResource.setAlias(electionEvent.getAlias());
			electionEventExportResource
					.setDateFrom(DateTimeHelper.convertDateToUTC(electionEvent.getDateFrom(), electionEvent.getTimeZone(), Locale.UK));
			electionEventExportResource.setDateTo(DateTimeHelper.convertDateToUTC(electionEvent.getDateTo(), electionEvent.getTimeZone(), Locale.UK));

			electionEventExportResource.setGracePeriod(String.valueOf(electionEvent.getGracePeriod()));

			final AdministrationAuthority administrationAuthority = electionEvent.getAdministrationAuthority();

			if (administrationAuthority != null) {
				electionEventExportResource.getAdministrationAuthority().setId(administrationAuthority.getId());
			}

			electionEventExportResource.setStatus(electionEvent.getStatus());
			electionEventExportResources.add(electionEventExportResource);

			if (electionEvent.getEncryptionParameters() != null) {
				if (electionEvent.getEncryptionParameters().getEncryptionParametersFile() != null) {
					electionEventExportResource.setEncryptionParametersFile(
							Base64.getEncoder().encodeToString(electionEvent.getEncryptionParameters().getEncryptionParametersFile()));
				}
				if (electionEvent.getEncryptionParameters().getRepresentationsFile() != null) {
					electionEventExportResource.setRepresentationsFile(
							Base64.getEncoder().encodeToString(electionEvent.getEncryptionParameters().getRepresentationsFile()));
				}
				if (electionEvent.getEncryptionParameters().getRepresentationsSignatureFile() != null) {
					electionEventExportResource.setRepresentationsSignatureFile(
							Base64.getEncoder().encodeToString(electionEvent.getEncryptionParameters().getRepresentationsSignatureFile()));
				}
			}
		}

		Collections.sort(electionEventExportResources);

		return electionEventExportResources;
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
