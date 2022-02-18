/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestRemoveService;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.contest.service.ContestRemoveProxy;

/**
 * The Class ContestRemoveProxyImpl.
 */
@Service
public class ContestRemoveProxyImpl implements ContestRemoveProxy {

	/**
	 * The contest remove service.
	 */
	@Autowired
	private ContestRemoveService contestRemoveService;

	/**
	 * The contest service.
	 */
	@Autowired
	private ContestService contestService;

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	@Autowired
	private BallotsAndContestsBindingService ballotsAndContestsBindingService;

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindings(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.READ, "Checking if the contests have bindings...");

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Contest");

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			hasBindingsResponse.getErrors().add(error);
			return hasBindingsResponse;
		}

		final List<String> contestsToRemove = entitiesToRemove.getIdsToRemove();

		final HasBindingsData hasBindingsData = contestRemoveService.hasBindings(electionEventId, contestsToRemove);

		hasBindingsResponse.setHasBindings(hasBindingsData.getHasBindings());
		hasBindingsResponse.setErrors(hasBindingsData.getErrors());

		return hasBindingsResponse;
	}

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the checks for bindings response
	 */
	@Override
	@Transactional
	public HasBindingsResponse hasBindingsAll(final String electionEventId) {

		return hasBindings(electionEventId, prepareAllEntitiesToRemove(electionEventId));
	}

	/**
	 * Removes the contests.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeContests(final String electionEventId, final EntitiesToRemove entitiesToRemove) {

		LogUtil.debug(ActionOnResource.DELETE, "Removing contests...");

		final List<String> idsLocked = new ArrayList<>();
		final List<String> idsWithLockedChildren = new ArrayList<>();
		final List<String> idsNotDeleted = new ArrayList<>();

		final int initialNumberOfIdsToRemove = entitiesToRemove.getIdsToRemove().size();

		final List<ResponseError> errors = validateRemove(electionEventId, entitiesToRemove, idsLocked, idsWithLockedChildren);

		final List<String> idsToRemove = entitiesToRemove.getIdsToRemove();

		idsToRemove.removeAll(idsLocked);
		idsToRemove.removeAll(idsWithLockedChildren);

		idsNotDeleted.addAll(idsLocked);
		idsNotDeleted.addAll(idsWithLockedChildren);

		LogUtil.debug("Number of contests locked when trying to delete: " + idsLocked.size());
		LogUtil.debug("Number of contests with locked bound ballots when trying to delete: " + idsWithLockedChildren.size());

		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setResourceType("Contest");

		if (errors.isEmpty()) {

			final List<Contest> contestsToDelete = contestRemoveService.getContestsToDelete(electionEventId, idsToRemove);

			final Set<Ballot> affectedBallots = new HashSet<>();

			for (final Contest contest : contestsToDelete) {

				affectedBallots.addAll(ballotsAndContestsBindingService.getDatabaseBoundBallotsToContest(contest));
				contestRemoveService.deleteContest(contest);
				contestRemoveService.updateCounters(electionEventId, contest);
			}

			contestRemoveService.reorderContestsBallots(affectedBallots);

		} else {
			removeContestsResponse.setErrors(errors);
		}

		removeContestsResponse.setTotalEntities(initialNumberOfIdsToRemove);
		removeContestsResponse.setNumberOfLockedEntities(idsLocked.size());
		removeContestsResponse.setNumberOfEntitiesWithLockedChildren(idsWithLockedChildren.size());
		removeContestsResponse.setIdsNotDeleted(idsNotDeleted);

		return removeContestsResponse;
	}

	/**
	 * Removes the all contests.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	@Override
	@Transactional
	public RemoveEntitiesResponse removeAllContests(final String electionEventId) {

		return removeContests(electionEventId, prepareAllEntitiesToRemove(electionEventId));
	}

	/**
	 * Prepare all entities to remove.
	 *
	 * @param electionEventId the election event id
	 * @return the entities to remove
	 */
	private EntitiesToRemove prepareAllEntitiesToRemove(final String electionEventId) {

		final List<String> idsToRemove = contestRepository.findContestIdsForElectionEvent(electionEventId);

		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		return entitiesToRemove;
	}

	/**
	 * Validate remove.
	 *
	 * @param electionEventId       the election event id
	 * @param entitiesToRemove      the entities to remove
	 * @param idsLocked             the ids locked
	 * @param idsWithLockedChildren the ids with locked children
	 * @return the list
	 */
	private List<ResponseError> validateRemove(final String electionEventId, final EntitiesToRemove entitiesToRemove, final List<String> idsLocked,
			final List<String> idsWithLockedChildren) {

		final List<ResponseError> errors = new ArrayList<>();

		final ResponseError error = electionEventExists(electionEventId);

		if (error != null) {
			errors.add(error);
			return errors;
		}

		if (entitiesToRemove.getIdsToRemove() == null || entitiesToRemove.getIdsToRemove().isEmpty()) {
			return errors;
		}

		LogUtil.debug("Ignore locked flag is " + entitiesToRemove.isIgnoreLocked());

		for (final String idToRemove : entitiesToRemove.getIdsToRemove()) {

			final ContestData contestData = contestService.getContestById(idToRemove);

			if (!contestData.getErrors().isEmpty()) {
				continue;
			}

			final Contest contest = contestData.getContests().get(0);

			validateLockAndDependencies(contest, idsLocked, idToRemove, entitiesToRemove, idsWithLockedChildren, errors);

			validateContestElectionEvent(electionEventId, contest, errors);

		}

		return errors;
	}

	/**
	 * Validate lock and dependencies.
	 *
	 * @param contest               the contest
	 * @param idsLocked             the ids locked
	 * @param idToRemove            the id to remove
	 * @param entitiesToRemove      the entities to remove
	 * @param idsWithLockedChildren the ids with locked children
	 * @param errors                the errors
	 */
	private void validateLockAndDependencies(final Contest contest, final List<String> idsLocked, final String idToRemove,
			final EntitiesToRemove entitiesToRemove, final List<String> idsWithLockedChildren, final List<ResponseError> errors) {

		if (contest.getStatus().equals(Status.LOCKED)) {
			idsLocked.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete entity because it is locked. ID: " + idToRemove);
				errors.add(ResponseError
						.createError("Contest", "id", idToRemove, "contest.cannot.delete.locked", "Cannot delete entity because it is locked"));
			}
		} else if (hasContestLockedBoundBallots(contest)) {
			idsWithLockedChildren.add(idToRemove);

			if (!entitiesToRemove.isIgnoreLocked()) {
				LogUtil.error("Cannot delete contest with id " + idToRemove + " because it is bound to locked ballots.");
				errors.add(ResponseError.createError("Contest", "id", idToRemove, "contest.cannot.delete.locked.ballots",
						"Cannot delete contest because it is bound to locked ballots"));
			}
		}
	}

	/**
	 * Checks for contest locked bound ballots.
	 *
	 * @param contest the contest
	 * @return true, if successful
	 */
	private boolean hasContestLockedBoundBallots(final Contest contest) {

		final Set<ContestsBallots> contestsBallots = contest.getContestsBallots();

		for (final ContestsBallots contestsBallot : contestsBallots) {
			if (contestsBallot.getPrimaryKey().getBallot().getStatus().equals(Status.LOCKED)) {
				return true;
			}
		}

		return false;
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

	private void validateContestElectionEvent(final String electionEventId, final Contest contest, final List<ResponseError> errors) {

		if (!electionEventId.equals(contest.getElectionEvent().getId())) {
			LogUtil.error("OBJECT_ID=" + contest.getId() + " Contest for election event with id " + electionEventId
					+ " does not belong to the current election event id " + contest.getElectionEvent().getId());
			errors.add(ResponseError.createError("Contest", "id", contest.getId(), "system.invalid.election.event.id.for.contest",
					"Contest is from election event with id: " + electionEventId));
		}
	}
}
