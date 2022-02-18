/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.BallotBoxExportResource;

/**
 * The Class BallotBoxExportResourceListBuilder.
 */
@Component
class BallotBoxExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the Ballot Box Export Resource List.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<BallotBoxExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of BallotBoxExportResource...");

		final List<BallotBoxExportResource> ballotBoxExportResources = new ArrayList<BallotBoxExportResource>();

		final List<BallotBox> ballotBoxes = exportData.getBallotBoxes();

		for (final BallotBox ballotBox : ballotBoxes) {

			if (isExportLockSettingSetAndStatusNotLocked(ballotBox)) {
				continue;
			}

			final BallotBoxExportResource ballotBoxExportResource = new BallotBoxExportResource();

			ballotBoxExportResource.setId(ballotBox.getId());
			ballotBoxExportResource.setDefaultTitle(ballotBox.getTitle());
			ballotBoxExportResource.setDefaultDescription(ballotBox.getDescription());
			ballotBoxExportResource.setAlias(ballotBox.getAlias());
			ballotBoxExportResource.setDateFrom(DateTimeHelper.convertDateToUTC(ballotBox.getDateFrom(), ballotBox.getTimeZone(), Locale.UK));
			ballotBoxExportResource.setDateTo(DateTimeHelper.convertDateToUTC(ballotBox.getDateTo(), ballotBox.getTimeZone(), Locale.UK));
			ballotBoxExportResource.getElectionEvent().setId(ballotBox.getElectionEvent().getId());

			if (ballotBox.getBallot() != null) {
				ballotBoxExportResource.getBallot().setId(ballotBox.getBallot().getId());
			}

			if (ballotBox.getElectoralAuthority() != null) {
				ballotBoxExportResource.getElectoralAuthority().setId(ballotBox.getElectoralAuthority().getId());
			}

			ballotBoxExportResource.setTest(ballotBox.isTest() ? "true" : "false");
			ballotBoxExportResource.setStatus(ballotBox.getStatus());

			ballotBoxExportResource.setGracePeriod(String.valueOf(ballotBox.getGracePeriod()));

			ballotBoxExportResources.add(ballotBoxExportResource);
		}

		Collections.sort(ballotBoxExportResources);

		return ballotBoxExportResources;
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param ballotBox the ballot box
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final BallotBox ballotBox) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && (!ballotBox.getStatus().equals(Status.LOCKED)
				|| !ballotBox.getElectionEvent().getStatus().equals(Status.LOCKED));
	}
}
