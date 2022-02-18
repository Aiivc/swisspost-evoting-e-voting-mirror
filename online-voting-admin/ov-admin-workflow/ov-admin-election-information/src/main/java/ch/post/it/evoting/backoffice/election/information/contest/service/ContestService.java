/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service;

import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestRequest;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestResponse;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.UpdateContestRequest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;

/**
 * The Interface ContestService.
 */
public interface ContestService {

	/**
	 * Gets the contests for election event.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the contests for election event
	 */
	ContestPage getContestsForElectionEvent(final String electionEventId, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Gets the contest by id.
	 *
	 * @param contestId the contest id
	 * @return the contest by id
	 */
	ContestData getContestById(final String contestId);

	/**
	 * Creates the contest.
	 *
	 * @param requestData the request data
	 * @return the creates the contest response
	 */
	CreateContestResponse createContest(final CreateContestRequest requestData);

	/**
	 * Update contest by id.
	 *
	 * @param electionEventId the request data
	 * @param id              the id
	 * @return the contest data
	 */
	ContestData getContestToUpdate(final String electionEventId, final String id);

	void deleteOrphanAttributes(Set<Attribute> attributesToRemove);

	void deleteOrphanExtraDataTypes(Set<ExtraDataTypeValue> extraDataTypesToRemove);

	Contest buildAndSaveContest(UpdateContestRequest requestData, Contest existingContest);

	/**
	 * Update contest by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the contest data
	 */
	ContestData updateContestTranslationsById(final UpdateContestRequest requestData, final String id);
}
