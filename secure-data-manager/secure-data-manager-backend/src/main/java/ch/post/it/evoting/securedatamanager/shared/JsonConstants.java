/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared;

/**
 * Constants used for managing json formats.
 */
public final class JsonConstants {

	private JsonConstants() {
		// Avoids instantiation.
	}

	// ////////////////////////////////////
	//
	// elections_config
	//
	// ////////////////////////////////////

	public static final String RESOURCE_TYPE = "resourceType";

	public static final String ELECTION_EVENTS = "electionEvents";
	public static final String ID = "id";
	public static final String DEFAULT_TITLE = "defaultTitle";
	public static final String DEFAULT_DESCRIPTION = "defaultDescription";
	public static final String ALIAS = "alias";
	public static final String DATE_FROM = "dateFrom";
	public static final String DATE_TO = "dateTo";
	public static final String GRACE_PERIOD = "gracePeriod";

	public static final String SETTINGS = "settings";
	public static final String ELECTION_EVENT = "electionEvent";

	public static final String STATUS = "status";

	public static final String BALLOT_BOXES = "ballotBoxes";
	public static final String ELECTORAL_BOARD = "electoralBoard";
	public static final String TEST = "test";

	public static final String VERIFICATION_CARD_SETS = "verificationCardSets";
	public static final String NUMBER_OF_VOTING_CARDS_TO_GENERATE = "numberOfVotingCardsToGenerate";
	public static final String BALLOT_BOX = "ballotBox";

	public static final String ELECTORAL_BOARDS = "electoralBoards";
	public static final String BOARD_MEMBERS = "boardMembers";

	// ////////////////////////////////////
	//
	// miscellaneous constants
	//
	// ////////////////////////////////////

	public static final String P = "p";

	public static final String Q = "q";

	public static final String G = "g";

	public static final String RESULT = "result";

	public static final String DETAILS = "details";

	public static final String BALLOT_BOX_ALIAS = "ballotBoxAlias";

	public static final String ELECTION_EVENT_DOT_ID = "electionEvent.id";
	public static final String ELECTORAL_BOARD_DOT_ID = "electoralBoard.id";
	public static final String ELECTION_EVENT_CONTEXT = "electionEventContext";
	public static final String WORKFLOW_LOGS = "workflowLogs";

	public static final String SYNCHRONIZED = "synchronized";

	public static final String UPLOADED = "uploaded";

	public static final String EMPTY_OBJECT = "{}";

	public static final String RESULT_EMPTY = "{\"result\":[]}";

}
