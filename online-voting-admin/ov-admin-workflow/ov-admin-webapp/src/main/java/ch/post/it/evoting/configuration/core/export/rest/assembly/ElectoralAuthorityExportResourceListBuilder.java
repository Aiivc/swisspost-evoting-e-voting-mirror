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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.ElectoralAuthorityExportResource;

/**
 * The Class ElectoralAuthorityExportResourceListBuilder.
 */
@Component
class ElectoralAuthorityExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * Builds the Electoral Authority Export Resource List.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<ElectoralAuthorityExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of ElectoralAuthorityExportResource...");

		final List<ElectoralAuthorityExportResource> electoralAuthorityExportResources = new ArrayList<ElectoralAuthorityExportResource>();

		final List<ElectoralAuthority> electoralAuthorities = exportData.getElectoralAuthorities();

		for (final ElectoralAuthority electoralAuthority : electoralAuthorities) {

			if (isExportLockSettingSetAndStatusNotLocked(electoralAuthority)) {
				continue;
			}

			final ElectoralAuthorityExportResource electoralAuthorityExportResource = new ElectoralAuthorityExportResource();

			electoralAuthorityExportResource.setId(electoralAuthority.getId());
			electoralAuthorityExportResource.setDefaultTitle(electoralAuthority.getTitle());
			electoralAuthorityExportResource.setDefaultDescription(electoralAuthority.getDescription());
			electoralAuthorityExportResource.setAlias(electoralAuthority.getAlias());
			electoralAuthorityExportResource.setMinimumThreshold(electoralAuthority.getMinimumThreshold().toString());
			electoralAuthorityExportResource.getElectionEvent().setId(electoralAuthority.getElectionEvent().getId());
			electoralAuthorityExportResource.setStatus(electoralAuthority.getStatus());
			electoralAuthorityExportResource.setMixDecKey(electoralAuthority.getMixDecryptionKey());

			final List<ElectoralBoardMember> electoralBoardMembers = new ArrayList<ElectoralBoardMember>(electoralAuthority.getElectoralBoardMembers());

			Collections.sort(electoralBoardMembers, new ElectoralBoardMemberSort());

			final List<String> electoralBoardMemberNames = new ArrayList<String>();

			for (final ElectoralBoardMember electoralBoardMember : electoralBoardMembers) {
				electoralBoardMemberNames.add(electoralBoardMember.getName());
			}

			electoralAuthorityExportResource.setElectoralBoard(electoralBoardMemberNames);

			electoralAuthorityExportResources.add(electoralAuthorityExportResource);
		}

		Collections.sort(electoralAuthorityExportResources);

		return electoralAuthorityExportResources;
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param electoralAuthority the electoral authority
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final ElectoralAuthority electoralAuthority) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && (
				!electoralAuthority.getElectionEvent().getStatus().equals(Status.LOCKED) || !electoralAuthority.getStatus().equals(Status.LOCKED));
	}
}
