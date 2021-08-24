/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service;

import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;

/**
 * The Interface ContestRequestBuilder.
 */
public interface ContestRequestBuilder {

	/**
	 * Builds the create.
	 *
	 * @param requestData the request data
	 * @return the create contest request
	 */
	CreateContestRequest buildCreate(CreateUpdateContestRESTRequest requestData);

	/**
	 * Builds the update.
	 *
	 * @param requestData the request data
	 * @param contestType the contest type
	 * @return the update contest request
	 */
	UpdateContestRequest buildUpdate(final CreateUpdateContestRESTRequest requestData, final String contestType);

	UpdateContestRequest buildUpdateTranslations(CreateUpdateContestRESTRequest requestData, String contestId);

}
