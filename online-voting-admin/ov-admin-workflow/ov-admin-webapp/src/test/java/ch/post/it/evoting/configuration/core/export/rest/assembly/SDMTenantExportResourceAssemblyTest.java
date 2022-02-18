/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ContestBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.OptionBundle;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.exception.SDMExportException;
import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;

/**
 * The Class SDMTenantExportResourceAssemblyTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(SDMTenantExportResourceAssembly.class)
public class SDMTenantExportResourceAssemblyTest {

	private static final String DEFAULT_WRITE_IN_ALPHABET = "I8Ohw6LDpsOgw6XDo8Okw6fDqcOqw6jDq8Otw67DrMOvw7HDs8O0w7LDuMO1w7bFk8O6w7vDucO8w7/DgcOCw4bDgMOFw4PDhMOHw4nDisOIw4vDjcONw4zDj8ORw5PDlMOYw5XDlsWSw5/DmsObw5nDnMW4QUJDREVGR0hJSktMTU7DkU9QUVJTw59UVVZXWFlaLWFiY2RlZmdoaWprbG1uw7FvcHFyc8OfdHV2d3h5eg==";
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final SDMTenantExportResourceAssembly classUnderTest = new SDMTenantExportResourceAssembly();
	/**
	 * The mock sdm tenant export resource.
	 */
	@Mock
	private SDMTenantExportResource mockSDMTenantExportResource;
	/**
	 * The mock tenant export resource builder.
	 */
	@Mock
	private TenantExportResourceBuilder mockTenantExportResourceBuilder;
	/**
	 * The mock election event export resource list builder.
	 */
	@Mock
	private ElectionEventExportResourceListBuilder mockElectionEventExportResourceListBuilder;
	/**
	 * The mock settings export resource list builder.
	 */
	@Mock
	private SettingsExportResourceListBuilder mockSettingsExportResourceListBuilder;
	/**
	 * The mock ballot export resource list builder.
	 */
	@Mock
	private BallotExportResourceListBuilder mockBallotExportResourceListBuilder;
	/**
	 * The mock ballot box export resource list builder.
	 */
	@Mock
	private BallotBoxExportResourceListBuilder mockBallotBoxExportResourceListBuilder;
	/**
	 * The mock voting card set export resource list builder.
	 */
	@Mock
	private VotingCardSetExportResourceListBuilder mockVotingCardSetExportResourceListBuilder;
	/**
	 * The mock electoral authority export resource list builder.
	 */
	@Mock
	private ElectoralAuthorityExportResourceListBuilder mockElectoralAuthorityExportResourceListBuilder;
	/**
	 * The mock administration authority export resource list builder.
	 */
	@Mock
	private AdministrationAuthorityExportResourceListBuilder mockAdministrationAuthorityExportResourceListBuilder;
	/**
	 * The mock translation export resource list builder.
	 */
	@Mock
	private TranslationExportResourceListBuilder mockTranslationExportResourceListBuilder;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test to resource all methods called.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testToResourceAllMethodsCalled() throws Exception {

		/* Preparation */
		final ExportData exportData = new ExportData();

		/* Expectations */
		PowerMockito.whenNew(SDMTenantExportResource.class).withNoArguments().thenReturn(mockSDMTenantExportResource);

		/* Execution */
		classUnderTest.toResource(exportData);

		/* Verifications */
		Mockito.verify(mockSDMTenantExportResource).setResourceType("configuration");
		Mockito.verify(mockSDMTenantExportResource).setTenant(mockTenantExportResourceBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setElectionEvents(mockElectionEventExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setSettings(mockSettingsExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setBallots(mockBallotExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setBallotBoxes(mockBallotBoxExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setVotingCardSets(mockVotingCardSetExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setElectoralAuthorities(mockElectoralAuthorityExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource)
				.setAdministrationAuthorities(mockAdministrationAuthorityExportResourceListBuilder.build(exportData));
		Mockito.verify(mockSDMTenantExportResource).setTranslations(mockTranslationExportResourceListBuilder.build(exportData));
	}

	/**
	 * Test to resource.
	 */
	@Test
	public void testToResource() {

		/* Preparation */
		final Date now = Calendar.getInstance().getTime();

		/* Entities init */
		final Tenant tenant = new Tenant();
		tenant.setId("T1");
		tenant.setName("TN");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("AdAuth1");

		final ElectionEvent electionEvent = getElectionEventWithSettings(tenant, administrationAuthority, now);

		final ExportData exportData = prepareDataNormal(electionEvent, now);

		final GeneralSettings generalSettings = new GeneralSettings();
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Execution */
		final SDMTenantExportResource result = classUnderTest.toResource(exportData);

		assertNotNull(result);
	}

	/**
	 * Test to resource with no settings.
	 */
	@Test
	public void testToResourceWithNoSettings() {

		/* Preparation */
		final Date now = Calendar.getInstance().getTime();

		/* Entities init */
		final Tenant tenant = new Tenant();
		tenant.setId("T1");
		tenant.setName("TN");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("AdAuth1");

		final ElectionEvent electionEvent = getElectionEventNOSettings(tenant, administrationAuthority, now);

		final ExportData exportData = prepareDataNormal(electionEvent, now);

		SDMTenantExportResource result = null;

		final GeneralSettings generalSettings = new GeneralSettings();
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Execution */
		try {
			result = classUnderTest.toResource(exportData);
		} catch (final SDMExportException e) {
			assertEquals("No election event settings found for election event id: EE1", e.getMessage());
			assertEquals("export.election.event.settings.not.found", e.getCode());
			assertNull(result);
		}
	}

	/**
	 * Prepare data normal.
	 *
	 * @param electionEvent the election event
	 * @param now           the now
	 * @return the export data
	 */
	private ExportData prepareDataNormal(final ElectionEvent electionEvent, final Date now) {

		final ExportData exportData = new ExportData();

		final Contest contest = new Contest();
		contest.setId("C1");
		contest.setAlias("CA");
		contest.setCreated(now);
		contest.setDescription("CD");
		contest.setLastModified(now);
		contest.setStatus(Status.NEW);
		contest.setTitle("CT");
		contest.setElectionEvent(electionEvent);

		final Attribute attribute = new Attribute();
		attribute.setId("A1");
		attribute.setCorrectness(false);
		attribute.setCreated(now);
		attribute.setModified(now);
		attribute.setOrder(0);

		final Option option1 = new Option();
		option1.setId("O1");
		option1.setCreated(now);
		option1.setModified(now);
		// TODO add new code
		// option1.setOrder(0);
		// option1.setRepresentation("OR");
		// option1.setText("OA");

		final Option option2 = new Option();
		option2.setId("O2");
		option2.setCreated(now);
		option2.setModified(now);
		// TODO add new code
		// option2.setOrder(0);
		// option2.setRepresentation("OR");
		// option2.setText("OA");
		// TODO: Deleted order, representation, text

		// TODO add new code
		// Set<OptionsAttributes> optionsAttributes = new
		// HashSet<OptionsAttributes>();
		// OptionsAttributes optionsAttribute1 = new OptionsAttributes();
		// optionsAttribute1.setContest(contest);
		// optionsAttribute1.getPrimaryKey().setOption(option1);
		// optionsAttribute1.getPrimaryKey().setAttribute(attribute);
		// OptionsAttributes optionsAttribute2 = new OptionsAttributes();
		// optionsAttribute2.setContest(contest);
		// optionsAttribute2.getPrimaryKey().setOption(option2);
		// optionsAttribute2.getPrimaryKey().setAttribute(attribute);
		// optionsAttributes.add(optionsAttribute1);
		// optionsAttributes.add(optionsAttribute2);
		// contest.setOptionsAttributes(optionsAttributes);

		final ElectoralBoardMember electoralBoardMember = new ElectoralBoardMember();
		electoralBoardMember.setId("EBM1");
		electoralBoardMember.setName("EBMN");
		electoralBoardMember.setOrder(0);

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("EA1");
		electoralAuthority.setCreated(now);
		electoralAuthority.setDescription("EAD");
		electoralAuthority.setLastModified(now);
		electoralAuthority.setStatus(Status.NEW);
		electoralAuthority.setTitle("EAT");
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setMinimumThreshold(1);

		final AdministrationBoardMember administrationBoardMember = new AdministrationBoardMember();
		administrationBoardMember.setId("ABM1");
		administrationBoardMember.setName("ABMN");
		administrationBoardMember.setOrder(0);

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("AA1");
		administrationAuthority.setCreated(now);
		administrationAuthority.setDescription("AAD");
		administrationAuthority.setLastModified(now);
		administrationAuthority.setStatus(Status.NEW);
		administrationAuthority.setTitle("AAT");
		administrationAuthority.setMinimumThreshold(2);
		administrationAuthority.setTenant(new Tenant());

		final Set<VotingCardSet> votingCardSets = new HashSet<VotingCardSet>();
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("VCS1");
		votingCardSet.setCreated(now);
		votingCardSet.setDescription("VCSD");
		votingCardSet.setLastModified(now);
		votingCardSet.setRequestedVotingCardsNumber(1000);
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setTitle("VCST");
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSets.add(votingCardSet);

		final Set<BallotBox> ballotBoxes = new HashSet<BallotBox>();
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("BB1");
		ballotBox.setAlias("BBA");
		ballotBox.setCreated(now);
		ballotBox.setDateFrom(now);
		ballotBox.setDateTo(now);
		ballotBox.setGracePeriod(4444);
		ballotBox.setDescription("BBD");
		ballotBox.setElectionEvent(electionEvent);
		ballotBox.setLastModified(now);
		ballotBox.setStatus(Status.NEW);
		ballotBox.setTitle("BBT");
		ballotBox.setElectoralAuthority(electoralAuthority);
		ballotBox.setVotingCardSets(votingCardSets);
		ballotBoxes.add(ballotBox);

		votingCardSet.setBallotBox(ballotBox);
		electoralAuthority.setBallotBoxes(ballotBoxes);

		final Ballot ballot1 = new Ballot();
		ballot1.setId("B1");
		ballot1.setAlias("BA");
		ballot1.setCreated(now);
		ballot1.setDescription("BD");
		ballot1.setLastModified(now);
		ballot1.setStatus(Status.NEW);
		ballot1.setTitle("BT");
		ballot1.setElectionEvent(electionEvent);
		ballot1.setBallotBoxes(ballotBoxes);

		final Ballot ballot2 = new Ballot();
		ballot2.setId("B2");
		ballot2.setAlias("BA");
		ballot2.setCreated(now);
		ballot2.setDescription("BD");
		ballot2.setLastModified(now);
		ballot2.setStatus(Status.NEW);
		ballot2.setTitle("BT");
		ballot2.setElectionEvent(electionEvent);
		ballot2.setBallotBoxes(ballotBoxes);

		final Set<ContestsBallots> contestsBallots = new HashSet<ContestsBallots>();
		final ContestsBallots contestsBallot1 = new ContestsBallots();
		contestsBallot1.getPrimaryKey().setBallot(ballot1);
		contestsBallot1.getPrimaryKey().setContest(contest);
		final ContestsBallots contestsBallot2 = new ContestsBallots();
		contestsBallot2.getPrimaryKey().setBallot(ballot2);
		contestsBallot2.getPrimaryKey().setContest(contest);
		contestsBallots.add(contestsBallot1);
		contestsBallots.add(contestsBallot2);

		contest.setContestsBallots(contestsBallots);
		ballot1.setContestsBallots(new HashSet<>(contestsBallots));
		ballot2.setContestsBallots(new HashSet<>(contestsBallots));

		/* Bundles init */
		final ContestBundle contestBundle = new ContestBundle();
		final BallotBundle ballotBundle1 = new BallotBundle();
		final BallotBundle ballotBundle2 = new BallotBundle();
		final OptionBundle optionBundle1 = new OptionBundle();
		final OptionBundle optionBundle2 = new OptionBundle();

		/* Export Data Relation */
		ballotBundle1.setBallot(ballot1);
		ballotBundle2.setBallot(ballot2);
		contestBundle.setContest(contest);
		final List<Attribute> attributes = new ArrayList<Attribute>();
		attributes.add(attribute);
		// TODO:Add new attributes
		// contestBundle.setAttributes(attributes);
		optionBundle1.setOption(option1);
		optionBundle2.setOption(option2);

		final List<String> attributeIds = new ArrayList<String>();
		attributeIds.add("A1");
		optionBundle1.setAttributeIds(attributeIds);
		optionBundle2.setAttributeIds(attributeIds);

		final List<OptionBundle> optionBundles = new ArrayList<OptionBundle>();
		optionBundles.add(optionBundle1);
		optionBundles.add(optionBundle2);
		// contestBundle.setOptionBundles(optionBundles);
		final List<ContestBundle> boundContestBundles = new ArrayList<ContestBundle>();
		boundContestBundles.add(contestBundle);
		ballotBundle1.setBoundContestBundles(boundContestBundles);
		ballotBundle2.setBoundContestBundles(boundContestBundles);

		final List<Translatable> translatables = new ArrayList<Translatable>();
		translatables.add(ballot1);
		translatables.add(ballot2);
		translatables.add(contest);
		translatables.add(attribute);
		translatables.add(option1);
		translatables.add(option2);

		exportData.getElectionEvents().add(electionEvent);
		exportData.getBallotBoxes().add(ballotBox);
		exportData.getBallotBundles().add(ballotBundle1);
		exportData.getBallotBundles().add(ballotBundle2);
		exportData.getElectoralAuthorities().add(electoralAuthority);
		exportData.getAdministrationAuthorities().add(administrationAuthority);
		exportData.setTenant(new Tenant());
		exportData.getVotingCardSets().add(votingCardSet);

		return exportData;
	}

	/**
	 * Gets the election event with settings.
	 *
	 * @param tenant                  the tenant
	 * @param administrationAuthority the administration authority
	 * @param date                    the date
	 * @return the election event with settings
	 */
	private ElectionEvent getElectionEventWithSettings(final Tenant tenant, final AdministrationAuthority administrationAuthority, final Date date) {

		final ElectionEventSettings electionEventSetting = new ElectionEventSettings();
		electionEventSetting.setId("EES1");
		electionEventSetting.setAuthTokenExpirationTime(1);
		electionEventSetting.setCertificatesValidityPeriod(2);
		electionEventSetting.setChallengeLength(3);
		electionEventSetting.setChallengeResponseExpirationTime(4);
		electionEventSetting.setMaximumNumberOfAttempts(5);
		electionEventSetting.setNumberVotesPerAuthToken(6);
		electionEventSetting.setNumberVotesPerVotingCard(7);
		electionEventSetting.setWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("EE1");
		electionEvent.setCreated(date);
		electionEvent.setLastModified(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setGracePeriod(5555);
		electionEvent.setDescription("EED");
		electionEvent.setAlias("EEA");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setTenant(tenant);
		electionEvent.setAdministrationAuthority(administrationAuthority);
		electionEvent.setElectionEventSettings(electionEventSetting);

		return electionEvent;
	}

	/**
	 * Gets the election event no settings.
	 *
	 * @param tenant                  the tenant
	 * @param administrationAuthority the administration authority
	 * @param date                    the date
	 * @return the election event no settings
	 */
	private ElectionEvent getElectionEventNOSettings(final Tenant tenant, final AdministrationAuthority administrationAuthority, final Date date) {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("EE1");
		electionEvent.setCreated(date);
		electionEvent.setLastModified(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setGracePeriod(5555);
		electionEvent.setDescription("EED");
		electionEvent.setAlias("EEA");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setTenant(tenant);
		electionEvent.setAdministrationAuthority(administrationAuthority);

		return electionEvent;
	}

}
