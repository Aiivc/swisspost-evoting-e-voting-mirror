/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ChoiceCodesKeysResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.ChoiceCodesKeyGenerationService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetLockService;
import ch.post.it.evoting.votingserver.commons.util.JsonUtils;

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

	@Autowired
	private ChoiceCodesKeyGenerationService choiceCodesKeyGenerationService;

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

		final List<VotingCardSet> votingCardSets = votingCardSetRepository.findAll(votingCardSetsToLock);

		if (votingCardSets == null || votingCardSets.isEmpty()) {
			lockedEntitiesResponse.setNumberOfEntitiesNotFound(votingCardSetsToLock.size());
			return lockedEntitiesResponse;
		}

		final List<VotingCardSet> votingCardSetsReady = votingCardSets.stream().filter(vcs -> vcs.getStatus().equals(Status.NEW))
				.collect(Collectors.toList());

		int numberOfEntitiesLocked = 0;
		if (!votingCardSetsReady.isEmpty()) {

			final ChoiceCodesKeysResponse choiceCodesKeysResponse = requestChoiceCodesKeys(electionEventId, votingCardSetsReady);

			final Gson gson = new Gson();

			for (final VotingCardSet votingCardSet : votingCardSets) {
				if (votingCardSet.getStatus() != null && votingCardSet.getStatus().equals(Status.LOCKED)) {
					LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + votingCardSet.getId() + " Voting card set was already locked.");

				} else {
					votingCardSet.setStatus(Status.LOCKED);
					final String generationKey = gson
							.toJson(choiceCodesKeysResponse.getChoiceCodesGenerationKeys().get(votingCardSet.getVerificationCardSetId()));
					final String decryptionKey = JsonUtils.unescapeJsonString(new GsonBuilder().disableHtmlEscaping().create()
							.toJson(choiceCodesKeysResponse.getChoiceCodesDecryptionKeys().get(votingCardSet.getVerificationCardSetId())));
					votingCardSet.setChoiceCodesGenerationKey(generationKey);
					votingCardSet.setChoiceCodesDecryptionKey(decryptionKey);
					votingCardSetRepository.save(votingCardSet);
					numberOfEntitiesLocked++;

					LogUtil.info(ActionOnResource.LOCK, "OBJECT_ID=" + votingCardSet.getId() + " Voting card set locked.");
				}
			}
		}

		lockedEntitiesResponse.setNumberOfEntitiesLocked(numberOfEntitiesLocked);
		return lockedEntitiesResponse;
	}

	private ChoiceCodesKeysResponse requestChoiceCodesKeys(final String electionEventId, final List<VotingCardSet> votingCardSets) {
		LogUtil.debug(ActionOnResource.LOCK, "Requesting choice codes keys");

		final List<String> verificationCardSetIds = votingCardSets.stream().map(VotingCardSet::getVerificationCardSetId).collect(Collectors.toList());

		final ChoiceCodesKeysResponse choiceCodesKeysResponse = choiceCodesKeyGenerationService
				.requestChoiceCodesKeyGeneration(electionEventId, verificationCardSetIds);

		LogUtil.debug(ActionOnResource.LOCK,
				"Choice codes keys received for votingCardSets: " + choiceCodesKeysResponse.getChoiceCodesDecryptionKeys().entrySet());

		return choiceCodesKeysResponse;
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

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		if (hasVotingCardSetFromDifferentElectionEvent(electionEventId, votingCardSetsToUnlock, errors)) {
			unlockedEntitiesResponse.setErrors(errors);
			return unlockedEntitiesResponse;
		}

		final List<VotingCardSet> votingCardSets = votingCardSetRepository.findAll(votingCardSetsToUnlock);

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

			final VotingCardSet votingCardSet = votingCardSetRepository.findOne(votingCardSetId);

			if (votingCardSet == null) {
				continue;
			}

			electionEventIdOther = votingCardSet.getElectionEvent().getId();

			if (!electionEventIdOther.equals(electionEventId)) {
				errors.add(ResponseError.createError("VotingCardSet", "id", votingCardSetId, "system.invalid.election.event.id.for.votingCardSet",
						"Invalid election event ID"));
				has = true;
			}
		}

		return has;
	}
}
