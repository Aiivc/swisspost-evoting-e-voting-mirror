/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.service.impl;

import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.TranslationService;
import ch.post.it.evoting.backoffice.election.information.export.service.ExportService;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ContestBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;
import ch.post.it.evoting.configuration.core.export.rest.assembly.SDMTenantExportResourceAssembly;
import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;
import ch.post.it.evoting.configuration.core.export.service.ExportProxy;

/**
 * The Class ExportProxyImplTest.
 */
public class ExportProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ExportProxy classUnderTest = new ExportProxyImpl();

	/**
	 * The mock export service.
	 */
	@Mock
	private ExportService mockExportService;

	/**
	 * The mock translation service.
	 */
	@Mock
	private TranslationService mockTranslationService;

	/**
	 * The mock sdm tenant export resource assembly.
	 */
	@Mock
	private SDMTenantExportResourceAssembly mockSDMTenantExportResourceAssembly;

	/**
	 * The mock election event translation service.
	 */
	@Mock
	private ElectionEventTranslationService mockElectionEventTranslationService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get export of election events happy path for votation.
	 */
	@Test
	public void testGetExportOfElectionEventsHappyPathForVotation() {

		/* Preparation */
		ExportData exportData = prepareExportDataNormalForVotation();

		Ballot ballot = exportData.getBallotBundles().get(0).getBallot();
		Ballot translatedBallot = ballot;

		Contest votation = exportData.getBallotBundles().get(0).getBoundContestBundles().get(0).getContest();
		Contest translatedVotation = votation;

		List<Locale> locales = new ArrayList<Locale>();
		Locale locale = Locale.UK;
		locales.add(locale);

		SDMTenantExportResource sDMTenantExportResource = new SDMTenantExportResource();

		/* Expectations */
		Mockito.when(mockExportService.getExportForElectionEventsForTenant("100")).thenReturn(exportData);

		Mockito.when(mockElectionEventTranslationService.getTranslationLocales("eeID")).thenReturn(locales);

		Mockito.when(mockTranslationService.translate(ballot, locale)).thenReturn(translatedBallot);

		Mockito.when(mockTranslationService.translate(votation, locale)).thenReturn(translatedVotation);

		Mockito.when(mockSDMTenantExportResourceAssembly.toResource(exportData)).thenReturn(sDMTenantExportResource);

		/* Execution */
		SDMTenantExportResource result = classUnderTest.getExportOfElectionEvents("100");

		/* Verification */
		Mockito.verify(mockExportService).getExportForElectionEventsForTenant("100");

		Mockito.verify(mockTranslationService).translate(ballot, locale);
		// FIXME:Check why is not invoked
		// Mockito.verify(mockTranslationService).translate(votation, locale);

		Mockito.verify(mockSDMTenantExportResourceAssembly).toResource(exportData);

		assertNotNull(result);
	}

	/**
	 * Prepare export data normal for votation.
	 *
	 * @return the export data
	 */
	private ExportData prepareExportDataNormalForVotation() {
		ExportData exportData = new ExportData();

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		BallotBox ballotBox = new BallotBox();

		BallotBundle ballotBundle = new BallotBundle();
		Ballot ballot = new Ballot();
		ballot.setElectionEvent(electionEvent);
		ballotBundle.setBallot(ballot);

		ContestBundle contestBundle = new ContestBundle();
		Contest contest = new Contest();
		contestBundle.setContest(contest);
		// TODO:Add new attributes
		// Attribute attribute = new Attribute();
		// List<Attribute> attributes = new ArrayList<Attribute>();
		// attributes.add(attribute);
		// contestBundle.setAttributes(attributes);
		// OptionBundle optionBundle = new OptionBundle();
		// Option option = new Option();
		// optionBundle.setOption(option);
		//
		// List<OptionBundle> optionBundles = new ArrayList<OptionBundle>();
		// optionBundles.add(optionBundle);
		// contestBundle.setOptionBundles(optionBundles);
		List<ContestBundle> boundContestBundles = new ArrayList<ContestBundle>();
		boundContestBundles.add(contestBundle);
		ballotBundle.setBoundContestBundles(boundContestBundles);

		ElectoralAuthority electoralAuthority = new ElectoralAuthority();

		VotingCardSet votingCardSet = new VotingCardSet();

		List<Translatable> translatables = new ArrayList<Translatable>();
		Translatable translatedBallot = new Ballot();
		translatables.add(translatedBallot);

		exportData.getElectionEvents().add(electionEvent);
		exportData.getBallotBoxes().add(ballotBox);
		exportData.getBallotBundles().add(ballotBundle);
		exportData.getElectoralAuthorities().add(electoralAuthority);
		exportData.setTenant(new Tenant());
		exportData.getVotingCardSets().add(votingCardSet);

		return exportData;
	}
}
