/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service;

import ch.post.it.evoting.backoffice.election.information.commons.counter.Countable;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;

/**
 * The Interface ElectionEventCountersService.
 */
public interface ElectionEventCountersService {

	/**
	 * Initialize.
	 *
	 * @param electionEvent the election event
	 * @return the election event counters
	 */
	ElectionEventCounters initialize(final ElectionEvent electionEvent);

	/**
	 * Update count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param countable             the countable
	 */
	void updateCount(final ElectionEventCounters electionEventCounters, final Countable countable);
}
