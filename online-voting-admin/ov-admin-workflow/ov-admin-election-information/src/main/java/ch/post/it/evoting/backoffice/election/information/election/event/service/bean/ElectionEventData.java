/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Class ElectionEventData.
 */
public class ElectionEventData {

	/**
	 * The election events.
	 */
	private final List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the election events.
	 *
	 * @return Returns the electionEvents.
	 */
	public List<ElectionEvent> getElectionEvents() {
		return electionEvents;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}
}
