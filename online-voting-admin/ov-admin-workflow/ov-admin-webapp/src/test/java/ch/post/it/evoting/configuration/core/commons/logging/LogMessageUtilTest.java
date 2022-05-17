/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.logging;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class LogMessageUtilTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class LogMessageUtilTest {

	/**
	 * The mock request.
	 */
	@Mock
	HttpServletRequest mockRequest;

	/**
	 * The mock session.
	 */
	@Mock
	HttpSession mockSession;

	/**
	 * The mock election event repository.
	 */
	@Mock
	ElectionEventRepository mockElectionEventRepository;

	/**
	 * Test handle log messages.
	 */
	@Test
	public void testHandleLogMessages() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();
		final String message = "OUTCOME=200Creating ballot.";

		/* Execution */
		LogMessageUtil.handleLogMessage(messageList, message);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "200");
		assertEquals(messageList.get(1), "Creating ballot.");
	}

	/**
	 * Test add roles.
	 */
	@Test
	public void testAddRoles() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();
		final String roles = "ADMIN,USER";

		/* Stubbing */
		Mockito.when(mockRequest.getSession(false)).thenReturn(mockSession);
		Mockito.when(mockSession.getAttribute("roles")).thenReturn(roles);

		/* Execution */
		LogMessageUtil.addRoles(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 1);
		assertEquals(messageList.get(0), "ADMIN,USER");
	}

	/**
	 * Test add election event id and object id for election event1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForElectionEvent1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events//has_bindings");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForElectionEvent1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for election event1 negative.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForElectionEvent1Negative() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events//ballots/id");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForElectionEvent1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 0);
	}

	/**
	 * Test add election event id and object id for election event2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForElectionEvent2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api////election_events/id/myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForElectionEvent2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add ballot election event id and object id1.
	 */
	@Test
	public void testAddBallotElectionEventIdAndObjectId1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api///election_events///hgehaethe/ballots///asdf");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForBallot1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for ballot2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForBallot2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api//election_events/hgehaethe/ballots///id/myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForBallot2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for ballot box1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForBallotBox1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api//election_events/hgehaethe///ballot_boxes");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForBallotBox1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for ballot box2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForBallotBox2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events///hgehaethe/ballot_boxes//id////myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForBallotBox2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for contest.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForContest() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events///hgehaethe/contests///proportional_representatio");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForContest(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for contest wrong1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForContestWrong1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events//hgehaethe/contests//proportional_representation");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForContest(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 0);
	}

	/**
	 * Test add election event id and object id for contest wrong2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForContestWrong2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events////hgehaethe///contests///votation");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForContest(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 0);
	}

	/**
	 * Test add election event id and object id for votation1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForVotation1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events/asdgasgeqe///contests/votation//fsadg");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForVotation1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "asdgasgeqe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for votation2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForVotation2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events///asdgasgeqe/contests/votation///id///myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForVotation2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "asdgasgeqe");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for prop rep1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForPropRep1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("///api////election_events//hgehaethe/contests/proportional_representation");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForPropRep1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for prop rep2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForPropRep2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api///election_events/hgehaethe///contests/proportional_representation/id/myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForPropRep2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for electoral authority1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForElectoralAuthority1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events//hgehaethe/electoral_authorities");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForElectoralAuthority1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for electoral authority2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForElectoralAuthority2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api/election_events/hgehaethe///electoral_authorities/id/myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForElectoralAuthority2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for voting card set1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForVotingCardSet1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("///api///election_events/hgehaethe/voting_card_sets///brfa");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForVotingCardSet1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for voting card set2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForVotingCardSet2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api////election_events/hgehaethe/voting_card_sets///id///myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForVotingCardSet2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for voting card.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForVotingCard() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("///api///election_events/hgehaethe/voting_cards/block");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForVotingCard(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "hgehaethe");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for administration authority1.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForAdministrationAuthority1() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api//administration_authorities");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForAdministrationAuthority1(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "");
		assertEquals(messageList.get(1), "");
	}

	/**
	 * Test add election event id and object id for administration authority2.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForAdministrationAuthority2() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api///administration_authorities/id///myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForAdministrationAuthority2(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "");
		assertEquals(messageList.get(1), "myID");
	}

	/**
	 * Test add election event id and object id for tenant.
	 */
	@Test
	public void testAddElectionEventIdAndObjectIdForTenant() {

		/* Preparation */
		final List<String> messageList = new ArrayList<String>();

		/* Stubbing */
		Mockito.when(mockRequest.getRequestURI()).thenReturn("/api//export/tenants//id/myID");

		/* Execution */
		LogMessageUtil.addElectionEventIdAndObjectIdForTenant(messageList, mockRequest);

		/* Verification */
		assertEquals(messageList.size(), 2);
		assertEquals(messageList.get(0), "");
		assertEquals(messageList.get(1), "myID");
	}

}
