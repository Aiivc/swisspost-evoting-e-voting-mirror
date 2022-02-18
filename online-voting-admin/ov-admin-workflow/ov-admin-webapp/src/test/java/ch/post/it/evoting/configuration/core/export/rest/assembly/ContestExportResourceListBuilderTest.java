/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.BallotBundle;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ContestBundle;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.ContestExportResource;

/**
 * The Class ContestExportResourceListBuilderTest.
 */
public class ContestExportResourceListBuilderTest {

	public static final String ENCRYPTION_CORRECTNESS_FUNCTION = "Encryption Correctness Function";

	public static final String DECRYPTION_CORRECTNESS_FUNCTION = "Decryption Correctness Function";
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestExportResourceListBuilder classUnderTest = new ContestExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;
	// TODO:prepare for new contest
	@Mock
	private OptionExportResourceListBuilder mockOptionExportResourceListBuilder;
	@Mock
	private AttributeExportResourceListBuilder mockAttributeExportResourceListBuilder;
	@Mock
	private QuestionExportResourceListBuilder mockQuestionExportResourceListBuilder;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test build happy path.
	 */
	@Test
	public void testBuildHappyPathVotation() {

		/* Preparation */
		final Contest contest1 = new Contest();
		contest1.setId("cID1");
		contest1.setTitle("title1");
		contest1.setAlias("alias1");
		contest1.setDescription("description1");
		contest1.setStatus(Status.LOCKED);
		contest1.setExplanationText("explanationText1");
		contest1.setFullBlank(0);
		contest1.setTemplate("votation");

		final Attribute attribute1 = new Attribute();
		attribute1.setId("AttrId1");

		final Option option11 = new Option();
		option11.setId("OptId11");

		final Option option12 = new Option();
		option12.setId("OptId12");

		final Set<Option> options1 = new HashSet<>();
		options1.add(option11);
		options1.add(option12);

		final Question question1 = new Question();
		question1.setId("QuestId1");
		question1.setMin(1);
		question1.setMax(3);
		question1.setAttribute(attribute1);
		question1.addOptions(options1);

		final Attribute attribute2 = new Attribute();
		attribute2.setId("AttrId2");

		final Option option21 = new Option();
		option21.setId("OptId21");

		final Option option22 = new Option();
		option22.setId("OptId22");

		final Set<Option> options2 = new HashSet<>();
		options2.add(option21);
		options2.add(option22);

		final Question question2 = new Question();
		question2.setId("QuestId2");
		question2.setMin(5);
		question2.setMax(7);
		question2.setAttribute(attribute2);
		question2.addOptions(options2);

		final Set<Question> questions = new HashSet<>();
		questions.add(question1);
		questions.add(question2);

		contest1.setQuestions(questions);

		final Contest contest2 = new Contest();
		contest2.setId("cID2");
		contest2.setTitle("title2");
		contest2.setAlias("alias2");
		contest2.setDescription("description2");
		contest2.setStatus(Status.LOCKED);
		contest2.setExplanationText("explanationText2");
		contest2.setFullBlank(1);
		contest2.setTemplate("ListAndCandidates");

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("eeId");
		contest1.setElectionEvent(ee);
		contest2.setElectionEvent(ee);

		final ContestBundle contestBundle1 = new ContestBundle();
		contestBundle1.setContest(contest1);
		final ContestBundle contestBundle2 = new ContestBundle();
		contestBundle2.setContest(contest2);

		final List<ContestBundle> boundContestBundles = new ArrayList<ContestBundle>();
		boundContestBundles.add(contestBundle1);
		boundContestBundles.add(contestBundle2);

		final Ballot ballot = new Ballot();

		final BallotBundle ballotBundle = new BallotBundle();
		ballotBundle.setBallot(ballot);
		ballotBundle.setBoundContestBundles(boundContestBundles);

		final ContestsBallots cb1 = new ContestsBallots();
		cb1.setContestOrder(0);
		cb1.getPrimaryKey().setBallot(ballot);
		cb1.getPrimaryKey().setContest(contest1);

		final ContestsBallots cb2 = new ContestsBallots();
		cb2.setContestOrder(1);
		cb2.getPrimaryKey().setBallot(ballot);
		cb2.getPrimaryKey().setContest(contest2);

		final Set<ContestsBallots> contestsBallots = new HashSet<ContestsBallots>();
		contestsBallots.add(cb1);
		contestsBallots.add(cb2);

		ballot.setContestsBallots(contestsBallots);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<ContestExportResource> contestExportResources = classUnderTest.build(ballotBundle);

		/* Verifications */
		final ContestExportResource contestExportResource1 = contestExportResources.get(0);

		assertEquals("cID1", contestExportResource1.getId());
		assertEquals("title1", contestExportResource1.getDefaultTitle());
		assertEquals("alias1", contestExportResource1.getAlias());
		assertEquals("description1", contestExportResource1.getDefaultDescription());
		assertEquals("false", contestExportResource1.getFullBlank());

		final ContestExportResource contestExportResource2 = contestExportResources.get(1);

		assertEquals("cID2", contestExportResource2.getId());
		assertEquals("title2", contestExportResource2.getDefaultTitle());
		assertEquals("alias2", contestExportResource2.getAlias());
		assertEquals("description2", contestExportResource2.getDefaultDescription());
		assertEquals("true", contestExportResource2.getFullBlank());

	}

	private class ContainsQuestions extends ArgumentMatcher<Contest> {
		@Override
		public boolean matches(final Object object) {
			return object != null && ((Contest) object).getQuestions().size() > 0;
		}
	}
}
