/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestLockService;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.contest.service.ContestLockProxy;

/**
 * The Class ContestLockProxyImpl.
 */
@Service
public class ContestLockProxyImpl implements ContestLockProxy {

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The contest lock service.
	 */
	@Autowired
	private ContestLockService contestLockService;

	/**
	 * The contest service.
	 */
	@Autowired
	private ContestService contestService;

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * Lock contests.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockContests(final String electionEventId, final EntitiesToLock entitiesToLock) {

		LogUtil.debug(ActionOnResource.LOCK, "Locking contests ...");

		final List<String> idsNotFound = new ArrayList<String>();
		final List<String> idsNotReady = new ArrayList<String>();

		final int initialNumberOfIdsToLock = entitiesToLock.getIdsToLock().size();

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		if (!areContestsFromCorrectElectionEvent(electionEventId, lockEntitiesResponse, entitiesToLock, errors)) {
			return lockEntitiesResponse;
		}

		validateLock(entitiesToLock, idsNotFound, idsNotReady, errors);

		final List<String> idsToLock = entitiesToLock.getIdsToLock();

		for (final String idNotFound : idsNotFound) {
			idsToLock.remove(idNotFound);
		}

		for (final String idNotReady : idsNotReady) {
			idsToLock.remove(idNotReady);
		}

		LogUtil.debug("Number of contests that cannot be found: " + idsNotFound.size());
		LogUtil.debug(
				"Number of contests that are not ready to be locked because they have not defined questions and answers: " + idsNotReady.size());

		lockEntitiesResponse.setResourceType("Contest");

		if (errors.isEmpty()) {
			lockEntitiesResponse = contestLockService.lockContests(electionEventId, idsToLock);
		} else {
			lockEntitiesResponse.setErrors(errors);
			lockEntitiesResponse.setResourceType(null);
		}

		lockEntitiesResponse.setTotalEntities(initialNumberOfIdsToLock);

		lockEntitiesResponse.setNumberOfEntitiesNotFound(idsNotFound.size());
		lockEntitiesResponse.setNumberOfEntitiesNotReady(idsNotReady.size());
		lockEntitiesResponse.setIdsNotReady(idsNotReady);

		return lockEntitiesResponse;
	}

	/**
	 * Lock all contests.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockAllContests(final String electionEventId) {

		final List<String> idsToLock = contestRepository.findContestIdsForElectionEvent(electionEventId);

		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.setIdsToLock(idsToLock);
		entitiesToLock.setIgnoreDeleted(true);
		entitiesToLock.setIgnoreMissingFields(true);
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		return lockContests(electionEventId, entitiesToLock);
	}

	/**
	 * Are contests from correct election event.
	 *
	 * @param electionEventId      the election event id
	 * @param lockEntitiesResponse the lock entities response
	 * @param entitiesToLock       the entities to lock
	 * @param errors               the errors
	 * @return true, if successful
	 */
	private boolean areContestsFromCorrectElectionEvent(final String electionEventId, final LockEntitiesResponse lockEntitiesResponse,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		if (hasContestFromDifferentElectionEvent(electionEventId, entitiesToLock.getIdsToLock(), errors)) {
			lockEntitiesResponse.setErrors(errors);
			return false;
		}

		return true;
	}

	/**
	 * Election event exists.
	 *
	 * @param electionEventId the election event id
	 * @return the response error
	 */
	private ResponseError electionEventExists(final String electionEventId) {

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			LogUtil.error("Invalid election event" + electionEventId);
			return electionEventData.getErrors().get(0);
		}

		return null;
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
			if (contestId == null) {
				continue;
			}

			final ContestData contestData = contestService.getContestById(contestId);

			if (!contestData.getErrors().isEmpty()) {
				continue;
			}

			electionEventIdOther = contestData.getContests().get(0).getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError
						.createError("Contest", "id", contestId, "system.invalid.election.event.id.for.contest", "Invalid election event ID"));
				has = true;
			}
		}

		return has;
	}

	/**
	 * Validate lock.
	 *
	 * @param entitiesToLock the entities to lock
	 * @param idsNotFound    the ids not found
	 * @param idsNotReady    the ids not ready
	 * @param errors         the errors
	 * @return the list
	 */
	private void validateLock(final EntitiesToLock entitiesToLock, final List<String> idsNotFound, final List<String> idsNotReady,
			final List<ResponseError> errors) {

		LogUtil.debug("Ignore deleted flag is " + entitiesToLock.isIgnoreDeleted());

		for (final String idToLock : entitiesToLock.getIdsToLock()) {

			final ContestData contestData = contestService.getContestById(idToLock);

			if (contestData.getErrors().isEmpty()) {
				validateThatContestHasAtLeastOneQuestion(contestData, idsNotReady, entitiesToLock, errors);
				validateThatContestQuestionsHaveAtLeastMaxOptions(contestData, idsNotReady, entitiesToLock, errors);
				validateThatContestQuestionsHaveEnoughMandatoryOptions(contestData, idsNotReady, entitiesToLock, errors);
			} else {
				idsNotFound.add(idToLock);

				if (!entitiesToLock.isIgnoreDeleted()) {
					LogUtil.error("Invalid electoral authority to lock with ID: " + idToLock);
					errors.add(ResponseError.createError("Contest", "id", idToLock, "contest.cannot.lock.invalid.id",
							"The id is invalid or the corresponding contest has been deleted."));
				}
			}
		}
	}

	/**
	 * Validate that contest has at least one question.
	 *
	 * @param contestData    the contest data
	 * @param idsNotReady    the ids not ready
	 * @param entitiesToLock the entities to lock
	 * @param errors         the errors
	 */
	private void validateThatContestHasAtLeastOneQuestion(final ContestData contestData, final List<String> idsNotReady,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final Contest contest = contestData.getContests().get(0);

		if (contest.getQuestions().isEmpty()) {

			if (!entitiesToLock.isIgnoreMissingFields()) {
				LogUtil.error("Cannot lock contest update because it doesn't have questions. ID: " + contest.getId());
				errors.add(ResponseError.createError("Contest", "id", contest.getId(), "contest.cannot.lock.without.questions",
						"Contest must have at least 1 question"));
			}

			idsNotReady.add(contest.getId());
		}
	}

	private void validateThatContestQuestionsHaveAtLeastMaxOptions(final ContestData contestData, final List<String> idsNotReady,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final Contest contest = contestData.getContests().get(0);

		boolean enoughOptions = true;

		for (final Question question : contest.getQuestions()) {

			if (question.getOptions().size() < question.getMax()) {
				enoughOptions = false;
				break;
			}
		}

		if (!enoughOptions) {

			if (!entitiesToLock.isIgnoreMissingFields()) {
				LogUtil.error("Cannot lock contest update because questions do not have enough options. ID: " + contest.getId());
				errors.add(ResponseError.createError("Contest", "id", contest.getId(), "contest.cannot.lock.without.enough.options.on.questions",
						"Contest questions must have at least max selection options"));
			}
			idsNotReady.add(contest.getId());
		}
	}

	private void validateThatContestQuestionsHaveEnoughMandatoryOptions(final ContestData contestData, final List<String> idsNotReady,
			final EntitiesToLock entitiesToLock, final List<ResponseError> errors) {

		final Contest contest = contestData.getContests().get(0);

		boolean enoughOptions = true;

		for (final Question question : contest.getQuestions()) {

			final long availableOptions = question.getOptions().stream().filter(option -> !option.getAttribute().equals(question.getBlankAttribute()))
					.count();

			if (availableOptions < question.getMin()) {
				enoughOptions = false;
				break;
			}
		}

		if (!enoughOptions) {

			if (!entitiesToLock.isIgnoreMissingFields()) {
				LogUtil.error("Cannot lock contest update because questions do not have enough selectable options. ID: " + contest.getId());
				errors.add(ResponseError
						.createError("Contest", "id", contest.getId(), "contest.cannot.lock.without.enough.selectable.options.on.questions",
								"Contest questions must have at least min selection selectable options"));
			}
			idsNotReady.add(contest.getId());
		}
	}

}
