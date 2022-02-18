/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.BallotExportResource;

/**
 * The Class BallotExportResourceListBuilder.
 */
@Component
class BallotExportResourceListBuilder {

	/**
	 * The general settings service.
	 */
	@Autowired
	private GeneralSettingsService generalSettingsService;

	/**
	 * The contest export resource list builder.
	 */
	@Autowired
	private ContestExportResourceListBuilder contestExportResourceListBuilder;

	/**
	 * Builds the.
	 *
	 * @param exportData the export data
	 * @return the list
	 */
	public List<BallotExportResource> build(final ExportData exportData) {

		LogUtil.info("Building list of BallotExportResource...");

		final List<BallotExportResource> ballotExportResources = new ArrayList<BallotExportResource>();

		final Map<ElectionEvent, Set<BallotBundle>> eeToBBsMap = createElectionEventToBallotBundlesMap(exportData);

		for (final Map.Entry<ElectionEvent, Set<BallotBundle>> eeToBBsMapEntry : eeToBBsMap.entrySet()) {

			for (final BallotBundle ballotBundle : eeToBBsMapEntry.getValue()) {

				final Ballot ballot = ballotBundle.getBallot();

				if (!isExportLockSettingSetAndStatusNotLocked(ballot)) {

					final BallotExportResource ballotExportResource = new BallotExportResource();
					ballotExportResource.setId(ballot.getId());
					ballotExportResource.setDefaultTitle(ballot.getTitle());
					ballotExportResource.setDefaultDescription(ballot.getDescription());
					ballotExportResource.setAlias(ballot.getAlias());
					ballotExportResource.getElectionEvent().setId(ballot.getElectionEvent().getId());
					ballotExportResource.setContests(contestExportResourceListBuilder.build(ballotBundle));
					ballotExportResource.setStatus(ballot.getStatus());

					ballotExportResources.add(ballotExportResource);
				}
			}
		}

		Collections.sort(ballotExportResources);

		return ballotExportResources;
	}

	/**
	 * Creates the election event to ballot bundles map.
	 *
	 * @param exportData the export data
	 * @return the map
	 */
	private Map<ElectionEvent, Set<BallotBundle>> createElectionEventToBallotBundlesMap(final ExportData exportData) {

		final Map<ElectionEvent, Set<BallotBundle>> eeToBBsMap = new HashMap<ElectionEvent, Set<BallotBundle>>();

		for (final ElectionEvent electionEvent : exportData.getElectionEvents()) {

			final Set<BallotBundle> ballotBundles = new HashSet<BallotBundle>();

			for (final BallotBundle ballotBundle : exportData.getBallotBundles()) {

				if (ballotBundle.getBallot().getElectionEvent().equals(electionEvent)) {
					ballotBundles.add(ballotBundle);
				}
			}

			eeToBBsMap.put(electionEvent, ballotBundles);
		}

		return eeToBBsMap;
	}

	/**
	 * Checks if is export lock setting set and status not locked.
	 *
	 * @param ballot the ballot
	 * @return true, if is export lock setting set and status not locked
	 */
	private boolean isExportLockSettingSetAndStatusNotLocked(final Ballot ballot) {

		if (generalSettingsService.getGeneralSettings().getGeneralSettings() == null) {
			return false;
		}

		return generalSettingsService.getGeneralSettings().getGeneralSettings().isExportOnlyLocked() && (
				!ballot.getElectionEvent().getStatus().equals(Status.LOCKED) || !ballot.getStatus().equals(Status.LOCKED));
	}
}
