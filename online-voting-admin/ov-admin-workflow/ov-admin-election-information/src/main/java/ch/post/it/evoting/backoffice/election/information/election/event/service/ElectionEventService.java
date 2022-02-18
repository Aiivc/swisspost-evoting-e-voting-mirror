/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service;

import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;

/**
 * The Interface ElectionEventService.
 */
public interface ElectionEventService {

	/**
	 * Gets the election events.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the election events
	 */
	ElectionEventPage getElectionEvents(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections);

	/**
	 * Creates the election event.
	 *
	 * @param createUpdateElectionEventRequest the request data
	 * @param languageTag                      the language tag
	 * @return the creates the election event response
	 */
	CreateElectionEventResponse createElectionEvent(CreateUpdateElectionEventRequest createUpdateElectionEventRequest, String languageTag);

	/**
	 * Gets the election event by id.
	 *
	 * @param electionEventId the election event id
	 * @return the election event by id
	 */
	ElectionEventData getElectionEventById(String electionEventId);

	/**
	 * Gets the election event overview.
	 *
	 * @param electionEventId the election event id
	 * @return the election event overview
	 */
	ElectionEventOverview getElectionEventOverview(final String electionEventId);

	/**
	 * Update election event by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @param languageTag the language tag
	 * @return the update election event response
	 */
	ElectionEventData updateElectionEventById(final CreateUpdateElectionEventRequest requestData, final String id, final String languageTag);
}
