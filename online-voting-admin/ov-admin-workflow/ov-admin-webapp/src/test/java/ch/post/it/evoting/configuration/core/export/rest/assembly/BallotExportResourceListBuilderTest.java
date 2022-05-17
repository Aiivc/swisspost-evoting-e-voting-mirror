/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.BallotExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.ContestExportResource;

/**
 * The Class BallotExportResourceListBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotExportResourceListBuilder classUnderTest = new BallotExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;
	/**
	 * The mock contest export resource list builder.
	 */
	@Mock
	private ContestExportResourceListBuilder mockContestExportResourceListBuilder;

	/**
	 * Test build happy path.
	 */
	@Test
	public void testBuildHappyPath() {

		/* Preparation */
		final Ballot ballot = new Ballot();
		ballot.setId("bId");
		ballot.setTitle("title");
		ballot.setDescription("description");
		ballot.setAlias("alias");
		ballot.setStatus(Status.LOCKED);

		final EncryptionParameters encryptionParameters = new EncryptionParameters();
		encryptionParameters.setEncryptionParameterP(
				"16370518994319586760319791526293535327576438646782139419846004180837103527129035954742043590609421369665944746587885814920851694546456891767644945459124422553763416586515339978014154452159687109161090635367600349264934924141746082060353483306855352192358732451955232000593777554431798981574529854314651092086488426390776811367125009551346089319315111509277347117467107914073639456805159094562593954195960531136052208019343392906816001017488051366518122404819967204601427304267380238263913892658950281593755894747339126531018026798982785331079065126375455293409065540731646939808640273393855256230820509217411510058759");
		encryptionParameters.setEncryptionParameterQ(
				"8185259497159793380159895763146767663788219323391069709923002090418551763564517977371021795304710684832972373293942907460425847273228445883822472729562211276881708293257669989007077226079843554580545317683800174632467462070873041030176741653427676096179366225977616000296888777215899490787264927157325546043244213195388405683562504775673044659657555754638673558733553957036819728402579547281296977097980265568026104009671696453408000508744025683259061202409983602300713652133690119131956946329475140796877947373669563265509013399491392665539532563187727646704532770365823469904320136696927628115410254608705755029379");

		final ElectionEvent ee = new ElectionEvent();
		ee.setEncryptionParameters(encryptionParameters);
		ee.setId("eeId");
		ballot.setElectionEvent(ee);

		final List<Ballot> administrationAuthorities = new ArrayList<Ballot>();

		administrationAuthorities.add(ballot);

		final BallotBundle ballotBundle = new BallotBundle();
		ballotBundle.setBallot(ballot);

		final ExportData exportData = new ExportData();
		exportData.getBallotBundles().add(ballotBundle);
		exportData.getElectionEvents().add(ee);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		final List<ContestExportResource> contestExportResources = new ArrayList<ContestExportResource>();

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(mockContestExportResourceListBuilder.build(Mockito.any(BallotBundle.class))).thenReturn(contestExportResources);

		/* Execution */
		final List<BallotExportResource> ballotExportResources = classUnderTest.build(exportData);

		/* Verifications */
		final BallotExportResource ballotExportResource = ballotExportResources.get(0);

		assertEquals("bId", ballotExportResource.getId());
		assertEquals("title", ballotExportResource.getDefaultTitle());
		assertEquals("description", ballotExportResource.getDefaultDescription());
		assertEquals("alias", ballotExportResource.getAlias());
	}

	// /**
	// * Test build election event setting null.
	// */
	// @Test(expected = SDMExportException.class)
	// public void testBuildElectionEventSettingNull() {
	//
	// /* Preparation */
	// Ballot ballot = new Ballot();
	// ballot.setId("bId");
	// ballot.setTitle("title");
	// ballot.setDescription("description");
	// ballot.setAlias("alias");
	// ballot.setStatus(Status.LOCKED);
	// ElectionEvent ee = new ElectionEvent();
	// ee.setId("eeId");
	// ballot.setElectionEvent(ee);
	//
	// List<Ballot> administrationAuthorities = new ArrayList<Ballot>();
	//
	// administrationAuthorities.add(ballot);
	//
	// BallotBundle ballotBundle = new BallotBundle();
	// ballotBundle.setBallot(ballot);
	//
	// ExportData exportData = new ExportData();
	// exportData.getBallotBundles().add(ballotBundle);
	// exportData.getElectionEvents().add(ee);
	//
	// GeneralSettings generalSettings = new GeneralSettings();
	// generalSettings.setExportOnlyLocked(true);
	// GeneralSettingsData generalSettingsData =
	// new GeneralSettingsData();
	// generalSettingsData.setGeneralSettings(new GeneralSettings());
	//
	// /* Expectations */
	// Mockito.when(mockGeneralSettingsService.getGeneralSettings())
	// .thenReturn(generalSettingsData);
	//
	// /* Execution */
	// classUnderTest.build(exportData);
	// }
	//
	// /**
	// * Test build no primes.
	// */
	// @Test(expected = SDMExportException.class)
	// public void testBuildNoPrimes() {
	//
	// /* Preparation */
	// Ballot ballot = new Ballot();
	// ballot.setId("bId");
	// ballot.setTitle("title");
	// ballot.setDescription("description");
	// ballot.setAlias("alias");
	// ballot.setStatus(Status.LOCKED);
	//
	// ElectionEventSettings ees = new ElectionEventSettings();
	//
	// ElectionEvent ee = new ElectionEvent();
	// ee.setElectionEventSettings(ees);
	// ee.setId("eeId");
	// ballot.setElectionEvent(ee);
	//
	// List<Ballot> administrationAuthorities = new ArrayList<Ballot>();
	//
	// administrationAuthorities.add(ballot);
	//
	// BallotBundle ballotBundle = new BallotBundle();
	// ballotBundle.setBallot(ballot);
	//
	// ExportData exportData = new ExportData();
	// exportData.getBallotBundles().add(ballotBundle);
	// exportData.getElectionEvents().add(ee);
	//
	// GeneralSettings generalSettings = new GeneralSettings();
	// generalSettings.setExportOnlyLocked(true);
	// GeneralSettingsData generalSettingsData =
	// new GeneralSettingsData();
	// generalSettingsData.setGeneralSettings(new GeneralSettings());
	//
	// List<ContestExportResource> contestExportResources =
	// new ArrayList<ContestExportResource>();
	//
	// /* Expectations */
	// Mockito.when(mockGeneralSettingsService.getGeneralSettings())
	// .thenReturn(generalSettingsData);
	//
	// Mockito
	// .when(mockContestExportResourceListBuilder.build(
	// Mockito.any(BallotBundle.class),
	// Mockito.anyMapOf(String.class, Integer.class)))
	// .thenReturn(contestExportResources);
	//
	// /* Execution */
	// classUnderTest.build(exportData);
	// }

}
