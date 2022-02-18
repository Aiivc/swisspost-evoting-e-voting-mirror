/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service;

/**
 * The Interface DefaultDataService.
 */
public interface DefaultDataService {

	/**
	 * Creates the default data for election event.
	 *
	 * @param electionEventId the election event id
	 */
	void createDefaultDataForElectionEvent(final String electionEventId);
}
