/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.export.service.ExportService;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ContestBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.tenant.TenantService;

/**
 * The Class ExportServiceImpl.
 */
@Service
public class ExportServiceImpl implements ExportService {

	@Autowired
	private TenantService tenantService;

	/**
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * The administration authority repository.
	 */
	@Autowired
	private AdministrationAuthorityRepository administrationAuthorityRepository;

	/**
	 * Gets the export for election events for tenant.
	 *
	 * @param tenantId the tenant id
	 * @return the export for election events for tenant
	 */
	@Override
	public ExportData getExportForElectionEventsForTenant(final String tenantId) {

		LogUtil.debug(ActionOnResource.READ, "Getting export data for election events with tenant id: " + tenantId);

		ExportData exportData = new ExportData();

		Tenant tenant = tenantService.getTenantById(tenantId);

		if (tenant == null) {
			LogUtil.error("OBJECT_ID=" + tenantId + " No tenant found.");
			exportData.getErrors().add(ResponseError.createError("Export", "tenantId", "system.tenant.not.found"));

			return exportData;
		}

		exportData.setTenant(tenant);

		mapAdministrationAuthorityData(exportData);
		mapElectionEventData(exportData);

		if (exportData.getElectionEvents() != null) {
			mapBallotData(exportData);
			mapBallotBoxData(exportData);
			mapVotingCardSetData(exportData);
			mapElectoralAuthorityData(exportData);
		}

		return exportData;
	}

	/**
	 * Map administration authority data.
	 *
	 * @param exportData the export data
	 */
	private void mapAdministrationAuthorityData(final ExportData exportData) {

		LogUtil.debug("Mapping administration authority data...");

		Tenant tenant = exportData.getTenant();

		List<AdministrationAuthority> administrationAuthoritiesToExport = exportData.getAdministrationAuthorities();

		List<AdministrationAuthority> administrationAuthorities = administrationAuthorityRepository.findByTenant(tenant);

		if (administrationAuthorities == null) {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + tenant.getId() + " No administration authorities for tenant were found.");
			return;
		}

		for (AdministrationAuthority administrationAuthority : administrationAuthorities) {
			administrationAuthoritiesToExport.add(administrationAuthority);
		}

	}

	/**
	 * Map election event data.
	 *
	 * @param exportData the export data
	 */
	private void mapElectionEventData(final ExportData exportData) {

		LogUtil.debug("Mapping election event data...");

		Tenant tenant = exportData.getTenant();

		List<ElectionEvent> electionEvents = electionEventRepository.findByTenant(tenant);

		if (electionEvents == null) {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + tenant.getId() + " No election events found for tenant.");

		} else {
			exportData.setElectionEvents(electionEvents);
		}
	}

	/**
	 * Map ballot data.
	 *
	 * @param exportData the export data
	 */
	private void mapBallotData(final ExportData exportData) {

		LogUtil.debug("Mapping ballot data...");

		List<ElectionEvent> electionEvents = exportData.getElectionEvents();

		List<BallotBundle> ballotBundles = exportData.getBallotBundles();

		for (ElectionEvent electionEvent : electionEvents) {

			List<Ballot> ballots = ballotRepository.findByElectionEvent(electionEvent);

			if (ballots == null) {
				LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEvent.getId() + " No ballots found for election event.");
				continue;
			}

			for (Ballot ballot : ballots) {
				BallotBundle ballotBundle = new BallotBundle();
				ballotBundle.setBallot(ballot);

				ballotBundle.setBoundContestBundles(buildContestBundlesForBallot(ballot));

				ballotBundles.add(ballotBundle);
			}
		}
	}

	/**
	 * Builds the contest bundles for ballot.
	 *
	 * @param ballot the ballot
	 * @return the list
	 */
	private List<ContestBundle> buildContestBundlesForBallot(final Ballot ballot) {

		String ballotId = ballot.getId();

		LogUtil.info("OBJECT_ID=" + ballotId + " Building the contest bundles for ballot.");

		List<Contest> contests = contestRepository.findBoundToSpecificBallotContests(ballotId);

		if (contests == null) {
			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + ballotId + " No contests bound to ballot were found.");
			return Collections.emptyList();
		}

		List<ContestBundle> contestBundles = new ArrayList<ContestBundle>();

		for (Contest contest : contests) {

			ContestBundle contestBundle = new ContestBundle();
			contestBundle.setContest(contest);
			contestBundles.add(contestBundle);

		}

		return contestBundles;
	}

	/**
	 * Map ballot box data.
	 *
	 * @param exportData the export data
	 */
	private void mapBallotBoxData(final ExportData exportData) {

		LogUtil.debug("Mapping ballot box data...");

		List<ElectionEvent> electionEvents = exportData.getElectionEvents();

		List<BallotBox> ballotBoxesToExport = exportData.getBallotBoxes();

		for (ElectionEvent electionEvent : electionEvents) {

			List<BallotBox> ballotBoxes = ballotBoxRepository.findByElectionEvent(electionEvent);

			if (ballotBoxes == null) {
				LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEvent.getId() + " No ballot boxes for election event were found.");
				continue;
			}

			for (BallotBox ballotBox : ballotBoxes) {
				ballotBoxesToExport.add(ballotBox);
			}
		}
	}

	/**
	 * Map voting card set data.
	 *
	 * @param exportData the export data
	 */
	private void mapVotingCardSetData(final ExportData exportData) {

		LogUtil.debug("Mapping voting card set data...");

		List<ElectionEvent> electionEvents = exportData.getElectionEvents();

		List<VotingCardSet> votingCardSetsToExport = exportData.getVotingCardSets();

		for (ElectionEvent electionEvent : electionEvents) {

			List<VotingCardSet> votingCardSets = votingCardSetRepository.findByElectionEvent(electionEvent);

			if (votingCardSets == null) {
				LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEvent.getId() + " No voting card sets for election event were found.");
				continue;
			}

			for (VotingCardSet votingCardSet : votingCardSets) {
				votingCardSetsToExport.add(votingCardSet);
			}
		}
	}

	/**
	 * Map electoral authority data.
	 *
	 * @param exportData the export data
	 */
	private void mapElectoralAuthorityData(final ExportData exportData) {

		LogUtil.debug("Mapping electoral authority data...");

		List<ElectionEvent> electionEvents = exportData.getElectionEvents();

		List<ElectoralAuthority> electoralAuthoritiesToExport = exportData.getElectoralAuthorities();

		for (ElectionEvent electionEvent : electionEvents) {

			List<ElectoralAuthority> electoralAuthorities = electoralAuthorityRepository.findByElectionEvent(electionEvent);

			if (electoralAuthorities == null) {
				LogUtil.info(ActionOnResource.READ,
						"OBJECT_ID=" + electionEvent.getId() + " No electoral authorities for election event were found.");
				continue;
			}

			for (ElectoralAuthority electoralAuthority : electoralAuthorities) {
				electoralAuthoritiesToExport.add(electoralAuthority);
			}
		}
	}

}
