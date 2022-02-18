/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service;

import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;

/**
 * The Interface ElectionProxy.
 */
public interface ElectionEventProxy {

	/**
	 * Gets the election events with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the election events with pagination
	 */
	ElectionEventListResourceWithPagination getElectionEventsWithPagination(final PaginationInfo paginationInfo);

	/**
	 * Creates the election event.
	 *
	 * @param createElectionEventRequest the request for create election event
	 * @return the creates the election event response
	 */
	CreateElectionEventResponse createElectionEvent(CreateUpdateElectionEventRequest createElectionEventRequest);

	/**
	 * Update election events.
	 *
	 * @param updateElectionEventRequest the update election event request
	 * @param fieldName                  the field name
	 * @param fieldValue                 the field value
	 * @return the election event list resource
	 */
	ElectionEventListResource updateElectionEvents(CreateUpdateElectionEventRequest updateElectionEventRequest, String fieldName, String fieldValue);

	/**
	 * Gets the election events.
	 *
	 * @param fieldName  the field name
	 * @param fieldValue the field value
	 * @return the election event
	 */
	ElectionEventListResource getElectionEvents(String fieldName, String fieldValue);

	/**
	 * Gets the election event overview.
	 *
	 * @param electionEventId the election event id
	 * @return the election event overview
	 */
	ElectionEventOverview getElectionEventOverview(final String electionEventId);
}
