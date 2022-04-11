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
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.VotingCardSetExportResource;

/**
 * The Class VotingCardSetExportResourceListBuilder.
 */
@Component
class VotingCardSetExportResourceListBuilder {

	private final GeneralSettingsService generalSettingsService;

	public VotingCardSetExportResourceListBuilder(final GeneralSettingsService generalSettingsService) {
		this.generalSettingsService = generalSettingsService;
	}

	/**
	 * Builds the Voting Card Set Export Resource List.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<VotingCardSetExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of VotingCardSetExportResource...");

		final List<VotingCardSetExportResource> votingCardSetExportResources = new ArrayList<>();

		final List<VotingCardSet> votingCardSets = exportData.getVotingCardSets();

		for (final VotingCardSet votingCardSet : votingCardSets) {

			if (isExportLockSettingSetAndStatusNotLocked(votingCardSet)) {
				continue;
			}

			final VotingCardSetExportResource votingCardSetExportResource = new VotingCardSetExportResource();

			votingCardSetExportResource.setId(votingCardSet.getId());
			votingCardSetExportResource.setDefaultTitle(votingCardSet.getTitle());
			votingCardSetExportResource.setDefaultDescription(votingCardSet.getDescription());
			votingCardSetExportResource.setAlias(votingCardSet.getAlias());
			votingCardSetExportResource.setNumberOfVotingCardsToGenerate(votingCardSet.getRequestedVotingCardsNumber());
			votingCardSetExportResource.getElectionEvent().setId(votingCardSet.getElectionEvent().getId());
			votingCardSetExportResource.setVerificationCardSetId(votingCardSet.getVerificationCardSetId());

			if (votingCardSet.getBallotBox() != null) {
				votingCardSetExportResource.getBallotBox().setId(votingCardSet.getBallotBox().getId());
			}

			votingCardSetExportResource.setStatus(votingCardSet.getStatus());
			votingCardSetExportResources.add(votingCardSetExportResource);
		}

		Collections.sort(votingCardSetExportResources);

		return votingCardSetExportResources;
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param votingCardSet the voting card set
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final VotingCardSet votingCardSet) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && (
				!votingCardSet.getElectionEvent().getStatus().equals(Status.LOCKED) || !votingCardSet.getStatus().equals(Status.LOCKED));
	}
}
