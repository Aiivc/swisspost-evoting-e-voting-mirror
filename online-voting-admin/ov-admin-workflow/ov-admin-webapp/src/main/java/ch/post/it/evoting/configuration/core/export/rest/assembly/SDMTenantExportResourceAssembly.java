/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;

/**
 * The Class SDMTenantExportResourceAssembly.
 */
@Service
public class SDMTenantExportResourceAssembly {

	/**
	 * The Constant CONFIGURATION.
	 */
	private static final String CONFIGURATION = "configuration";

	@Autowired
	private TenantExportResourceBuilder tenantExportResourceBuilder;

	@Autowired
	private ElectionEventExportResourceListBuilder electionEventExportResourceListBuilder;

	@Autowired
	private SettingsExportResourceListBuilder settingsExportResourceListBuilder;

	@Autowired
	private BallotExportResourceListBuilder ballotExportResourceListBuilder;

	@Autowired
	private BallotBoxExportResourceListBuilder ballotBoxExportResourceListBuilder;

	@Autowired
	private VotingCardSetExportResourceListBuilder votingCardSetExportResourceListBuilder;

	@Autowired
	private ElectoralAuthorityExportResourceListBuilder electoralAuthorityExportResourceListBuilder;

	@Autowired
	private AdministrationAuthorityExportResourceListBuilder administrationAuthorityExportResourceListBuilder;

	@Autowired
	private TranslationExportResourceListBuilder translationExportResourceListBuilder;

	/**
	 * To resource.
	 *
	 * @param exportData the export data
	 * @return the SDM tenant export resource
	 */
	public SDMTenantExportResource toResource(final ExportData exportData) {
		final SDMTenantExportResource sDMTenantExportResource = new SDMTenantExportResource();

		sDMTenantExportResource.setResourceType(CONFIGURATION);
		sDMTenantExportResource.setTenant(tenantExportResourceBuilder.build(exportData));
		sDMTenantExportResource.setElectionEvents(electionEventExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setSettings(settingsExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setBallots(ballotExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setBallotBoxes(ballotBoxExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setVotingCardSets(votingCardSetExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setElectoralAuthorities(electoralAuthorityExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setAdministrationAuthorities(administrationAuthorityExportResourceListBuilder.build(exportData));
		sDMTenantExportResource.setTranslations(translationExportResourceListBuilder.build(exportData));

		return sDMTenantExportResource;
	}
}
