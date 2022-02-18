/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.bean;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Class ElectionEventPage.
 */
public class ElectionEventPage extends ListPage {

	/**
	 * The election events.
	 */
	private final List<ElectionEvent> electionEvents;

	/**
	 * Instantiates a new election event page.
	 *
	 * @param size             the size
	 * @param totalPages       the total pages
	 * @param totalElements    the total elements
	 * @param number           the number
	 * @param numberOfElements the number of elements
	 * @param electionEvents   the election events
	 */
	public ElectionEventPage(final int size, final int totalPages, final long totalElements, final int number, final int numberOfElements,
			final List<ElectionEvent> electionEvents) {
		super(size, totalPages, totalElements, number, numberOfElements);
		this.electionEvents = electionEvents;
	}

	/**
	 * Gets the election events.
	 *
	 * @return Returns the electionEvents.
	 */
	public List<ElectionEvent> getElectionEvents() {
		return electionEvents;
	}
}
