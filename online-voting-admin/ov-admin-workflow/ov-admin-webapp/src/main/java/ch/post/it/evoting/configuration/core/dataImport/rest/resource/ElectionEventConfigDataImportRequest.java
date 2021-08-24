/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;

/**
 * The Class ElectionEventConfigDataImportRequest.
 */
public class ElectionEventConfigDataImportRequest {

	/**
	 * The election events.
	 */
	private List<ElectionEventImport> electionEvents;

	/**
	 * Gets the election events.
	 *
	 * @return Returns the electionEvents.
	 */
	public List<ElectionEventImport> getElectionEvents() {
		return electionEvents;
	}

	/**
	 * Sets the election events.
	 *
	 * @param electionEvents The electionEvents to set.
	 */
	public void setElectionEvents(final List<ElectionEventImport> electionEvents) {
		this.electionEvents = electionEvents;
	}
}
