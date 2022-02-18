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
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.AdministrationAuthorityExportResource;

/**
 * The Class AdministrationAuthorityExportResourceListBuilder.
 */
@Component
class AdministrationAuthorityExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<AdministrationAuthorityExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of AdministrationAuthorityExportResource...");

		final List<AdministrationAuthorityExportResource> administrationAuthorityExportResources = new ArrayList<AdministrationAuthorityExportResource>();

		final List<AdministrationAuthority> administrationAuthorities = exportData.getAdministrationAuthorities();

		for (final AdministrationAuthority administrationAuthority : administrationAuthorities) {

			if (isExportLockSettingSetAndStatusNotLocked(administrationAuthority)) {
				continue;
			}

			final AdministrationAuthorityExportResource administrationAuthorityExportResource = new AdministrationAuthorityExportResource();

			administrationAuthorityExportResource.setId(administrationAuthority.getId());
			administrationAuthorityExportResource.setDefaultTitle(administrationAuthority.getTitle());
			administrationAuthorityExportResource.setDefaultDescription(administrationAuthority.getDescription());
			administrationAuthorityExportResource.setAlias(administrationAuthority.getAlias());
			administrationAuthorityExportResource.setMinimumThreshold(administrationAuthority.getMinimumThreshold().toString());
			administrationAuthorityExportResource.setStatus(administrationAuthority.getStatus());

			final List<AdministrationBoardMember> administrationBoardMembers = new ArrayList<AdministrationBoardMember>(
					administrationAuthority.getAdministrationBoardMembers());

			Collections.sort(administrationBoardMembers, new AdministrationBoardMemberSort());

			final List<String> administrationBoardMemberNames = new ArrayList<String>();

			for (final AdministrationBoardMember administrationBoardMember : administrationBoardMembers) {
				administrationBoardMemberNames.add(administrationBoardMember.getName());
			}

			administrationAuthorityExportResource.setAdministrationBoard(administrationBoardMemberNames);

			administrationAuthorityExportResources.add(administrationAuthorityExportResource);
		}

		Collections.sort(administrationAuthorityExportResources);

		return administrationAuthorityExportResources;
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param administrationAuthority the administration authority
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final AdministrationAuthority administrationAuthority) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && !administrationAuthority.getStatus()
				.equals(Status.LOCKED);
	}
}
