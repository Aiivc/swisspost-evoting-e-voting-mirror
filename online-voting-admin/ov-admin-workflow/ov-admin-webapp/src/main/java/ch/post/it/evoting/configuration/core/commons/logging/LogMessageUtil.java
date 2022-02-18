/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.logging;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * The Class LogMessageUtil.
 */
public class LogMessageUtil {

	/**
	 * The Constant ELECTION_EVENT_PATTERN_1 catches all urls from election event controller that do not include the id and it makes sure it does not
	 * catch the urls that are caught by the urls of the children of election event.
	 */
	private static final String ELECTION_EVENT_PATTERN_1 = "/+api/+election_events(?!/+id|/+([0-9a-zA-Z]+)/+([0-9a-zA-Z]+))";

	/**
	 * The Constant ELECTION_EVENT_PATTERN_2.
	 */
	private static final String ELECTION_EVENT_PATTERN_2 = "/+api/+election_events/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant BALLOT_PATTERN_1.
	 */
	private static final String BALLOT_PATTERN_1 = "/+api/+election_events/+([0-9a-zA-Z]+)/+ballots(?!/+id)";

	/**
	 * The Constant BALLOT_PATTERN_2.
	 */
	private static final String BALLOT_PATTERN_2 = "/+api/+election_events/+([0-9a-zA-Z]+)/+ballots/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant BALLOT_BOX_PATTERN_1.
	 */
	private static final String BALLOT_BOX_PATTERN_1 = "/+api/+election_events/+([0-9a-zA-Z]+)/+ballot_boxes(?!/+id)";

	/**
	 * The Constant BALLOT_BOX_PATTERN_2.
	 */
	private static final String BALLOT_BOX_PATTERN_2 = "/+api/+election_events/+([0-9a-zA-Z]+)/+ballot_boxes/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant CONTEST_PATTERN.
	 */
	private static final String CONTEST_PATTERN = "/+api/+election_events/+([0-9a-zA-Z]+)/+contests(?!/+votation|/+proportional_representation)";

	/**
	 * The Constant VOTATION_PATTERN_1.
	 */
	private static final String VOTATION_PATTERN_1 = "/+api/+election_events/+([0-9a-zA-Z]+)/+contests/+votation(?!/+id)";

	/**
	 * The Constant VOTATION_PATTERN_2.
	 */
	private static final String VOTATION_PATTERN_2 = "/+api/+election_events/+([0-9a-zA-Z]+)/+contests/+votation/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant PROPORTIONAL_REPRESENTATION_PATTERN_1.
	 */
	private static final String PROPORTIONAL_REPRESENTATION_PATTERN_1 = "/+api/+election_events/+([0-9a-zA-Z]+)/+contests/+proportional_representation(?!/+id)";

	/**
	 * The Constant PROPORTIONAL_REPRESENTATION_PATTERN_2.
	 */
	private static final String PROPORTIONAL_REPRESENTATION_PATTERN_2 = "/+api/+election_events/+([0-9a-zA-Z]+)/+contests/+proportional_representation/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant ELECTORAL_AUTHORITY_PATTERN_1.
	 */
	private static final String ELECTORAL_AUTHORITY_PATTERN_1 = "/+api/+election_events/+([0-9a-zA-Z]+)/+electoral_authorities(?!/+id)";

	/**
	 * The Constant ELECTORAL_AUTHORITY_PATTERN_2.
	 */
	private static final String ELECTORAL_AUTHORITY_PATTERN_2 = "/+api/+election_events/+([0-9a-zA-Z]+)/+electoral_authorities/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant VOTING_CARD_SET_PATTERN_1.
	 */
	private static final String VOTING_CARD_SET_PATTERN_1 = "/+api/+election_events/+([0-9a-zA-Z]+)/+voting_card_sets(?!/+id)";

	/**
	 * The Constant VOTING_CARD_SET_PATTERN_2.
	 */
	private static final String VOTING_CARD_SET_PATTERN_2 = "/+api/+election_events/+([0-9a-zA-Z]+)/+voting_card_sets/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant ADMINISTRATION_AUTHORITY_PATTERN_1.
	 */
	private static final String ADMINISTRATION_AUTHORITY_PATTERN_1 = "/+api/+administration_authorities(?!/+id)";

	/**
	 * The Constant ADMINISTRATION_AUTHORITY_PATTERN_2.
	 */
	private static final String ADMINISTRATION_AUTHORITY_PATTERN_2 = "/+api/+administration_authorities/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant TENANT_PATTERN.
	 */
	private static final String TENANT_PATTERN = "/+api/+export/+tenants/+id/+([0-9a-zA-Z]+)";

	/**
	 * The Constant VOTING_CARD_PATTERN.
	 */
	private static final String VOTING_CARD_PATTERN = "/+api/+election_events/+([0-9a-zA-Z]+)/+voting_cards";

	/**
	 * Handle log message.
	 *
	 * @param messageList the message list
	 * @param message     the message
	 */
	public static void handleLogMessage(final List<String> messageList, final String message) {

		/* We add first the OUTCOME column and then the ADDINFO column */
		if (message.startsWith("OUTCOME=")) {
			messageList.add(message.substring(8, 11));

			if (message.length() > 11) {
				messageList.add(message.substring(11));
			} else {
				messageList.add("");
			}
		} else if (message.startsWith("OBJECT_ID=")) {
			/*
			 * first we remove the message which corresponds to OBJECT_ID column
			 */
			messageList.remove(messageList.size() - 2);

			final String[] array = message.split(" ");
			// for the OBJECT_ID
			messageList.add(messageList.size() - 1, array[0].substring(10));

			if (array.length > 1) {
				// for the OUTCOME
				messageList.add("");
				// for the ADDINFO
				messageList.add(message.substring(array[0].length() + 1));
			} else {
				// for the OUTCOME
				messageList.add("");
				// for the ADDINFO
				messageList.add("");
			}
		} else {
			messageList.add("");
			messageList.add(message);
		}
	}

	/**
	 * Adds the roles.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 */
	public static void addRoles(final List<String> messageList, final HttpServletRequest request) {

		if (request == null) {
			messageList.add("");
			return;
		}

		final HttpSession session = request.getSession(false);

		if (session == null) {
			return;
		}

		final String roles = (String) session.getAttribute("roles");
		messageList.add(roles);
	}

	/**
	 * Adds the election event id and object id.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 */
	public static void addElectionEventIdAndObjectId(final List<String> messageList, final HttpServletRequest request) {

		final int initialMessagesSize = messageList.size();

		addElectionEventIdAndObjectIdForElectionEvent1(messageList, request);
		addElectionEventIdAndObjectIdForElectionEvent2(messageList, request);
		addElectionEventIdAndObjectIdForBallot1(messageList, request);
		addElectionEventIdAndObjectIdForBallot2(messageList, request);
		addElectionEventIdAndObjectIdForBallotBox1(messageList, request);
		addElectionEventIdAndObjectIdForBallotBox2(messageList, request);
		addElectionEventIdAndObjectIdForContest(messageList, request);
		addElectionEventIdAndObjectIdForVotation1(messageList, request);
		addElectionEventIdAndObjectIdForVotation2(messageList, request);
		addElectionEventIdAndObjectIdForPropRep1(messageList, request);
		addElectionEventIdAndObjectIdForPropRep2(messageList, request);
		addElectionEventIdAndObjectIdForElectoralAuthority1(messageList, request);
		addElectionEventIdAndObjectIdForElectoralAuthority2(messageList, request);
		addElectionEventIdAndObjectIdForVotingCardSet1(messageList, request);
		addElectionEventIdAndObjectIdForVotingCardSet2(messageList, request);
		addElectionEventIdAndObjectIdForVotingCard(messageList, request);
		addElectionEventIdAndObjectIdForAdministrationAuthority1(messageList, request);
		addElectionEventIdAndObjectIdForAdministrationAuthority2(messageList, request);
		addElectionEventIdAndObjectIdForTenant(messageList, request);

		if (messageList.size() == initialMessagesSize) {
			// for the election event id
			messageList.add("");
			// for the object id
			messageList.add("");
		}
	}

	/**
	 * Adds the election event id and object id for election event1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForElectionEvent1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(ELECTION_EVENT_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add("");
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for election event2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForElectionEvent2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(ELECTION_EVENT_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add("");
			// for the object id
			messageList.add(m.group(1));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for ballot1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForBallot1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(BALLOT_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for ballot2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForBallot2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(BALLOT_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add(m.group(2));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for ballot box1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForBallotBox1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(BALLOT_BOX_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for ballot box2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForBallotBox2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(BALLOT_BOX_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add(m.group(2));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for contest.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForContest(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(CONTEST_PATTERN);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for votation1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForVotation1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(VOTATION_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for votation2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForVotation2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(VOTATION_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add(m.group(2));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for prop rep1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForPropRep1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(PROPORTIONAL_REPRESENTATION_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for prop rep2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForPropRep2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(PROPORTIONAL_REPRESENTATION_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add(m.group(2));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for electoral authority1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForElectoralAuthority1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(ELECTORAL_AUTHORITY_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for electoral authority2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForElectoralAuthority2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(ELECTORAL_AUTHORITY_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add(m.group(2));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for voting card set1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForVotingCardSet1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(VOTING_CARD_SET_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for voting card set2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForVotingCardSet2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(VOTING_CARD_SET_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add(m.group(2));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for voting card.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForVotingCard(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(VOTING_CARD_PATTERN);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add(m.group(1));
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for administration authority1.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForAdministrationAuthority1(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(ADMINISTRATION_AUTHORITY_PATTERN_1);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add("");
			// for the object id
			messageList.add("");
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for administration authority2.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForAdministrationAuthority2(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(ADMINISTRATION_AUTHORITY_PATTERN_2);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add("");
			// for the object id
			messageList.add(m.group(1));
		} else {
			result = false;
		}

		return result;
	}

	/**
	 * Adds the election event id and object id for tenant.
	 *
	 * @param messageList the message list
	 * @param request     the request
	 * @return true, if successful
	 */
	static boolean addElectionEventIdAndObjectIdForTenant(final List<String> messageList, final HttpServletRequest request) {

		boolean result = true;

		if (request == null) {
			return false;
		}

		final String uri = request.getRequestURI();
		final Pattern p = Pattern.compile(TENANT_PATTERN);
		final Matcher m = p.matcher(uri);

		if (m.find()) {
			// for the election event id
			messageList.add("");
			// for the object id
			messageList.add(m.group(1));
		} else {
			result = false;
		}

		return result;
	}

}
