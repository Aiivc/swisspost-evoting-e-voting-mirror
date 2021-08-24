/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Interface ElectionEventBuilder.
 */
public interface ElectionEventBuilder {

	/**
	 * Builds the.
	 *
	 * @return the election event
	 */
	ElectionEvent build();
}
