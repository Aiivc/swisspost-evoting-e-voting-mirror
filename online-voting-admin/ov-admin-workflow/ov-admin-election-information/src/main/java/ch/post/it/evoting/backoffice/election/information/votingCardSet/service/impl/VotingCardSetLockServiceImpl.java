/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ch.post.it.evoting.backoffice.election.information.JsonUtils;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetLockService;

/**
 * The Class VotingCardSetLockServiceImpl.
 */
@Service
public class VotingCardSetLockServiceImpl implements VotingCardSetLockService {

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * Lock voting card sets.
	 *
	 * @param electionEventId      the election event id
	 * @param votingCardSetsToLock the voting card sets to lock
	 * @return the lock entities response
	 */
	@Override
	@Transactional
	public LockEntitiesResponse lockVotingCardSets(final String electionEventId, final List<String> votingCardSetsToLock) {

		final LockEntitiesResponse lockedEntitiesResponse = new LockEntitiesResponse();

		final List<ResponseError> errors = new ArrayList<>();

		if (hasVotingCardSetFromDifferentElectionEvent(electionEventId, votingCardSetsToLock, errors)) {
			lockedEntitiesResponse.setErrors(errors);
			return lockedEntitiesResponse;
		}

		lockedEntitiesResponse.setResourceType("VotingCardSet");

		final List<VotingCardSet> votingCardSets = votingCardSetRepository.findAllById(votingCardSetsToLock);

		if (votingCardSets.isEmpty()) {
			lockedEntitiesResponse.setNumberOfEntitiesNotFound(votingCardSetsToLock.size());
			return lockedEntitiesResponse;
		}

		final List<VotingCardSet> votingCardSetsReady = votingCardSets.stream().filter(vcs -> vcs.getStatus().equals(Status.NEW))
				.collect(Collectors.toList());

		int numberOfEntitiesLocked = 0;
		if (!votingCardSetsReady.isEmpty()) {
			for (final VotingCardSet votingCardSet : votingCardSets) {
				if (votingCardSet.getStatus() != null && votingCardSet.getStatus().equals(Status.LOCKED)) {
					LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + votingCardSet.getId() + " Voting card set was already locked.");

				} else {
					votingCardSet.setStatus(Status.LOCKED);
					votingCardSetRepository.save(votingCardSet);
					numberOfEntitiesLocked++;

					LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + votingCardSet.getId() + " Voting card set locked.");
				}
			}
		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}

	/**
	 * Unlock voting card sets.
	 *
	 * @param electionEventId        the election event id
	 * @param votingCardSetsToUnlock the voting card sets to lock
	 * @return the unlock entities response
	 */
	@Override
	@Transactional
	public UnlockEntitiesResponse unlockVotingCardSets(final String electionEventId, final List<String> votingCardSetsToUnlock) {

		final UnlockEntitiesResponse unlockedEntitiesResponse = new UnlockEntitiesResponse();

		unlockedEntitiesResponse.setResourceType("VotingCardSet");

		final List<ResponseError> errors = new ArrayList<>();

		if (hasVotingCardSetFromDifferentElectionEvent(electionEventId, votingCardSetsToUnlock, errors)) {
			unlockedEntitiesResponse.setErrors(errors);
			return unlockedEntitiesResponse;
		}

		final List<VotingCardSet> votingCardSets = votingCardSetRepository.findAllById(votingCardSetsToUnlock);

		for (final VotingCardSet votingCardSet : votingCardSets) {
			votingCardSet.setStatus(Status.NEW);
			votingCardSetRepository.save(votingCardSet);
		}

		return unlockedEntitiesResponse;
	}

	/**
	 * Checks for voting card set from different election event.
	 *
	 * @param electionEventId  the election event id
	 * @param votingCardSetIds the voting card set ids
	 * @param errors           the errors
	 * @return true, if successful
	 */
	private boolean hasVotingCardSetFromDifferentElectionEvent(final String electionEventId, final List<String> votingCardSetIds,
			final List<ResponseError> errors) {

		boolean has = false;
		String electionEventIdOther;

		for (final String votingCardSetId : votingCardSetIds) {
			if (votingCardSetId == null) {
				continue;
			}

			final Optional<VotingCardSet> votingCardSet = votingCardSetRepository.findById(votingCardSetId);

			if (!votingCardSet.isPresent()) {
				continue;
			}

			electionEventIdOther = votingCardSet.get().getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError.createError("VotingCardSet", "id", votingCardSetId, "system.invalid.election.event.id.for.votingCardSet",
						"Invalid election event ID"));
				has = true;
			}
		}

		return has;
	}
}
