/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;

/**
 * The Class ElectionEventRemoveService.
 */
public interface ElectionEventRemoveService {

	/**
	 * Delete election events.
	 *
	 * @param electionEventsToDelete the election events to delete
	 * @return the list of not deleted
	 */
	List<String> deleteElectionEvents(final List<String> electionEventsToDelete);

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventIds the election event ids
	 * @return the checks for bindings data
	 */
	HasBindingsData hasBindings(final List<String> electionEventIds);
}
