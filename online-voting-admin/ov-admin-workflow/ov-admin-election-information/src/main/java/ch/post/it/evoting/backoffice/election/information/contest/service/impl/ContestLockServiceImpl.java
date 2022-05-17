/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestLockService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;

/**
 * The Class ContestLockServiceImpl.
 */
@Service
public class ContestLockServiceImpl implements ContestLockService {

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * Lock contests.
	 *
	 * @param electionEventId the election event id
	 * @param contestsToLock  the electoral authorities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockContests(final String electionEventId, final List<String> contestsToLock) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		if (hasContestFromDifferentElectionEvent(electionEventId, contestsToLock, errors)) {
			lockedEntitiesResponse.setErrors(errors);
			return lockedEntitiesResponse;
		}

		lockedEntitiesResponse.setResourceType("Contest");

		final List<Contest> contests = contestRepository.findAllById(contestsToLock);

		int numberOfEntitiesLocked = 0;
		for (final Contest contest : contests) {
			if (contest.getStatus() != null && contest.getStatus().equals(Status.LOCKED)) {
				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + contest.getId() + " Contest was already locked.");

			} else {

				contest.setStatus(Status.LOCKED);
				contestRepository.save(contest);
				numberOfEntitiesLocked++;

				LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + contest.getId() + " Contest locked.");
			}
		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}

	/**
	 * Checks for contest from different election event.
	 *
	 * @param electionEventId the election event id
	 * @param contestIds      the contest ids
	 * @param errors          the errors
	 * @return true, if successful
	 */
	private boolean hasContestFromDifferentElectionEvent(final String electionEventId, final List<String> contestIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String contestId : contestIds) {
			if (contestId != null) {

				final Optional<Contest> contest = contestRepository.findById(contestId);

				if (contest.isPresent()) {

					electionEventIdOther = contest.get().getElectionEvent().getId();

					if (!electionEventIdOther.equals(electionEventId)) {
						errors.add(ResponseError.createError("Contest", "id", contestId, "system.invalid.election.event.id.for.contest",
								"Invalid election event ID"));
						has = true;
						break;
					}
				}
			}
		}

		return has;
	}

}
