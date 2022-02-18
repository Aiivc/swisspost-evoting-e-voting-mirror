/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.List;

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

import ch.post.it.evoting.backoffice.election.information.export.service.ExportService;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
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
 * The Class ExportServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ExportServiceImpl.class)
public class ExportServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ExportService classUnderTest = new ExportServiceImpl();

	@Mock
	private TenantService mockTenantService;

	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;

	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * The mock ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * The mock electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * The mock export data.
	 */
	@Mock
	private ExportData mockExportData;

	/**
	 * The mock administration authorities to export.
	 */
	@Mock
	private List<AdministrationAuthority> mockAdministrationAuthoritiesToExport;

	/**
	 * The mock ballot bundles.
	 */
	@Mock
	private List<BallotBundle> mockBallotBundles;

	/**
	 * The mock ballot boxes to export.
	 */
	@Mock
	private List<BallotBox> mockBallotBoxesToExport;

	/**
	 * The mock voting card sets to export.
	 */
	@Mock
	private List<VotingCardSet> mockVotingCardSetsToExport;

	/**
	 * The mock electoral authorities to export.
	 */
	@Mock
	private List<ElectoralAuthority> mockElectoralAuthoritiesToExport;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get export for election events for tenant happy path.
	 *
	 * @throws Exception
	 */
	@Test
	public void testGetExportForElectionEventsForTenantHappyPath() throws Exception {

		/* Preparation */
		final String tenantId = "100";
		final Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		final String administrationAuthorityId = "aaId1";
		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId(administrationAuthorityId);

		final List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();
		administrationAuthorities.add(aa1);

		final String electionEventId1 = "eeId1";
		final ElectionEvent ee1 = new ElectionEvent();
		ee1.setId(electionEventId1);
		final List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
		electionEvents.add(ee1);

		final String ballotId = "bId1";
		final Ballot b1 = new Ballot();
		b1.setId(ballotId);
		b1.setElectionEvent(ee1);
		final List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(b1);

		final String contestId = "cId1";
		final Contest c1 = new Contest();
		c1.setId(contestId);
		c1.setElectionEvent(ee1);
		final List<Contest> contests = new ArrayList<Contest>();
		contests.add(c1);

		final Option option = new Option();
		option.setId("oId1");
		final List<Option> options = new ArrayList<Option>();
		options.add(option);

		final Attribute attribute = new Attribute();
		attribute.setId("aId1");
		final List<Attribute> attributes = new ArrayList<Attribute>();
		attributes.add(attribute);

		final List<String> attributeIds = new ArrayList<String>();
		attributeIds.add("attribute1");

		final String ballotBoxId = "bbId1";
		final BallotBox bb1 = new BallotBox();
		bb1.setId(ballotBoxId);
		bb1.setElectionEvent(ee1);
		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(bb1);

		final String votingCardSetId = "vcsId1";
		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId(votingCardSetId);
		vcs1.setElectionEvent(ee1);
		final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
		votingCardSets.add(vcs1);

		final String electoralAuthorityId = "eaId1";
		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId(electoralAuthorityId);
		ea1.setElectionEvent(ee1);
		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
		electoralAuthorities.add(ea1);

		/* Stubbing the exportData */
		PowerMockito.whenNew(ExportData.class).withNoArguments().thenReturn(mockExportData);
		Mockito.when(mockExportData.getTenant()).thenReturn(tenant);
		Mockito.when(mockExportData.getAdministrationAuthorities()).thenReturn(mockAdministrationAuthoritiesToExport);
		Mockito.when(mockExportData.getElectionEvents()).thenReturn(electionEvents);
		Mockito.when(mockExportData.getBallotBundles()).thenReturn(mockBallotBundles);
		Mockito.when(mockExportData.getBallotBoxes()).thenReturn(mockBallotBoxesToExport);
		Mockito.when(mockExportData.getVotingCardSets()).thenReturn(mockVotingCardSetsToExport);
		Mockito.when(mockExportData.getElectoralAuthorities()).thenReturn(mockElectoralAuthoritiesToExport);

		/* Stubbing the services */
		Mockito.when(mockTenantService.getTenantById("100")).thenReturn(tenant);

		/* Stubbing the repositories */
		Mockito.when(mockAdministrationAuthorityRepository.findByTenant(tenant)).thenReturn(administrationAuthorities);
		Mockito.when(mockElectionEventRepository.findByTenant(tenant)).thenReturn(electionEvents);
		Mockito.when(mockBallotRepository.findByElectionEvent(ee1)).thenReturn(ballots);
		Mockito.when(mockContestRepository.findBoundToSpecificBallotContests(ballotId)).thenReturn(contests);
		Mockito.when(mockBallotBoxRepository.findByElectionEvent(ee1)).thenReturn(ballotBoxes);
		Mockito.when(mockVotingCardSetRepository.findByElectionEvent(ee1)).thenReturn(votingCardSets);
		Mockito.when(mockElectoralAuthorityRepository.findByElectionEvent(ee1)).thenReturn(electoralAuthorities);

		/* Execution */
		final ExportData exportData = classUnderTest.getExportForElectionEventsForTenant(tenantId);

		/* Assertions */
		assertNotNull(exportData.getTenant());

		/* Verifying the calls on the methods of the objects returned after stubbing exportData */
		Mockito.verify(mockAdministrationAuthoritiesToExport, Mockito.times(1)).add(Mockito.any(AdministrationAuthority.class));
		Mockito.verify(mockBallotBundles, Mockito.times(1)).add(Mockito.any(BallotBundle.class));
		Mockito.verify(mockBallotBoxesToExport, Mockito.times(1)).add(Mockito.any(BallotBox.class));
		Mockito.verify(mockVotingCardSetsToExport, Mockito.times(1)).add(Mockito.any(VotingCardSet.class));
		Mockito.verify(mockElectoralAuthoritiesToExport, Mockito.times(1)).add(Mockito.any(ElectoralAuthority.class));

		/* Verifying the calls on the services methods */
		Mockito.verify(mockTenantService).getTenantById("100");

		/* Verifying the calls on the repository methods */
		Mockito.verify(mockAdministrationAuthorityRepository).findByTenant(tenant);
		Mockito.verify(mockElectionEventRepository).findByTenant(tenant);
		Mockito.verify(mockBallotRepository).findByElectionEvent(ee1);
		Mockito.verify(mockContestRepository).findBoundToSpecificBallotContests(ballotId);
		Mockito.verify(mockBallotBoxRepository).findByElectionEvent(ee1);
		Mockito.verify(mockVotingCardSetRepository).findByElectionEvent(ee1);
		Mockito.verify(mockElectoralAuthorityRepository).findByElectionEvent(ee1);
	}

	/**
	 * Test get export for election events for tenant null returns.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetExportForElectionEventsForTenantNullReturns() throws Exception {

		/* Preparation */
		final String tenantId = "100";
		final Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		final String administrationAuthorityId = "aaId1";
		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId(administrationAuthorityId);

		final List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();
		administrationAuthorities.add(aa1);

		final String electionEventId1 = "eeId1";
		final ElectionEvent ee1 = new ElectionEvent();
		ee1.setId(electionEventId1);
		final List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
		electionEvents.add(ee1);

		final String ballotId = "bId1";
		final Ballot b1 = new Ballot();
		b1.setId(ballotId);
		b1.setElectionEvent(ee1);
		final List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(b1);

		final String contestId = "cId1";
		final Contest c1 = new Contest();
		c1.setId(contestId);
		c1.setElectionEvent(ee1);
		final List<Contest> contests = new ArrayList<Contest>();
		contests.add(c1);

		final Option option = new Option();
		option.setId("oId1");
		final List<Option> options = new ArrayList<Option>();
		options.add(option);

		final Attribute attribute = new Attribute();
		attribute.setId("aId1");
		final List<Attribute> attributes = new ArrayList<Attribute>();
		attributes.add(attribute);

		final List<String> attributeIds = new ArrayList<String>();
		attributeIds.add("attribute1");

		final String ballotBoxId = "bbId1";
		final BallotBox bb1 = new BallotBox();
		bb1.setId(ballotBoxId);
		bb1.setElectionEvent(ee1);
		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(bb1);

		final String votingCardSetId = "vcsId1";
		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId(votingCardSetId);
		vcs1.setElectionEvent(ee1);
		final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
		votingCardSets.add(vcs1);

		final String electoralAuthorityId = "eaId1";
		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId(electoralAuthorityId);
		ea1.setElectionEvent(ee1);
		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
		electoralAuthorities.add(ea1);

		/* Stubbing the exportData */
		PowerMockito.whenNew(ExportData.class).withNoArguments().thenReturn(mockExportData);
		Mockito.when(mockExportData.getTenant()).thenReturn(tenant);
		Mockito.when(mockExportData.getAdministrationAuthorities()).thenReturn(mockAdministrationAuthoritiesToExport);
		Mockito.when(mockExportData.getElectionEvents()).thenReturn(electionEvents);
		Mockito.when(mockExportData.getBallotBundles()).thenReturn(mockBallotBundles);
		Mockito.when(mockExportData.getBallotBoxes()).thenReturn(mockBallotBoxesToExport);
		Mockito.when(mockExportData.getVotingCardSets()).thenReturn(mockVotingCardSetsToExport);
		Mockito.when(mockExportData.getElectoralAuthorities()).thenReturn(mockElectoralAuthoritiesToExport);

		/* Stubbing the services */
		Mockito.when(mockTenantService.getTenantById("100")).thenReturn(tenant);

		/* Stubbing the repositories */
		Mockito.when(mockAdministrationAuthorityRepository.findByTenant(tenant)).thenReturn(null);
		Mockito.when(mockElectionEventRepository.findByTenant(tenant)).thenReturn(electionEvents);
		Mockito.when(mockBallotRepository.findByElectionEvent(ee1)).thenReturn(null);
		Mockito.when(mockBallotBoxRepository.findByElectionEvent(ee1)).thenReturn(null);
		Mockito.when(mockVotingCardSetRepository.findByElectionEvent(ee1)).thenReturn(null);
		Mockito.when(mockElectoralAuthorityRepository.findByElectionEvent(ee1)).thenReturn(null);

		/* Execution */
		final ExportData exportData = classUnderTest.getExportForElectionEventsForTenant(tenantId);

		/* Assertions */
		assertNotNull(exportData.getTenant());

		/* Verifying the calls on the methods of the objects returned after stubbing exportData */
		Mockito.verify(mockAdministrationAuthoritiesToExport, Mockito.never()).add(Mockito.any(AdministrationAuthority.class));
		Mockito.verify(mockBallotBundles, Mockito.never()).add(Mockito.any(BallotBundle.class));
		Mockito.verify(mockBallotBoxesToExport, Mockito.never()).add(Mockito.any(BallotBox.class));
		Mockito.verify(mockVotingCardSetsToExport, Mockito.never()).add(Mockito.any(VotingCardSet.class));
		Mockito.verify(mockElectoralAuthoritiesToExport, Mockito.never()).add(Mockito.any(ElectoralAuthority.class));

		/* Verifying the calls on the services methods */
		Mockito.verify(mockTenantService).getTenantById("100");

		/* Verifying the calls on the repository methods */
		Mockito.verify(mockAdministrationAuthorityRepository).findByTenant(tenant);
		Mockito.verify(mockElectionEventRepository).findByTenant(tenant);
		Mockito.verify(mockBallotRepository).findByElectionEvent(ee1);
		Mockito.verify(mockContestRepository, Mockito.never()).findBoundToSpecificBallotContests(ballotId);
		Mockito.verify(mockBallotBoxRepository).findByElectionEvent(ee1);
		Mockito.verify(mockVotingCardSetRepository).findByElectionEvent(ee1);
		Mockito.verify(mockElectoralAuthorityRepository).findByElectionEvent(ee1);
	}

	/**
	 * Test get export for election events for tenant null.
	 */
	@Test
	public void testGetExportForElectionEventsForTenantNull() {

		/* Preparation */
		final String tenantId = "100";
		final Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		/* Expectations */
		Mockito.when(mockTenantService.getTenantById("non_existant")).thenReturn(tenant);

		/* Execution */
		final ExportData exportData = classUnderTest.getExportForElectionEventsForTenant(tenantId);

		/* Verifications */
		Mockito.verify(mockTenantService).getTenantById(tenantId);
		assertNull(exportData.getTenant());
		assertEquals("system.tenant.not.found", exportData.getErrors().get(0).getCode());
	}
}
